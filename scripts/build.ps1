param([string]$Game,[string]$Jdk=$env:JAVA_HOME,[string]$Aml=$env:AML_RELEASE)
$ErrorActionPreference='Stop'
. "$PSScriptRoot\steam.ps1"
$Game=Find-AirshipsGame -Game $Game
if (!$Aml) { $Aml="$PSScriptRoot\..\.local\aml-0.1.7" }
if (!$Jdk) { $Jdk='C:\Program Files\Wolfram Research\Wolfram\14.2\SystemFiles\Java\Windows-x86-64' }
$api="$Aml\aml-api.jar"
if ((Get-FileHash -LiteralPath $api).Hash -ne 'ee9bd731d91517c8da099b62ef22a0511fc7631b54b223c912494f27b5ed566a') { throw 'Unexpected AML API 0.1 checksum' }
Push-Location "$PSScriptRoot\.."
try {
    $out=[IO.Directory]::CreateDirectory("$pwd\.local\grid-build").FullName
    $classes=[IO.Directory]::CreateDirectory("$out\$([guid]::NewGuid())").FullName
    $mods=[IO.Directory]::CreateDirectory("$out\mods").FullName
    $cp="$Game\asplit-A.zip;$Game\asplit-B.zip;$Game\lib\*"
    & "$Jdk\bin\javac.exe" --release 8 -Xlint:-options -g:none -cp "$api;$cp" -d $classes src/ModuleGridMod.java src/Grid.java src/Options.java
    if ($LASTEXITCODE) { throw 'Compile failed' }
    & "$Jdk\bin\jar.exe" --create --file "$mods\modulegrid.jar" --date=2026-01-01T00:00:00Z -C $classes . -C src aml.properties
    if ($LASTEXITCODE) { throw 'JAR failed' }
    & "$Jdk\bin\javac.exe" --release 8 -Xlint:-options -cp "$mods\modulegrid.jar;$cp" -d $out tests/Smoke.java tests/NativeProbe.java tests/SteamCheck.java
    if ($LASTEXITCODE) { throw 'Test compile failed' }
    & python scripts/bundle.py $Aml
    if ($LASTEXITCODE) { throw 'Release verification failed' }
    $test=[IO.Directory]::CreateDirectory("$classes\test\mods").Parent.FullName
    Copy-Item "$mods\modulegrid.jar" "$test\mods"
    Copy-Item "$out\aml-loader.jar" $test
    foreach ($phase in 'verify','save','reload') {
        $params=@(); if ($phase -ne 'verify') { $params+= $phase }
        & "$Game\jre\bin\java.exe" -Xverify:all "-javaagent:$test\aml-loader.jar" -cp "$out;$cp" com.zarkonnen.airships.Smoke @params
        if ($LASTEXITCODE) { throw "Smoke failed: $phase" }
    }
    $log=Get-Content "$test/logs/aml-0.log" -Raw
    foreach ($target in 'EditMode$1','EditInfoPanel','EditPalettePanel') {
        if (!$log.Contains("modulegrid transformed com/zarkonnen/airships/$target")) { throw "Missing patch: $target" }
    }

    # Use a fresh agent directory so earlier log entries cannot satisfy the assertions.
    $conflict=[IO.Directory]::CreateDirectory("$classes/conflict/mods").Parent.FullName
    Copy-Item "$mods/modulegrid.jar" "$conflict/mods"
    Copy-Item "$out/aml-loader.jar" $conflict
    & "$Jdk/bin/javac.exe" --release 8 -Xlint:-options -cp $api -d $conflict tests/Earlier.java
    if ($LASTEXITCODE) { throw 'Conflict fixture compile failed' }
    & "$Jdk/bin/jar.exe" cf "$conflict/mods/earlier.jar" -C $conflict fixture -C tests aml.properties
    if ($LASTEXITCODE) { throw 'Conflict fixture packaging failed' }
    & "$Game/jre/bin/java.exe" -Xverify:all "-javaagent:$conflict/aml-loader.jar" -cp "$out;$cp" com.zarkonnen.airships.Smoke conflict
    if ($LASTEXITCODE) { throw 'Conflict smoke failed' }
    $log=Get-Content "$conflict/logs/aml-0.log" -Raw
    $mode='com/zarkonnen/airships/EditMode$1'
    foreach ($message in "earlier transformed $mode","Skipping patch for $mode SHA-256 mismatch","modulegrid declined $mode",'modulegrid transformed com/zarkonnen/airships/EditInfoPanel') {
        if (!$log.Contains($message)) { throw "Missing conflict diagnostic: $message" }
    }
    Write-Host 'Earlier transformer and selective decline passed'
} finally { Pop-Location }
