param([string]$Game,[ValidateSet('Setup','Check','Install')][string]$Action='Setup')
$ErrorActionPreference='Stop'
. "$PSScriptRoot\steam.ps1"
. "$PSScriptRoot\Wizard.ps1"
$product='Module Grid'
$release='0.2.2'
function Stop-Plan($title,$message) {
    @{Blocked=$true;Button='Check again';Title=$title;Detail="$message`r`n`r`nModule Grid does not include AML. After fixing this, choose Check again."}
}
function Get-Digest($file) {
    $sha=[Security.Cryptography.SHA256]::Create()
    try { [BitConverter]::ToString($sha.ComputeHash([IO.File]::ReadAllBytes($file))).Replace('-','') }
    finally { $sha.Dispose() }
}
function Invoke-Import($mode) {
    $result=& "$gamePath\jre\bin\java.exe" -cp "$root\aml-manager.jar" aml.ModImport "$root\mods" "$PSScriptRoot\modulegrid.jar" modulegrid $mode
    if ($LASTEXITCODE) { throw 'AML could not import Module Grid. Check for duplicate mods, file conflicts or a damaged download.' }
    $result
}
function Get-SetupPlan {
    if (![IO.File]::Exists("$root\installation.txt")) {
        return Stop-Plan 'Airships Mod Loader is not installed' 'Install AML 0.1.6 first. Download the Windows ZIP, extract it, run AML.cmd and choose Install.'
    }
    $state=[IO.File]::ReadAllLines("$root\installation.txt")
    if ($state.Length -lt 3 -or $state[0] -ne "$gamePath\Airships.json") {
        return Stop-Plan 'Check your AML installation' 'Repair AML for the game folder shown below.'
    }
    $version=[version]$state[1]
    if ($version -lt [version]'0.1.4' -or $version.Minor -ne 1 -or $version.Major -ne 0) {
        return Stop-Plan "AML $version is incompatible" 'This installer requires AML 0.1.4 or a later 0.1.x release. Run the compatible AML setup first.'
    }
    foreach ($file in 'aml-manager.jar','aml-manager.jar.sha256','aml-loader.jar','AML.ps1') {
        if (![IO.File]::Exists("$root\$file")) { return Stop-Plan 'AML needs repair' 'Run the AML installer and choose Repair / Enable.' }
    }
    if ((Get-Digest "$root\aml-loader.jar") -ne $state[2] -or
        (Get-Digest "$root\aml-manager.jar") -ne [IO.File]::ReadAllText("$root\aml-manager.jar.sha256").Trim() -or
        ![IO.File]::Exists("$gamePath\AML.cmd")) {
        return Stop-Plan 'AML needs repair' 'Run the AML installer and choose Repair / Enable.'
    }
    $config=ConvertFrom-Json -InputObject ([IO.File]::ReadAllText($state[0]))
    if ($config.vmArgs -notcontains "-javaagent:$root\aml-loader.jar") {
        return Stop-Plan 'AML is disabled' 'Run AML.cmd beside Airships.exe and choose Enable AML.'
    }
    if ([IO.File]::Exists("$root\safe-mode")) {
        return Stop-Plan 'AML is in safe mode' 'Run AML.cmd -Action Normal in the game folder to resume mods.'
    }
    if ((Get-Digest "$PSScriptRoot\modulegrid.jar") -ne [IO.File]::ReadAllText("$PSScriptRoot\modulegrid.jar.sha256").Trim()) { throw 'Module Grid checksum mismatch. Download the ZIP again.' }
    $mode=Invoke-Import Check
    $button=if ($mode -eq 'Install') { 'Install' } else { 'Update / Reinstall' }
    $detail="Close Airships. Setup will install Module Grid $release into the game below. Your AML installation and preferences will be kept."
    $finish='Use Play in Steam and open the Airship Editor to see the grid.'
    if ($version -ge [version]'0.1.6') { $finish='Choose Open Mod Manager, then Launch game. Open the Airship Editor to see the grid.' }
    if ($mode -eq 'Disabled') {
        $detail='Module Grid is disabled. Setup will update its files and leave it disabled. Close Airships before continuing.'
        $finish='Module Grid is still disabled. Open Mod Manager and check Module Grid to enable it.'
    }
    @{Title="AML $version detected";Button=$button;Mode=$mode;Detail=$detail;Finish=$finish}
}
function Invoke-Installation {
    $plan=Get-SetupPlan
    if ($plan.Blocked) { throw $plan.Title }
    Invoke-Import $plan.Mode
}
try { $gamePath=Find-AirshipsGame -Game $Game }
catch {
    if ($Action -ne 'Setup') { throw }
    Add-Type -AssemblyName System.Windows.Forms
    [void][Windows.Forms.MessageBox]::Show($_.Exception.Message,"$product Setup",'OK','Warning')
    return
}
$root="$gamePath\AML"
if ($Action -eq 'Check') { Get-SetupPlan; return }
if ($Action -eq 'Install') { Invoke-Installation; return }
Show-Setup
