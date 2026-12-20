param([string]$Game = 'C:\Program Files (x86)\Steam\steamapps\common\Airships Conquer the Skies',
      [string]$Jdk = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot\.."
try {
    if (!$Jdk) { $Jdk = 'C:\Program Files\Wolfram Research\Wolfram\14.2\SystemFiles\Java\Windows-x86-64' }
    $cp = "$Game\asplit-A.zip;$Game\asplit-B.zip;$Game\lib\*"
    New-Item -ItemType Directory -Force .local/classes | Out-Null
    & "$Jdk\bin\javac.exe" --release 8 -Xlint:-options -cp $cp -d .local/classes src/Agent.java src/Grid.java
    if ($LASTEXITCODE) { throw 'Compile failed' }
    Set-Content .local/manifest "Premain-Class: Agent`r`n" -Encoding ascii
    & "$Jdk\bin\jar.exe" cfm .local/grid.jar .local/manifest -C .local/classes .
    if ($LASTEXITCODE) { throw 'Packaging failed' }
    & "$Jdk\bin\javac.exe" --release 8 -Xlint:-options -cp ".local/grid.jar;$cp" -d .local tests/Smoke.java tests/SteamCheck.java
    if ($LASTEXITCODE) { throw 'Test compile failed' }
    & "$Game\jre\bin\java.exe" -Xverify:all -javaagent:.local/grid.jar -cp ".local;$cp" com.zarkonnen.airships.Smoke
    if ($LASTEXITCODE) { throw 'Verification failed' }
} finally { Pop-Location }
