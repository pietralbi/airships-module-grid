param([string]$Game = 'C:\Program Files (x86)\Steam\steamapps\common\Airships Conquer the Skies',
      [string]$Jdk = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
& "$PSScriptRoot\build.ps1" -Game $Game -Jdk $Jdk -Staged
$root = (Resolve-Path "$PSScriptRoot\..\.local").Path
$stage = (New-Item -ItemType Directory -Path "$root\$([guid]::NewGuid())").FullName
New-Item -ItemType Directory "$stage\scripts","$stage\.local" | Out-Null
Copy-Item "$PSScriptRoot\preview.ps1" "$stage\scripts"
Copy-Item "$root\staged.jar" "$stage\.local\grid.jar"
Copy-Item "$root\SteamCheck.class" "$stage\.local"
Copy-Item "$PSScriptRoot\..\docs\PLAY.txt" "$stage\PLAY.txt"
@"
@echo off
powershell.exe -NoProfile -File "%~dp0scripts\preview.ps1" %*
if errorlevel 1 pause
"@ | Set-Content "$stage\Play.cmd" -Encoding ASCII
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = "$root\Airships-Module-Grid-v0.1.0-beta.1-windows.zip"
if (Test-Path -LiteralPath $zip) { throw "Move the existing ZIP before repackaging: $zip" }
[IO.Compression.ZipFile]::CreateFromDirectory($stage,$zip)
Get-FileHash -Algorithm SHA256 -LiteralPath $zip
