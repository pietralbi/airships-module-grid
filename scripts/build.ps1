param([string]$Game,
      [string]$Jdk = $env:JAVA_HOME, [switch]$Staged)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\steam.ps1"
$Game = Find-AirshipsGame -Game $Game
Write-Host "Airships folder: $Game"
Push-Location "$PSScriptRoot\.."
try {
    if (!$Jdk) { $Jdk = 'C:\Program Files\Wolfram Research\Wolfram\14.2\SystemFiles\Java\Windows-x86-64' }
    $jar = if ($Staged) { ".local/staged.jar" } else { ".local/grid.jar" }
    $cp = "$Game\asplit-A.zip;$Game\asplit-B.zip;$Game\lib\*"
    # Never include obsolete inner classes left by previous builds.
    $classes = (New-Item -ItemType Directory -Force ".local/classes/$([guid]::NewGuid())").FullName
    & "$Jdk\bin\javac.exe" --release 8 -Xlint:-options -cp $cp -d $classes src/Agent.java src/Grid.java src/Options.java
    if ($LASTEXITCODE) { throw 'Compile failed' }
    Set-Content .local/manifest "Premain-Class: Agent`r`n" -Encoding ascii
    & "$Jdk\bin\jar.exe" cfm $jar .local/manifest -C $classes .
    if ($LASTEXITCODE) { throw 'Packaging failed' }
    & "$Jdk\bin\javac.exe" --release 8 -Xlint:-options -cp "$jar;$cp" -d .local tests/Smoke.java tests/SteamCheck.java
    if ($LASTEXITCODE) { throw 'Test compile failed' }
    & "$Game\jre\bin\java.exe" -Xverify:all "-javaagent:$jar" -cp ".local;$cp" com.zarkonnen.airships.Smoke
    if ($LASTEXITCODE) { throw 'Verification failed' }
    foreach ($phase in 'save','reload') {
        & "$Game\jre\bin\java.exe" "-Dairships.grid.file=.local/smoke.properties" "-javaagent:$jar" -cp ".local;$cp" com.zarkonnen.airships.Smoke $phase
        if ($LASTEXITCODE) { throw "Preference check failed during $phase" }
    }
} finally { Pop-Location }
