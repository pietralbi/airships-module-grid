param([string]$Game = 'C:\Program Files (x86)\Steam\steamapps\common\Airships Conquer the Skies')
$ErrorActionPreference = 'Stop'
$jar = (Resolve-Path "$PSScriptRoot\..\.local\grid.jar").Path
$start = New-Object System.Diagnostics.ProcessStartInfo
$start.FileName = Join-Path $Game 'Airships.exe'
$start.WorkingDirectory = $Game
$start.UseShellExecute = $false
$start.EnvironmentVariables['JAVA_TOOL_OPTIONS'] = "$env:JAVA_TOOL_OPTIONS `"-javaagent:$jar`""
[System.Diagnostics.Process]::Start($start) | Out-Null
