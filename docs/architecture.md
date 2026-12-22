# Construction palette investigation

## Installed build

Steam app 342560, build 25532066 from steamapps/appmanifest_342560.acf. The supplied path C:\Program Files (x86)\Steam\steamapps\common\Airships Conquer the Skies matches the library in steamapps/libraryfolders.vdf. Airships.json starts com.zarkonnen.airships.Main with asplit-A.zip and asplit-B.zip, -Xmx4G and -Dsteam=true. The bundled 64-bit JRE is 8u202. lib includes CatEngine.jar and CatSlick.jar. javap from the local JDK 21 could read meaningful class and method names. Local variable names and anonymous class numbers are poor version anchors.

The [developer guide](https://zarkonnen.com/airships/modding_guide) describes data mods. The [community listing](https://www.nexusmods.com/airshipsconquertheskies/mods/34) describes Capybara's technology overhaul. The usual workshop/content/342560 directory was absent. Both MOD-165832065-Capybara Compendium and its HV companion are under %APPDATA%\AirshipsGame\steam\mods, each with a nested content folder and ModuleType data. Examples include _PATCHES.json and AERIAL_MINE.json. Presence does not establish activation.

Base data/ModuleType and data/ModuleCategory/categories.json provide content and ordering. data/GUISetting/elements.json defines triangle artwork. I found no palette layout override in GUISetting or the guide. The compiled editor explicitly passes a flat list into the single-column scrollbar. Changing category data or artwork alone cannot implement the required geometry.

## Call path verified with javap -p -c

Names below are in com.zarkonnen.airships unless indicated. Input and Hooks are CatEngine types, Pt and ScreenMode are in its util package.

* EditPalettePanel.draw(MyDraw, Pt, ScreenMode, Hooks, UniScreen) computes list bounds. At bytecode offsets 1027 and 1075 it calls EditMode.getList(UniScreen, EditPalettePanel, Airship) returning List. Offsets 1035 and 1083 call ScrollBar.draw(MyDraw, int x, int y, int width, int height, List, ScrollElementAdapter). The first branch handles a challenge restriction. EditMode itself implements the adapter.
* EditMode$1 is MODULES. Its getList uses Loadable.all(Class), SearchMatcher.match(ArrayList, Comparator, String), openCategories, Bonus.getTech(), EditShipIntent.hasTechBonus(Bonus) and ModuleType.availableFor(ShipType). Preserve the resulting order, variants and entry identity. EditMode$Entry.o holds a category, module or null. Java source access to Entry failed because it is private. Grid reads its public field reflectively from the same package.
* EditMode$1.getHeight(Object, MyDraw, int) accounts for GUI scale and module dimensions. draw(Object, MyDraw, int x, int y, int width) scales artwork, draws labels and controls and registers MyDraw.hook and tooltip rectangles. EditMode$1$1 handles headers. EditMode$1$2.run(Input, Pt, Hook.Type) handles module clicks involving PlaceModuleTool. EditPalettePanel.modSel(UniScreen) supplies selection state. Keep native callbacks and variant actions.
* ScrollBar.draw subtracts SCROLL_BAR_W and twice MyDraw.PANEL_INSET. It measures rows, sets hookClipRect and calls restrictHooks then clearHookRestriction around visible rows. EditPalettePanel.tick(Input, int, UniScreen) drives ScrollBar.tick(Input, int, int, int, int), stepSelect and selectFirst. doScroll(UniScreen, int, Pt, ScreenMode) handles scrolling. ScrollBar.drawMulticolumnNaked exists but does not directly provide full-width category breaks with the standard framed scrollbar.

## Prototype and implementation plan

1. ModuleGridMod patches EditPalettePanel, EditInfoPanel and EditMode$1 in memory. It checks the original class digest before using fixed offsets. Unknown palette bytes leave the class unchanged. Other dependencies can still change independently. Direct archive edits complicate Steam updates and rollback. Shipping a replacement class would include game code. A runtime agent keeps all changes in memory.
2. Grid packs up to eight modules per row with full-width headers. Options places Search and Remove side by side. Grid.removeRow uses the original Remove position for the selected module and its actions, below the text field when search is open. Options registers four native icon buttons per UniScreen using the toolbar arrows and fleet editor icons. ModuleGridMod redirects canFlip, canFlipVertically and canVary during tile drawing. Options builds an entry for the current placement tool using the panel, screen and ship from the Search callback, then reuses those native predicates and EditMode$1$3 through $5 callbacks. Replace remains on eligible target tiles. The stats panel uses 1.25 line spacing for text, hover regions and height calculations.
3. Check additional GUI scales, locked indicators and keyboard navigation. Profile row measurement before caching. Replace build-specific offsets with descriptor-based ASM matching before public release.

## Verification

scripts/build.ps1 uses the bundled JVM with -Xverify:all, loads the transformed palette without starting graphics and tests synthetic row grouping. Check the AML log for all three transformed targets and the console for the test results. JVM verification alone cannot establish that the launcher passes the agent or that drawing works.

Manual checks still pending

- Compare stock and preview with vanilla, then Capybara and its applicable DLC content. Check tiny and large groups, collapsed headers, empty search and clearing the search.
- Scroll to a partial row, click edges, inspect tooltips, costs, selection, flip and variant controls. Check shortcuts, mode switching and search selection.
- Repeat at different scales and resolutions in standalone and conquest with locked tech, airships, landships and buildings. Compare available items to stock.
- Save a disposable design, reopen it through normal Steam launch, verify list restoration and compare design contents. Avoid overwriting existing designs.

## Resizing and artwork

ModuleGridMod replaces EditInfoPanel.draw offsets 497–502 with Grid.panelWidth(int), retaining the two native minimums. EditPalettePanel reads EditInfoPanel.myWidth for rendering, input and scrolling. Width changes use Input.keyPressed in EditPalettePanel.tick, preserving the original SPACE check. Grid.Fit compares full-height space beside the price with space beneath it and uses whichever permits a larger uniform scale. Smoke tests exercise these calculations with synthetic sizes. Close developer previews before rebuilding.

## AML integration

Only AML owns premain and Packr class visibility. ModuleGridMod implements
AirshipsMod, validates all three original resources and registers itself for
each internal class name. It checks bytes again during dispatch. A previous
transform can invalidate offsets. Avoid overlapping patches on those classes.

The release consumes a pinned standalone AML ZIP and API. Update scripts/aml.sha256
and the API hash in scripts/build.ps1 only after testing a new AML release.
The AML ZIP supplies the test loader only. Setup checks the installed loader and calls aml.ModImport in the installed manager. Module Grid does not edit Airships.json.

### Module Grid 0.2.2 verification with AML 0.1.7

The installer accepts AML 0.1.7 and newer 0.1.x releases. The mod uses the public 0.1 API. AML records successful transformations and exceptions. Module Grid uses the context logger for fingerprint warnings and the same logger name for selector file errors. Resource and dispatch checks share one SHA-256 comparison.

The Java 8 build test uses a disposable AML directory with an earlier fixture mod. It changes only the SourceFile name inside EditMode$1. The class remains loadable. Module Grid must log the mismatch, decline its label guard and continue patching EditInfoPanel. The fixture stays outside the release. The normal run verifies all three hooks, 4,500 sprite layouts, row packing and preference restoration.

The copied Packr test exercises installation and the label guard through NativeProbe. The separate Steam API check runs SteamCheck and loads EditPalettePanel. Neither test renders the editor. The [live Steam test](testing.md) covers the final packaged upgrades and editor checks with AML 0.1.7 and Module Grid 0.2.2.
