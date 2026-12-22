param([string]$Game,[string]$Example,[string]$AmlRelease=$env:AML_RELEASE)
$ErrorActionPreference='Stop'
. "$PSScriptRoot\..\scripts\steam.ps1"
$Game=Find-AirshipsGame -Game $Game
$root=(New-Item -ItemType Directory "$PSScriptRoot\..\.local\native test $([guid]::NewGuid())").FullName
try {
    Expand-Archive -LiteralPath "$PSScriptRoot\..\.local\ModuleGrid-0.2.2-windows.zip" -DestinationPath "$root\kit"
    $copy=(New-Item -ItemType Directory "$root\game").FullName
    foreach ($part in 'Airships.exe','Airships.json','jre','lib','asplit-A.zip','asplit-B.zip') {
        Copy-Item -LiteralPath "$Game\$part" -Destination $copy -Recurse
    }
    $path="$copy\Airships.json"
    $base=Get-Content $path -Raw | ConvertFrom-Json
    $base.vmArgs=@('-Xmx4G','-Dsteam=true')
    $base | ConvertTo-Json | Set-Content $path -Encoding ASCII
    $aml="$copy\AML"
    Expand-Archive -LiteralPath "$AmlRelease\AML-0.1.7-windows.zip" -DestinationPath "$root\loader"
    function Invoke-Setup($action) {
        & "$root\loader\AML.ps1" -Game $copy -InstallParent $root -Action $action -Mod modulegrid.jar
    }
    function Invoke-Grid($action) { & "$root\kit\Setup.ps1" -Game $copy -Action $action }
    if (Test-Path "$root\kit\aml-loader.jar") { throw 'Bundled AML' }
    if (!(Invoke-Grid Check).Blocked) { throw 'Missing AML not reported' }
    $refused=$false
    try { Invoke-Grid Install } catch { $refused=$_.Exception.Message -like '*not installed*' }
    if (!$refused -or (Test-Path $aml)) { throw 'Missing AML was not blocked' }
    if ((& "$root\loader\Setup.ps1" -Game $copy -Check).Button -ne 'Install') { throw 'Expected first installation' }
    Invoke-Setup Install
    if ((& "$root\loader\Setup.ps1" -Game $copy -Check).Button -ne 'Repair / Enable') { throw 'Expected repair' }
    $owner="$aml/installation.txt"
    $record=[IO.File]::ReadAllText($owner)
    [IO.File]::WriteAllText($owner,$record.Replace('0.1.7','0.1.6'))
    if (!(Invoke-Grid Check).Blocked) { throw 'Outdated AML accepted' }
    [IO.File]::WriteAllText($owner,$record)
    $before=(Get-FileHash $path).Hash
    Invoke-Grid Install
    Invoke-Grid Install
    if ((Get-FileHash $path).Hash -ne $before) { throw 'Mod changed launcher' }
    $enabled=Get-Content $path -Raw | ConvertFrom-Json
    if ($enabled.vmArgs.Count -ne 3 -or $enabled.vmArgs[2] -ne "-javaagent:$aml\aml-loader.jar") { throw 'Wrong injection' }
    if ($Example) { Copy-Item -LiteralPath $Example -Destination "$aml\mods\hello.jar" }
    Copy-Item "$PSScriptRoot\..\.local\grid-build\NativeProbe.class" $copy
    function Test-Launch($expected) {
        $probe=Get-Content $path -Raw | ConvertFrom-Json
        $probe.mainClass='NativeProbe'
        $probe.classPath=@('asplit-A.zip','asplit-B.zip','.')
        $probe | ConvertTo-Json | Set-Content $path -Encoding ASCII
        Push-Location $copy
        try {
            [IO.File]::Delete("$copy\native-ok")
            & .\Airships.exe -c | Out-Host
            if ($LASTEXITCODE -or !(Test-Path native-ok) -or (Get-Content native-ok) -ne $expected) { throw "Probe expected $expected" }
        } finally { Pop-Location }
        $probe.mainClass='com.zarkonnen.airships.Main'
        $probe.classPath=@('asplit-A.zip','asplit-B.zip')
        $probe | ConvertTo-Json | Set-Content $path -Encoding ASCII
    }
    Test-Launch 'true'
    if ($Example -and !(Select-String -Path "$aml\logs\aml-0.log" -Pattern 'Hello from AML')) { throw 'Example absent' }
    Invoke-Setup Off
    Invoke-Grid Install
    Test-Launch 'false'
    Invoke-Setup On
    Invoke-Setup Safe
    Test-Launch 'false'
    Invoke-Setup Normal
    Invoke-Setup Disable
    if (!(Invoke-Grid Check).Blocked) { throw "Disabled AML accepted" }
    Test-Launch 'false'
    Invoke-Setup Install
    Invoke-Setup Remove
    if (!(Test-Path "$aml\aml-loader.jar")) { throw 'Removed shared loader' }
    if ($Example) {
        if (!(Test-Path "$aml\mods\hello.jar")) { throw 'Lost another mod' }
        [IO.File]::Delete("$aml\mods\hello.jar")
    }
    Test-Launch 'false'
    Invoke-Setup Uninstall
    Test-Launch 'false'
    Write-Host 'Separate installer checks passed'
} finally { [IO.Directory]::Delete($root,$true) }
