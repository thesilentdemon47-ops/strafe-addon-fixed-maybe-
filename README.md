# StrafeAI Team Addon

A separate Fabric addon for **StrafeAI 1.9.21**. It does not edit, replace, or bundle StrafeAI into the addon JAR. StrafeAI must remain installed separately in the Minecraft `mods` folder.

## Command

```mcfunction
/strafeaddon massspawn <count> <team>
```

Example:

```mcfunction
/strafeaddon massspawn 50 strafers
```

The addon asks StrafeAI to run its existing `strafe mass_spawn` command, then assigns newly created StrafeAI bot players to the requested team through StrafeAI's `Teams` API. The addon declares StrafeAI `1.9.21` as a required Fabric dependency.

## Build on GitHub Actions (no local Java or Gradle installation)

1. Create a new **public or private GitHub repository**.
2. Upload the contents of this project, including `libs/StrafeAI-1.9.21.jar`. That JAR is used only as a compile-time dependency; it is not copied into the addon output.
3. Open the repository's **Actions** tab.
4. Select **Build StrafeAI Team Addon**.
5. Click **Run workflow** (or push a commit to `main`/`master`).
6. When the workflow finishes, open the run and download the `strafeai-team-addon` artifact.
7. Extract the downloaded artifact and put the addon JAR in your Minecraft `mods` folder alongside the original `StrafeAI-1.9.21.jar`.

GitHub Actions installs Java 21 and Gradle automatically and runs the build.

## Requirements at runtime

- Minecraft 1.21.11
- Java 21+
- Fabric Loader 0.19.3+
- Fabric API for Minecraft 1.21.11
- Original StrafeAI 1.9.21 mod

## Notes

This project has not yet been tested in a live Minecraft instance. The GitHub Actions workflow compiles it and uploads the resulting JAR; a successful build does not replace an in-game compatibility test.
