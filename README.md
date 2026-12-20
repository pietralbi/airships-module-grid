# Airships module grid preview

Unofficial Windows editor extension for Airships: Conquer the Skies, tested on Steam build 25532066. Browse modules in an adjustable grid with larger previews and controls for the selected part. The Java agent changes the editor in memory. Game updates may affect compatibility.

## Play

Extract the Windows release ZIP, close Airships, start Steam and run `Play.cmd`. The launcher uses the game's Java runtime. Start normally through Steam to play without the mod. See [player instructions](docs/PLAY.txt) for other Steam libraries and removal.

## Build from source

See [architecture and next steps](docs/architecture.md). To package a Windows beta, run `./scripts/package.ps1`. It builds and tests the agent and writes a ZIP under `.local`. Extract it and run `.\Play.cmd -Check` to verify Steam initialization, then test the editor before publishing.

From PowerShell in this checkout, run the following with the game closed and Steam running.

```powershell
./scripts/build.ps1
./scripts/preview.ps1
```

The build uses JAVA_HOME or the locally discovered Wolfram JDK 21. Pass -Jdk with a JDK 21 root to override. Both scripts accept -Game with the game directory. Keep the checkout in place during the preview. The jar in .local contains only project classes.

The preview runs the bundled JVM using Airships.json and passes SteamAppId and SteamGameId only to the child process. Run `./scripts/preview.ps1 -Check` to test Steam initialization and palette loading without opening the game. Exit and start normally through Steam to restore the stock UI. No game files need editing.

Tiles show the artwork and price. Hover for the full name and statistics. Select a module to see its available flip and variant buttons beside Search. The gold underline marks the selection.

## Sidebar width

Use the top bar arrows or Page Down and Page Up to narrow and widen the sidebar in 1% steps from 25% to 50%. Use the top bar minus and plus buttons to choose 1–8 columns independently. If space is tight the grid temporarily uses fewer columns. Hover over the count to see how many fit.

The preview saves width and preferred columns to `.local/selector.properties` when either setting changes. A new installation starts at 35% and four columns. Use `./scripts/preview.ps1 -PanelPercent 40` to override the starting width. The game files and game preferences are untouched by this settings mechanism.
