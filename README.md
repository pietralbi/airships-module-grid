# Airships Module Grid

Browse ship parts by shape and price in **Airships: Conquer the Skies**. This unofficial Windows mod turns the editor's scrolling module list into a resizable grid. Keep four columns for a quick overview, or use fewer columns for larger previews.

## Before and after

| Before · Original list | After · Four-column grid |
| --- | --- |
| [![Original editor with Resources expanded and one module per row](docs/images/original.png)](docs/images/original.png) | [![Modified editor showing Command and Crew and Lift modules in four columns with prices](docs/images/grid.jpg)](docs/images/grid.jpg) |

Open either screenshot for a full-size view. The examples show different designs and categories. In the grid, each tile keeps the price in the upper right. Hover for the full name and stats. Select a part to see its available flip and variant buttons below Search.

## Play on Windows

Extract the Module Grid 0.2.0 ZIP, close Airships, run **AML.cmd** and select **Install / Update**. The package includes Airships Mod Loader 0.1.3. Only install Java mods you trust. Launch from Steam. See [installation and recovery](workshop/ModuleGrid/INSTALL.txt) for updates, disable, enable and uninstall.

## Controls

Search and Remove Module share a row. Select a slope to see its name and all three actions underneath. The top bar arrows adjust sidebar width, while minus and plus change the grid density. Hover for the current values.

[![Selected slope with horizontal flip, vertical flip and variant buttons above the four-column grid](docs/images/selection.jpg)](docs/images/selection.jpg)

| Action | Mouse | Default keys |
| --- | --- | --- |
| Narrow or widen the sidebar | Top bar **‹** and **›** | Page Down / Page Up |
| Change column count | Top bar **−** and **+** | — |
| Find a part | Search | Enter |
| Toggle removal | Remove Module | K |
| Flip horizontally or vertically | Arrow buttons below Search | X / C |
| Cycle variants | Variant button below Search | N |

Width starts at 35% and changes in one percentage point steps between 25% and 50%, subject to the game's minimum width. Choose 1–8 columns independently. If space is tight, the grid temporarily shows fewer columns. Hover over either column button to see how many fit. Both preferences are saved automatically.

## Compatibility and support

Windows build 25532066 uses Packr and Java 8. AML adds one agent to Airships.json. Module Grid checks three editor classes at startup. Steam verification may remove it. Rerun the installer after verification.

## Build from source

Use JDK 21, Python 3.13, PowerShell and a local Steam installation. Set AML_RELEASE to the folder containing the pinned aml-api.jar and AML-0.1.3-windows.zip from the separate AML build. Set `JAVA_HOME` to the JDK directory. From the repository root, run the following with Airships closed.

```powershell
.\scripts\build.ps1
.\scripts\preview.ps1
```

Both scripts accept `-Game` for custom install paths. The build verifies the transformed classes, checks sprite layouts and tests preference restoration. Run `.\scripts\package.ps1` to build a Windows ZIP under `.local`. After packaging, run `.\tests\Launcher.ps1` to test library discovery and rejection of changed editor classes. Run tests/Installer.ps1 for copied Packr testing. See [implementation notes](docs/architecture.md) for the version checks and editor hooks.

This is an independent fan project by [pietralbi](https://github.com/pietralbi). Airships: Conquer the Skies and its artwork belong to their respective owners. The release includes only the mod and its launcher files.
