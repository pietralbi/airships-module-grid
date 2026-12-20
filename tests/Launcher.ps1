param([string]$Game)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\..\scripts\steam.ps1"
$Game = Find-AirshipsGame -Game $Game
$test = New-Item -ItemType Directory -Force "$PSScriptRoot\..\.local\test-$([guid]::NewGuid())"
$steam = Join-Path $test.FullName 'Steam'
$library = Join-Path $test.FullName 'Another Library'
$folder = Join-Path $library 'steamapps\common\Custom Folder'
New-Item -ItemType Directory -Force "$steam\steamapps",$folder | Out-Null
('"path" "' + $library.Replace('\','\\') + '"') | Set-Content "$steam\steamapps\libraryfolders.vdf"
'"installdir" "Custom Folder"' | Set-Content "$library\steamapps\appmanifest_342560.acf"
'{}' | Set-Content "$folder\Airships.json"
if ((Find-AirshipsGame -SteamRoots $steam) -ne $folder) { throw 'Secondary library missed' }
if ((Find-AirshipsGame -Game $Game -SteamRoots $steam) -ne $Game) { throw 'Incorrect override' }
$bad = Join-Path $folder 'com\zarkonnen\airships'
New-Item -ItemType Directory -Force $bad | Out-Null
'unsupported' | Set-Content "$bad\EditInfoPanel.class"
$jar = (Resolve-Path "$PSScriptRoot\..\.local\staged.jar").Path
$java = Join-Path $Game 'jre\bin\java.exe'
foreach ($cp in @($folder,"$folder;$Game\asplit-A.zip;$Game\asplit-B.zip")) {
    & $java "-javaagent:$jar" -cp $cp DoesNotRun
    if ($LASTEXITCODE -ne 42) { throw 'Expected compatibility check to stop the launch' }
}
Write-Host 'Library detection, explicit override, missing and changed class checks passed.'
