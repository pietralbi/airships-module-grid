# Airships module grid preview

Experimental Java agent for Steam build 25532066. See [architecture and next steps](docs/architecture.md).

From PowerShell in this checkout, run the following with the game closed and Steam running.

```powershell
./scripts/build.ps1
./scripts/preview.ps1
```

The build uses JAVA_HOME or the locally discovered Wolfram JDK 21. Pass -Jdk with a JDK 21 root to override. Both scripts accept -Game with the game directory. Keep the checkout in place during the preview. The jar in .local contains only project classes.

The preview runs the bundled JVM using Airships.json and passes SteamAppId and SteamGameId only to the child process. Run `./scripts/preview.ps1 -Check` to test Steam initialization and palette loading without opening the game. Exit and start normally through Steam to restore the stock UI. No game files need editing.

The grid shows up to four columns. Each tile centers the module artwork beside the price and native controls. Hover over the sprite for the full name and statistics. Selected modules use a gold price and underline.

## Sidebar width

Press Page Down to narrow the panel or Page Up to widen it by five percentage points. The setting lasts for this session. Use `./scripts/preview.ps1 -PanelPercent 40` for a different starting width. The default is 35 percent and the allowed range is 25–50 percent. Minimum widths for statistics and tile controls still apply. The grid drops columns when needed.
