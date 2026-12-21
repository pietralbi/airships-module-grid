# Airships Module Grid · Workshop publishing kit

**Windows · v0.1.0-beta.2 · Script installer**

This is a publisher kit for Steam app 342560. Give Airships only the inner `ModuleGrid` folder. Subscribers double-click Install-ModuleGrid.cmd directly in the downloaded folder. The Workshop item adds no gameplay data and cannot run the Java agent from the Mods checkbox.

![Original and modified module selectors](gallery/01-comparison.png)

## Files

| Path | Purpose |
| --- | --- |
| `ModuleGrid/Install-ModuleGrid.cmd` and `Install-ModuleGrid.ps1` | Double-click entry point and readable per-user installer |
| `ModuleGrid/info.json` | Stable ID, English title and initial in-game description |
| `ModuleGrid/logo.png` | Square 536 × 536 crop of the beta 2 editor, used as the Workshop preview |
| `ModuleGrid/INSTALL.txt` | Subscriber instructions, verification, troubleshooting and uninstall |
| `ModuleGrid/Airships-Module-Grid-v0.1.0-beta.2-windows.zip` | Unchanged [GitHub beta 2](https://github.com/pietralbi/airships-module-grid/releases/tag/v0.1.0-beta.2) with Play.cmd, scripts and .local |
| `gallery/` | Five numbered images to add separately to the listing |
| `title.txt`, `description.bbcode.txt`, `change-notes.txt` | Public copy to paste into Steam |
| `SHA256SUMS.txt` | Checksums for the delivery files and gallery |

## Publisher checklist

1. **Check eligibility first.** This is an unconventional Workshop item containing Windows scripts, a launcher and Java agent inside a ZIP. Confirm that the game developer and Steam permit this distribution method before publishing. The local archive test does not establish approval or live delivery. If unsupported, use a Steam Community guide with the screenshots and link to the GitHub release instead.
2. Extract the publisher kit to a temporary location. Close Airships. Open `%APPDATA%\AirshipsGame\mods` using Win + R and copy **only ModuleGrid** there. The final path must be `%APPDATA%\AirshipsGame\mods\ModuleGrid\info.json`. Keep the player ZIP intact. Leave the gallery and publisher notes outside the mod. Never place the publisher folder in the Steam subscription cache.
3. Launch Airships normally through Steam. Open Settings & Info → Mods. Select **Airships Module Grid [Windows | Installer]**. Check the square screenshot, name and description. The game assigns the Mods category. There is no need to run the agent to upload.
4. **Publish to Steam can make the item public immediately.** The inspected build requests public visibility on first upload. Use this action only when ready to publish. Review Steam's current terms and any confirmation prompts. Record the resulting item URL and ID.
5. On the Workshop item page, open the owner editing tools. Use the supplied title and paste the contents of [description.bbcode.txt](description.bbcode.txt) into the description. Check the rendered numbered steps, Windows path and links. Attach the five images below in order. Use the supplied change notes if available. The in-game uploader uses the short info.json text initially.
6. Verify delivery through a separate subscription without the publisher copy installed. Follow [INSTALL.txt](ModuleGrid/INSTALL.txt), compare the ZIP hash to GitHub, run `.\Play.cmd -Check` in the installed directory and open the editor using the desktop shortcut. Verify normal startup from Steam too. If any file is absent or blocked, take down or hide the item and investigate before advertising it. Do not disguise or rename blocked file types.

## Gallery order and captions

1. [Before and after](gallery/01-comparison.png) — Compare the original list with four columns of module previews.
2. [Original editor](gallery/02-original.png) — Resources in the standard single-column list.
3. [Grid](gallery/03-grid.jpg) — Prices stay visible across Command and Crew and Lift.
4. [Selection](gallery/04-selection.jpg) — A selected slope with horizontal flip, vertical flip and variant actions.
5. [Windows setup](gallery/05-install.png) — Subscribe, find the installer and use the desktop shortcut.

These are real in-game captures, with a square screenshot crop and two captioned layouts. The comparison uses different categories and ships. No generated illustration is included.

## Updates

Keep the same folder and mod ID. Replace the old ZIP with one verified new release, update the filenames, version and checksum in the installer and instructions, then use **Update on Steam** for the existing item. Recheck the description and gallery afterward. Subscribers rerun the installer after sync.

## Validation and sources

The installed game's ZipUtils.enzip and ZipUtils.unzip preserved all six files byte for byte in a local round trip. Steam upload, subscription sync and account permissions remain untested. The actual mod runs through the separate Windows launcher. See the [developer's modding guide](https://www.zarkonnen.com/airships/modding_guide), [Airships Workshop](https://steamcommunity.com/app/342560/workshop/) and [Steam Workshop terms](https://steamcommunity.com/sharedfiles/workshoplegalagreement).
