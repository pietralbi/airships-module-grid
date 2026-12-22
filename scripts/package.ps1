param([string]$Game,[string]$Jdk=$env:JAVA_HOME,[string]$Aml=$env:AML_RELEASE)
$ErrorActionPreference='Stop'
& "$PSScriptRoot\build.ps1" -Game $Game -Jdk $Jdk -Aml $Aml
Copy-Item "$PSScriptRoot\..\.local\ModuleGrid-0.2.2-windows.zip" "$PSScriptRoot\..\workshop\ModuleGrid"
Write-Host 'ModuleGrid 0.2.2 requires separate AML 0.1.7'
$workshop=(Resolve-Path "$PSScriptRoot\..\workshop").Path
$shortcut=Join-Path $workshop 'ModuleGrid\Install-ModuleGrid.cmd'
$hash=(Get-FileHash -LiteralPath "$workshop\ModuleGrid\ModuleGrid-0.2.2-windows.zip").Hash.ToLowerInvariant()
$source=Get-Content -LiteralPath $shortcut -Raw
$source -replace 'AML_SHA256=[0-9a-f]{64}',("AML_SHA256="+$hash) | Set-Content -LiteralPath $shortcut -Encoding ASCII -NoNewline
& $shortcut /check
if ($LASTEXITCODE) { throw 'Workshop installer verification failed' }
Get-ChildItem -LiteralPath $workshop -File -Recurse |
    Where-Object Name -ne 'SHA256SUMS.txt' | Sort-Object FullName |
    ForEach-Object {
        (Get-FileHash -LiteralPath $_.FullName).Hash.ToLowerInvariant()+'  '+$_.FullName.Substring($workshop.Length+1).Replace('\','/')
    } | Set-Content "$workshop\SHA256SUMS.txt" -Encoding ASCII
