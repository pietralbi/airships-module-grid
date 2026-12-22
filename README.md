# Airships Module Grid

Resizable module grid for the Airships: Conquer the Skies editor. Browse parts by shape and price, search modules and choose up to eight columns. Requires AML 0.1.7 or a newer 0.1.x release.

[Live Steam test results](docs/testing.md) · [Diagnose a skipped patch](#diagnosing-a-skipped-patch)

## Before and after

| Before · Original list | After · Four-column grid |
| --- | --- |
| [![Original editor with Resources expanded and one module per row](docs/images/before.png)](docs/images/before.png) | [![Modified editor showing Command and Crew and Lift modules in four columns with prices](docs/images/after.png)](docs/images/after.png) |

Open either screenshot for a full-size view. The examples show different designs and categories. In the grid, each tile keeps the price in the upper right. Hover for the full name and stats. Select a part to see its available flip and variant buttons below Search.

## Play on Windows

**Install Airships Mod Loader (AML) 0.1.7 or a newer 0.1.x release first. Module Grid does not include AML.** [Download AML](https://github.com/pietralbi/AirshipsModLoader/releases/latest)

Airships: Conquer the Skies 1.2.15.3 on Steam for Windows and permission to modify the game folder. No separate Java installation is required. Airships includes Java 8. No JDK or Python needed.

## Installation

1. Close Airships and download **ModuleGrid-0.2.2-windows.zip** from the [release page](https://github.com/pietralbi/airships-module-grid/releases/tag/v0.2.2).
2. Extract the entire ModuleGrid-0.2.2-windows.zip to a writable folder and run ModuleGrid.cmd.
3. If AML is missing, choose Get Airships Mod Loader. Extract the AML Windows ZIP, run AML.cmd, complete setup and return to Check again. Choose Install or Update / Reinstall. Disabled mods stay disabled. Use Launch game in AML 0.1.7 or Play in Steam. Open the Airship Editor.

## Management and removal

Close Airships before changes. Run AML.cmd beside Airships.exe to manage mods. Select Module Grid to disable or remove it. Keep AML for other mods. Unsubscribing alone leaves installed files active. Only install Java mods you trust.

![Setup when AML is missing](workshop/gallery/05-install.png)

![Module Grid ready to launch](workshop/gallery/06-manager.png)

## Controls

Search and Remove Module share a row. Select a slope to see its name and all three actions underneath. The top bar arrows adjust sidebar width, while minus and plus change the grid density. Hover for the current values.

[![Selected slope with horizontal flip, vertical flip and variant buttons above the four-column grid](workshop/gallery/04-selection.jpg)](workshop/gallery/04-selection.jpg)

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

Windows build 25532066 uses Packr and Java 8. AML adds one agent to Airships.json. Module Grid checks three editor classes at startup. Steam verification may remove the agent argument. Run AML setup and choose Repair / Enable after verification.

### Diagnosing a skipped patch

Open AML/logs/aml-0.log. A startup fingerprint mismatch blocks Module Grid before registration. A later mismatch skips only the affected patch and preserves the earlier transformation. Both messages identify the class and show expected and received SHA-256 values. Check overlapping mods before changing their order.

For loader details set `level=FINE` in AML/aml.properties, restart through Steam and open the Airship Editor. Look for `modulegrid transformed` for EditPalettePanel, EditInfoPanel and EditMode$1. Registration alone does not confirm a patch. Compare the loader and code source entries, then restore the previous logging level.

## Build from source

Use JDK 21, Python 3.13, PowerShell and a local Steam installation. Set AML_RELEASE to the folder containing the pinned aml-api.jar and AML-0.1.7-windows.zip from the separate AML build. Set `JAVA_HOME` to the JDK directory. From the repository root, run the following with Airships closed.

```powershell
.\scripts\build.ps1
.\scripts\preview.ps1 -Check
```

Both scripts accept `-Game` for custom install paths. The build verifies all three transformations, an earlier conflicting patch, sprite layouts and preference restoration. The preview check requires Steam to be running. Run `.\scripts\package.ps1` to build a Windows ZIP under `.local`. After packaging, run `.\tests\Launcher.ps1` to test library discovery and rejection of changed editor classes. Run `.\tests\Installer.ps1 -Example "$env:AML_RELEASE\hello.jar"` for copied Packr testing with a second mod. See [implementation notes](docs/architecture.md) for the version checks and editor hooks.

This is an independent fan project by [pietralbi](https://github.com/pietralbi). Airships: Conquer the Skies and its artwork belong to their respective owners. The release includes only the mod and its launcher files.
