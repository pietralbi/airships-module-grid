# Airships module grid preview

Experimental Java agent for Steam build 25532066. See [architecture and next steps](docs/architecture.md).

From PowerShell in this checkout, run the following with the game closed and Steam running.

```powershell
./scripts/build.ps1
./scripts/preview.ps1
```

The build uses JAVA_HOME or the locally discovered Wolfram JDK 21. Pass -Jdk with a JDK 21 root to override. Both scripts accept -Game with the game directory. Keep the checkout in place during the preview. The jar in .local contains only project classes.

The preview runs the bundled JVM using Airships.json and passes SteamAppId and SteamGameId only to the child process. Run `./scripts/preview.ps1 -Check` to test Steam initialization and palette loading without opening the game. Exit and start normally through Steam to restore the stock UI. No game files need editing.

Tiles show the artwork and price. Hover for the full name and statistics. Select a module to see its available flip and variant buttons above the grid. The gold underline marks the selection.

## Sidebar width

Drag the percentage handle horizontally to resize in five-point steps from 25% to 50%. Hover over it for the Page Up and Page Down shortcuts. Use the minus and plus buttons to choose 1–8 columns independently. If space is tight the grid temporarily uses fewer columns. Hover over the count to see how many fit.

The preview saves width and preferred columns to `.local/selector.properties` on drag release or settings changes. A new installation starts at 35% and four columns. Use `./scripts/preview.ps1 -PanelPercent 40` to override the starting width. The game files and game preferences are untouched by this settings mechanism.
