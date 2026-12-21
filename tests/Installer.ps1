param([string]$Game,[string]$Example)
$ErrorActionPreference='Stop'
. "$PSScriptRoot\..\scripts\steam.ps1"
$Game=Find-AirshipsGame -Game $Game
$root=(New-Item -ItemType Directory "$PSScriptRoot\..\.local\native test $([guid]::NewGuid())").FullName
try {
    Expand-Archive -LiteralPath "$PSScriptRoot\..\.local\ModuleGrid-0.2.0-windows.zip" -DestinationPath "$root\kit"
    $copy=(New-Item -ItemType Directory "$root\game").FullName
    foreach ($part in 'Airships.exe','Airships.json','jre','lib','asplit-A.zip','asplit-B.zip') {
        Copy-Item -LiteralPath "$Game\$part" -Destination $copy -Recurse
    }
    $path="$copy\Airships.json"
    $base=Get-Content $path -Raw | ConvertFrom-Json
    $base.vmArgs=@('-Xmx4G','-Dsteam=true',"-javaagent:$root\Airships Module Grid\grid.jar=packr")
    New-Item -ItemType Directory "$root\Airships Module Grid" | Out-Null
    Set-Content "$root\Airships Module Grid\selector.properties" 'columns=5'
    $base | ConvertTo-Json | Set-Content $path -Encoding ASCII
    $aml="$copy\AML"
    function Invoke-Setup($action) {
        & "$root\kit\AML.ps1" -Game $copy -InstallParent $root -Action $action -Mod modulegrid.jar
    }
    Invoke-Setup Install
    Invoke-Setup Install
    if ((Get-Content "$aml\config\modulegrid\selector.properties") -ne 'columns=5') { throw 'Migration failed' }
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
    Test-Launch 'false'
    Invoke-Setup On
    Invoke-Setup Safe
    Test-Launch 'false'
    Invoke-Setup Normal
    Invoke-Setup Disable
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
    Write-Host 'Native AML bundle checks passed'
} finally { [IO.Directory]::Delete($root,$true) }
