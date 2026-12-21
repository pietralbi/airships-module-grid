param([switch]$Online)
$ErrorActionPreference='Stop'
$root=(New-Item -ItemType Directory -Force "$PSScriptRoot\..\.local\installer test $([guid]::NewGuid())").FullName
$source=(Resolve-Path "$PSScriptRoot\..\workshop\ModuleGrid").Path
$pkg=Join-Path $root 'Downloaded mod [test]'
[IO.Directory]::CreateDirectory($pkg) | Out-Null
$installer=Join-Path $pkg 'Install-ModuleGrid.ps1'
Copy-Item -LiteralPath (Join-Path $source 'Install-ModuleGrid.ps1') -Destination $installer
$zip=Get-ChildItem -LiteralPath $source -Filter '*.zip'
$local=Join-Path $pkg $zip.Name
$target=Join-Path $root 'Airships Module Grid\v0.1.0-beta.2'
$link=Join-Path $root 'Airships Module Grid.lnk'
$opts=@{InstallParent=$root;ShortcutDirectory=$root}
if ($Online) { & $installer @opts -Download }
[IO.File]::WriteAllText($local,'bad package')
try {& $installer @opts;throw 'Accepted modified archive'} catch {if ($_.Exception.Message -notlike '*checksum mismatch*') {throw}}
Copy-Item -LiteralPath $zip.FullName -Destination $local -Force
& $installer @opts
$lnk=(New-Object -ComObject WScript.Shell).CreateShortcut($link)
if ($lnk.TargetPath -ne "$target\Play.cmd" -or $lnk.WorkingDirectory -ne $target) {throw 'Wrong shortcut'}
$prefs=Join-Path $target '.local\selector.properties'
[IO.File]::WriteAllText($prefs,'columns=5')
& $installer @opts
if ([IO.File]::ReadAllText($prefs) -ne 'columns=5') {throw 'Preferences lost'}
& "$target\scripts\preview.ps1" -Check
[IO.File]::AppendAllText("$target\Play.cmd",'test')
try {& $installer @opts;throw 'Overwrote changed install'} catch {if ($_.Exception.Message -notlike '*Existing files differ*') {throw}}
if (Get-ChildItem -LiteralPath "$root\Airships Module Grid" -Filter '.install-*' -Force) {throw 'Staging files remain'}
Write-Host 'Installer checks passed.'
