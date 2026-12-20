# Airships module grid preview

Experimental Java agent for Steam build 25532066. See [architecture and next steps](docs/architecture.md).

From PowerShell in this checkout, run the following with the game closed and Steam running.

```powershell
./scripts/build.ps1
./scripts/preview.ps1
```

The build uses JAVA_HOME or the locally discovered Wolfram JDK 21. Pass -Jdk with a JDK 21 root to override. Both scripts accept -Game with the game directory. Keep the checkout in place during the preview. The jar in .local contains only project classes.

The preview supplies JAVA_TOOL_OPTIONS to the child process. Exit and start normally through Steam to restore the stock UI. A Steam relaunch may drop the option. The preview launcher and visual behavior have not been tested. Use standalone design mode first. Narrow cells may crowd text and action buttons. No game files need editing.
