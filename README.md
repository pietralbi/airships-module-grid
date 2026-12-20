# Airships Module Grid

Browse ship parts by shape and price in **Airships: Conquer the Skies**. This unofficial Windows mod turns the editor's scrolling module list into a resizable grid. Keep four columns for a quick overview, or use fewer columns for larger previews.

**[Download the Windows beta](https://github.com/pietralbi/airships-module-grid/releases/download/v0.1.0-beta.1/Airships-Module-Grid-v0.1.0-beta.1-windows.zip)** · [Release notes](https://github.com/pietralbi/airships-module-grid/releases/tag/v0.1.0-beta.1) · [Report a bug](https://github.com/pietralbi/airships-module-grid/issues/new)

## Before and after

| Before · Original list | After · Four-column grid |
| --- | --- |
| [![Original editor with Resources expanded and one module per row](docs/images/original.png)](docs/images/original.png) | [![Modified editor showing Command and Crew and Lift modules in four columns with prices](docs/images/grid.jpg)](docs/images/grid.jpg) |

Open either screenshot for a full-size view. The examples show different designs and categories. In the grid, each tile keeps the price in the upper right. Hover for the full name and stats. Select a part to see its available flip and variant buttons below Search.

## Play on Windows

Requires the Steam version of Airships. Tested with **v1.2.15.3 · Steam build 25532066**. The launcher uses the game's bundled Java runtime.

1. Close Airships and leave Steam running.
2. Download the Windows ZIP above and extract the whole archive into a writable folder. Keep the included `.local` and `scripts` folders together.
3. Double-click **Play.cmd**. Open **Design & Fight → Airship Editor** and look for the column controls in the top bar.

If your Steam library is on another drive, open PowerShell in the extracted folder and supply your game directory.

```powershell
.\Play.cmd -Game "D:\SteamLibrary\steamapps\common\Airships Conquer the Skies"
```

**Return to the original editor** by closing the game and starting it normally through Steam. To uninstall, delete the extracted folder. To keep your layout across upgrades, copy `.local\selector.properties` into the new release's `.local` folder.

## Controls

In the current source build, Search and Remove Module share a row. The selected part uses the full row underneath. The beta 1 download and screenshot above show the earlier layout with the actions beside Search and a visible column count.

| Action | Mouse | Default keys |
| --- | --- | --- |
| Narrow or widen the sidebar | Top bar **‹** and **›** | Page Down / Page Up |
| Change column count | Top bar **−** and **+** | — |
| Find a part | Search | Enter |
| Flip horizontally or vertically | Arrow buttons below Search | X / C |
| Cycle variants | Variant button below Search | N |

Width starts at 35% and changes in one percentage point steps between 25% and 50%, subject to the game's minimum width. Choose 1–8 columns independently. If space is tight, the grid temporarily shows fewer columns. Hover over either column button to see how many fit. Both preferences are saved automatically.

## Compatibility and support

The launcher loads a Java agent that changes editor classes in memory. It leaves the installed game files untouched. This is a separate launcher, so subscribing to Workshop content or pressing Play in Steam alone will not enable the grid.

Game updates can disable individual features. If the editor looks wrong, restart normally through Steam. To check startup without opening the editor, run `.\Play.cmd -Check` in PowerShell. When [filing an issue](https://github.com/pietralbi/airships-module-grid/issues/new), include the game version, display resolution, UI scale, active mods and steps to reproduce. A screenshot helps with layout bugs.

## Build from source

Use JDK 21, PowerShell and a local Steam installation. Set `JAVA_HOME` to the JDK directory. From the repository root, run the following with Airships closed.

```powershell
.\scripts\build.ps1
.\scripts\preview.ps1
```

Both scripts accept `-Game` for custom install paths. The build verifies the transformed classes, checks sprite layouts and tests preference restoration. Run `.\scripts\package.ps1` to build a Windows ZIP under `.local`. See [implementation notes](docs/architecture.md) for the version checks and editor hooks.

This is an independent fan project by [pietralbi](https://github.com/pietralbi). Airships: Conquer the Skies and its artwork belong to their respective owners. The release includes only the mod and its launcher files.
