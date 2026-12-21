# Airships Module Grid installer. Run as your normal Windows user.
# No registry writes, scheduled tasks, automatic downloads on startup or game edits.
[CmdletBinding()]
param(
    [string]$Game,
    [string]$InstallParent = $env:LOCALAPPDATA,
    [string]$ShortcutDirectory = [Environment]::GetFolderPath('DesktopDirectory'),
    [switch]$NoShortcut,
    [switch]$Download
)
$ErrorActionPreference = 'Stop'
$version = 'v0.1.0-beta.2'
$name = "Airships-Module-Grid-$version-windows.zip"
$expected = '6546A691724A07025DE1AE6F3C0FB65A11AF04F889AC7B9863202718DE07C61F'
$url = "https://github.com/pietralbi/airships-module-grid/releases/download/$version/$name"
$source = Join-Path $PSScriptRoot $name
$root = Join-Path (Resolve-Path -LiteralPath $InstallParent).Path 'Airships Module Grid'
$destination = Join-Path $root $version
$marker = 'Airships Module Grid by pietralbi'
$settings = '.local\selector.properties'

Write-Host "Airships Module Grid  $version"
Write-Host "Install folder: $destination"
if (Test-Path -LiteralPath $source -PathType Leaf) {
    Write-Host "Using local package: $source"
    $bytes = [IO.File]::ReadAllBytes($source)
} else {
    Write-Host "The package is not beside this script. Download source: $url"
    if (!$Download -and (Read-Host 'Download the official Windows release from GitHub? [y/N]') -ne 'y') {
        throw 'Download cancelled. No files installed.'
    }
    $client = New-Object Net.WebClient
    try {
        $client.Headers['User-Agent'] = 'Airships-Module-Grid-Installer'
        $bytes = $client.DownloadData($url)
    } finally { $client.Dispose() }
}
$hash = [Security.Cryptography.SHA256]::Create()
try { $digest = [BitConverter]::ToString($hash.ComputeHash($bytes)).Replace('-','') }
finally { $hash.Dispose() }
if ($digest -ne $expected) { throw 'Package checksum mismatch. No files installed. Get a fresh copy from the release page.' }
Write-Host 'Verified release SHA-256.'

# Only extract and load the verified release contents.
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$stream = [IO.MemoryStream]::new($bytes,$false)
$archive = [IO.Compression.ZipArchive]::new($stream,[IO.Compression.ZipArchiveMode]::Read)
$stage = Join-Path $root ('.install-' + [guid]::NewGuid())
$created = @()
try {
    foreach ($entry in $archive.Entries) {
        $target = Join-Path $stage $entry.FullName
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($target)) | Out-Null
        [IO.Compression.ZipFileExtensions]::ExtractToFile($entry,$target)
        $created += $target
    }
    . (Join-Path $stage 'scripts\steam.ps1')
    try { $found = Find-AirshipsGame -Game $Game }
    catch {
        if ($Game) { throw }
        throw 'Could not find Airships. In Steam browse local files, then rerun Install-ModuleGrid.cmd -Game "full game folder".'
    }
    $config = Get-Content -Raw -LiteralPath (Join-Path $found 'Airships.json') | ConvertFrom-Json
    if ($config.mainClass -ne 'com.zarkonnen.airships.Main' -or !$config.classPath) { throw 'Unsupported Airships.json.' }
    foreach ($part in @("$($config.jrePath)\bin\java.exe") + @($config.classPath)) {
        if (!(Test-Path -LiteralPath (Join-Path $found $part) -PathType Leaf)) { throw "Missing $part. Verify Airships files through Steam." }
    }
    Write-Host "Game folder: $found"
    if (!$NoShortcut) {
        $link = Join-Path (Resolve-Path -LiteralPath $ShortcutDirectory).Path 'Airships Module Grid.lnk'
        $shell = New-Object -ComObject WScript.Shell
        $shortcut = $shell.CreateShortcut($link)
        if ((Test-Path -LiteralPath $link) -and $shortcut.Description -ne $marker) {
            throw "An unrelated shortcut already exists at $link. Rename it or use -NoShortcut."
        }
    }
    if (Test-Path -LiteralPath $destination) {
        # A repeat install repairs the shortcut only. Never replace a user's files.
        foreach ($entry in $archive.Entries) {
            $installed = Join-Path $destination $entry.FullName
            if (!(Test-Path -LiteralPath $installed -PathType Leaf) -or
                (Get-FileHash -LiteralPath $installed).Hash -ne (Get-FileHash -LiteralPath (Join-Path $stage $entry.FullName)).Hash) {
                throw "Existing files differ. Close the game and move $destination aside before reinstalling."
            }
        }
        Write-Host 'This release is already installed. Settings preserved.'
    } else {
        $prior = Get-ChildItem -LiteralPath $root -Directory -Filter 'v*' |
            Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName $settings) -PathType Leaf } |
            Sort-Object LastWriteTime -Descending | Select-Object -First 1
        if ($prior) {
            $prefs = Join-Path $stage $settings
            Copy-Item -LiteralPath (Join-Path $prior.FullName $settings) -Destination $prefs
            $created += $prefs
        }
        [IO.Directory]::Move($stage,$destination)
    }
    if (!$NoShortcut) {
        $shortcut.TargetPath = Join-Path $destination 'Play.cmd'
        $shortcut.WorkingDirectory = $destination
        $shortcut.Description = $marker
        $shortcut.Arguments = ''
        if ($Game) { $shortcut.Arguments = '-Game "' + $found + '"' }
        $icon = Join-Path $found 'Airships.exe'
        if (Test-Path -LiteralPath $icon) { $shortcut.IconLocation = "$icon,0" }
        $shortcut.Save()
        Write-Host "Ready. With Steam running, open $link"
    } else { Write-Host "Ready. Run $destination\Play.cmd" }
    Write-Host 'For the original editor start Airships normally through Steam.'
} finally {
    $archive.Dispose()
    $stream.Dispose()
    # Only remove files we created, then the empty staging directories.
    if ([IO.Directory]::Exists($stage)) {
        foreach ($file in $created) { [IO.File]::Delete($file) }
        foreach ($dir in 'scripts','.local','') {
            $path = [IO.Path]::Combine($stage,$dir)
            if ([IO.Directory]::Exists($path)) { [IO.Directory]::Delete($path) }
        }
    }
}
