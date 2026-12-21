param([string]$Game,[string]$Jdk=$env:JAVA_HOME,[string]$Aml=$env:AML_RELEASE)
$ErrorActionPreference='Stop'
& "$PSScriptRoot\build.ps1" -Game $Game -Jdk $Jdk -Aml $Aml
Copy-Item "$PSScriptRoot\..\.local\ModuleGrid-0.2.0-windows.zip" "$PSScriptRoot\..\workshop\ModuleGrid"
Write-Host 'ModuleGrid 0.2.0 packaged with AML 0.1.3'
$workshop=(Resolve-Path "$PSScriptRoot\..\workshop").Path
Get-ChildItem -LiteralPath $workshop -File -Recurse |
    Where-Object Name -ne 'SHA256SUMS.txt' | Sort-Object FullName |
    ForEach-Object {
        (Get-FileHash -LiteralPath $_.FullName).Hash.ToLowerInvariant()+'  '+$_.FullName.Substring($workshop.Length+1).Replace('\','/')
    } | Set-Content "$workshop\SHA256SUMS.txt" -Encoding ASCII
