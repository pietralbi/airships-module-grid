@echo off
setlocal DisableDelayedExpansion
set "AML_ARCHIVE=%~dp0ModuleGrid-0.2.2-windows.zip"
set "AML_SHA256=965802d5740661ffc236a67c73fa2edae70058f073d35476a494e0fecf4c0680"
set "AML_CHECK_ONLY="
if /i "%~1"=="/check" set "AML_CHECK_ONLY=1"
echo Checking and unpacking ModuleGrid-0.2.2-windows.zip...
"%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe" -NoProfile -NonInteractive -Command ^
 "$ErrorActionPreference='Stop'; try {" ^
 "$dir=Join-Path ([IO.Path]::GetTempPath()) ('AML-'+[guid]::NewGuid());" ^
 "$null=[IO.Directory]::CreateDirectory($dir); $zip=Join-Path $dir 'package.zip';" ^
 "[IO.File]::Copy($env:AML_ARCHIVE,$zip);" ^
 "if (([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash([IO.File]::ReadAllBytes($zip))).Replace('-','')) -ne $env:AML_SHA256) {throw 'ZIP checksum mismatch. Download a fresh copy from GitHub.'};" ^
 "Add-Type -AssemblyName System.IO.Compression.FileSystem; [IO.Compression.ZipFile]::ExtractToDirectory($zip,$dir);" ^
 "$entry=Join-Path $dir 'ModuleGrid.cmd'; if (![IO.File]::Exists($entry)) {throw 'Missing ModuleGrid.cmd'};" ^
 "if ($env:AML_CHECK_ONLY) {Write-Host $dir; exit 0};" ^
 "Write-Host 'Opening Module Grid setup.'; Set-Location -LiteralPath $dir; & '.\ModuleGrid.cmd'; exit $LASTEXITCODE" ^
 "} catch {Write-Host $_.Exception.Message; exit 1}"
if errorlevel 1 (
  echo See INSTALL.txt for the manual ZIP method. Replace missing or damaged files first.
  if not defined AML_CHECK_ONLY pause
  exit /b 1
)
exit /b 0
