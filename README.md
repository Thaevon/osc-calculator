# OSC CE MK3 Calculator (Fabric 1.21.11)

Client-side mod for TK.Paarmaa's Orbital Strike Cannon - Compact Edition MK3.
Press **O** in game to open the dashboard (rebind under Controls).

## Get the .jar with GitHub
1. Make a new GitHub repository and upload everything in this folder.
2. Check that `.github/workflows/build.yml` is there. Hidden folders are sometimes skipped by
   drag and drop; if so, use "Add file > Create new file", type that path and paste the contents.
3. Open the **Actions** tab, wait for the build to finish, and download **osc-calculator**.
4. Unzip it and put the `.jar` in your `mods` folder, along with Fabric API for 1.21.11.

## Or build on your computer
Install JDK 25, then run `./gradlew build` (Windows: `gradlew.bat build`).
The `.jar` is in `build/libs/`.

## Notes
- Origin is the powder snow, or the schematic origin (from the instruction manual).
- The cannon only covers 90 degrees. Like the web calculator, the mod does not check that
  the target is on the right side.
- The timer uses real time, like the web version.
