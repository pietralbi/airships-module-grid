# Module Grid 0.2.2 live Steam and Packr verification

On 22 December 2026 both packaged upgrades passed on Windows with Airships 1.2.15.3 (Steam build 25532066, Packr, Java 8u202). AML Setup upgraded 0.1.6 to 0.1.7. The first release run passed with Module Grid 0.2.1. Module Grid Setup then upgraded 0.2.1 to 0.2.2 without changing Airships.json. The installed loader, manager and mod matched their release checksums.

The final Steam launch logged `AML 0.1.7 startup` and `Loaded modulegrid 0.2.2`. Opening **Design & Fight → Airship Editor** produced one successful transformation per target. AML logged no missed hooks, declines, warnings or errors.

| Target | Defining loader | Code source | Outcome |
| --- | --- | --- | --- |
| `EditMode$1` | `sun.misc.Launcher$AppClassLoader@18b4aac2` | `asplit-A.zip` | Transformed |
| `EditInfoPanel` | `sun.misc.Launcher$AppClassLoader@18b4aac2` | `asplit-A.zip` | Transformed |
| `EditPalettePanel` | `sun.misc.Launcher$AppClassLoader@18b4aac2` | `asplit-A.zip` | Transformed |

The loader identity suffix is specific to this JVM. The editor displayed four columns of modules with prices. Page Up widened the sidebar, Page Down restored it and Enter opened Search. Typing `z` narrowed the grid to one result. Steam confirmed exit. The original preferences and INFO logging were restored.

**Coverage limit.** Automated clicks missed the column buttons, so changing column count with the mouse remains unverified in the live editor. Automated layout and preference tests cover column calculations and persistence separately. Both Workshop installers passed local checksum and extraction checks. Publishing and subscriber delivery were outside this test.

| Installed file | SHA-256 |
| --- | --- |
| `aml-loader.jar` | `37fdd214a87141551e6cdcdc5f8073f5f7b8ae00e9431aceff4fb66da73cf31a` |
| `aml-manager.jar` | `2817e39e7873ff5a20d20368f8d291f1801a1cd98e534a07ce592c55b80a74d8` |
| `modulegrid.jar` | `48eea00e6b2c3639477e0a53c107bcd9c9096357647ba551c619d2a3ebfca613` |

See the [build and conflict tests](architecture.md#module-grid-022-verification-with-aml-017) for the automated checks.
