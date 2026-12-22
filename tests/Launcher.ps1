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
$build=(Resolve-Path "$PSScriptRoot\..\.local\grid-build").Path
New-Item -ItemType Directory "$test\mods" | Out-Null
Copy-Item "$build\aml-loader.jar" $test.FullName
Copy-Item "$build\mods\modulegrid.jar" "$test\mods"
$java=Join-Path $Game 'jre\bin\java.exe'
& $java "-javaagent:$test\aml-loader.jar" -cp "$folder;$Game\asplit-A.zip;$Game\asplit-B.zip" -version
if ($LASTEXITCODE -or !(Select-String -Path "$test\logs\aml-0.log" -Pattern 'Unsupported version of .*EditInfoPanel SHA-256 mismatch')) {
    throw 'Expected a logged rejection and normal JVM startup'
}
Write-Host 'Library detection, explicit override and incompatible editor checks passed.'
