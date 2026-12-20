# Airships module grid preview

Experimental Java agent for Steam build 25532066. See [architecture and next steps](docs/architecture.md).

From PowerShell in this checkout, run the following with the game closed and Steam running.

```powershell
./scripts/build.ps1
./scripts/preview.ps1
```

The build uses JAVA_HOME or the locally discovered Wolfram JDK 21. Pass -Jdk with a JDK 21 root to override. Both scripts accept -Game with the game directory. Keep the checkout in place during the preview. The jar in .local contains only project classes.

The preview runs the bundled JVM using Airships.json and passes SteamAppId and SteamGameId only to the child process. Run `./scripts/preview.ps1 -Check` to test Steam initialization and palette loading without opening the game. Exit and start normally through Steam to restore the stock UI. No game files need editing.

The grid shows up to three columns. Each tile centers the module artwork beside the price and native controls. Hover over the sprite for the full name and statistics. Selected modules use a gold price and underline. Tested in the standalone Airship Editor at 1920 × 1080 with Capybara Compendium content.
