param([string]$Game,
      [switch]$Check,
      [ValidateRange(25,50)][int]$PanelPercent = 35)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\steam.ps1"
$Game = Find-AirshipsGame -Game $Game
Write-Host "Airships folder: $Game"
$jar = (Resolve-Path "$PSScriptRoot\..\.local\grid-build\aml-loader.jar").Path
$start = New-Object System.Diagnostics.ProcessStartInfo
$config = Get-Content -Raw -LiteralPath (Join-Path $Game 'Airships.json') | ConvertFrom-Json
$start.FileName = Join-Path $Game "$($config.jrePath)\bin\java.exe"
if ($config.mainClass -ne 'com.zarkonnen.airships.Main' -or !$config.classPath) {
    throw 'Unsupported Airships.json. Verify the Steam installation or launch normally through Steam.'
}
foreach ($file in @($start.FileName) + @($config.classPath | ForEach-Object { Join-Path $Game $_ })) {
    if (!(Test-Path -LiteralPath $file -PathType Leaf)) { throw "Missing game file: $file. Verify the game files in Steam." }
}
$manifest = Join-Path (Split-Path (Split-Path $Game)) 'appmanifest_342560.acf'
if ((Get-Content -Raw -LiteralPath $manifest -ErrorAction SilentlyContinue) -match '"buildid"\s+"(\d+)"') {
    Write-Host "Steam build $($Matches[1])"
    if ($Matches[1] -ne '25532066') { Write-Warning 'Untested Steam build. Checking editor compatibility.' }
}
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
$override = if ($PSBoundParameters.ContainsKey('PanelPercent')) { "-Dairships.grid.percent=$PanelPercent" } else { '' }
$config.vmArgs = @($config.vmArgs | Where-Object { $_ -notlike '-javaagent:*\Airships Module Grid\grid.jar=packr' -and $_ -notlike '-javaagent:*\aml-loader.jar' })
$start.Arguments = "$($config.vmArgs -join ' ') $override `"-javaagent:$jar`" -cp `"$classpath`" $main"
$process = [System.Diagnostics.Process]::Start($start)
if ($Check -or $process.WaitForExit(5000)) {
    $process.WaitForExit()
    if ($process.ExitCode) { throw "Preview failed (exit $($process.ExitCode)). Check that Steam is signed in and running." }
}
