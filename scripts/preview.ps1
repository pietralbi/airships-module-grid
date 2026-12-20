param([string]$Game = 'C:\Program Files (x86)\Steam\steamapps\common\Airships Conquer the Skies',
      [switch]$Check,
      [ValidateRange(25,50)][int]$PanelPercent = 35)
$ErrorActionPreference = 'Stop'
$jar = (Resolve-Path "$PSScriptRoot\..\.local\grid.jar").Path
$start = New-Object System.Diagnostics.ProcessStartInfo
$config = Get-Content -Raw -LiteralPath (Join-Path $Game 'Airships.json') | ConvertFrom-Json
$start.FileName = Join-Path $Game "$($config.jrePath)\bin\java.exe"
$start.WorkingDirectory = $Game
$start.UseShellExecute = $false
$start.EnvironmentVariables['SteamAppId'] = '342560'
$start.EnvironmentVariables['SteamGameId'] = '342560'
$classpath = $config.classPath -join ';'
$main = $config.mainClass
if ($Check) {
    $classpath += ";$(Split-Path $jar)"
    $main = 'SteamCheck'
}
$prefs = Join-Path (Split-Path $jar) 'selector.properties'
$override = if ($PSBoundParameters.ContainsKey('PanelPercent')) { "-Dairships.grid.percent=$PanelPercent" } else { '' }
$start.Arguments = "$($config.vmArgs -join ' ') $override `"-Dairships.grid.file=$prefs`" `"-javaagent:$jar`" -cp `"$classpath`" $main"
$process = [System.Diagnostics.Process]::Start($start)
if ($Check -or $process.WaitForExit(5000)) {
    $process.WaitForExit()
    if ($process.ExitCode) { throw "Preview failed (exit $($process.ExitCode)). Check that Steam is signed in and running." }
}
