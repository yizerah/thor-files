# Thor Files

An **unofficial** update to the AYN Thor's system Files app (Android DocumentsUI, Android 13). It is not affiliated with AYN or Google.

The Thor's built-in Files app sucks. You pretty much need a third-party file manager, and even then, any app that asks you to pick a file or folder still opens the same clunky system app. This updates the system Files app itself to make it less of a pain.


> [!CAUTION]
> - Tested only on the AYN Thor (Android 13, OTA V1.0.0.492). Other devices or firmware versions might not boot properly.
> - Some apps may lose access to folders you picked before. Just grant it again in that app.
> - [Revert to the stock app](#reverting) before installing a Thor firmware update. I haven't tested what happens if the update includes a new Files app.
> - Don't delete or disable the original app in `/system`, and don't uninstall it with `--user 0`.
> - The script is supposed to restore the original state if the installation fails. It never failed in my tests, so I can't promise the recovery works.

## Features

- A cleaner screen with less clutter
- Folder favorites
- UI improvements
- Split window for easy browsing, copying and moving
- Search stays within the current folder
- Better controller support

### Compared with the stock app

| Split window |
|:---:|
| ![Sending a file to the other pane in a split window](img/after4.png) |
| Browse two folders at once and copy or move between them |

| Stock | Modified |
|:---:|:---:|
| ![Stock file list](img/before1.png) | ![Modified file list](img/after1.png) |
| ![Stock side panel](img/before2.png) | ![Modified side panel](img/after2.png) |
| ![Stock selection screen](img/before3.png) | ![Modified selection screen](img/after3.png) |

## Installation

### First-time install

> [!WARNING]
> ### This runs as root and can brick your device
>
> **Installing this runs a script as root that modifies a system app.** If something goes wrong, your Thor may get stuck in a boot loop or never boot again.
>
> - There is no warranty and no guarantee you can recover.
> - Back up your saves and files first.
> - **Use only the files provided in this repository's Releases.** Don't use modified copies or files from anywhere else. A tampered APK or script would get the same root access.
>
> **You are fully responsible for whatever happens when you install it.**

**Read all the steps carefully before you start. You're doing this at your own risk.**

The installer uses the "Run script as Root" option built into the Thor's settings, so it works on a stock device.

#### 1. Download the files

Download `thor-files.apk` and `thor-files-install.sh` from [Releases](../../releases) to the **`Download/`** folder on internal storage.

**The file names and location must match exactly.**


#### 2. Close running apps

Save your progress and close any running games and apps.

#### 3. Run the script

> [!WARNING]
> This step runs with root privileges, and if something goes wrong, it can brick your device.
>
> **Use only the files provided in this repository's Releases.**

Go to Settings → Thor settings → **Run script as Root**, then select `thor-files-install.sh` and run it. Make sure `Force SeLinux` is off (the default).

#### 4. Wait for two reboots

1. The screen restarts and the device reboots for the first time. **Don't touch the device after this first boot.**
2. About 10–20 seconds later, it reboots one more time.

### Updating

Once you've installed it this way, updating is easy: just open the new APK.


## Controller

| Button | Action |
|---|---|
| A | Open / select |
| B | Back / up one level |
| X | Delete |
| Y | Same as a long press |
| Select / Start | Open or close the side panel / the ⋮ menu |
| L3, R3 | Jump to the top-right buttons and back |
| L1+R1 | Split the window / close the split |
| L1, R1 | Move focus between panes |


## Reverting

1. Go to Settings → Apps → See all apps, tap `⋮` in the top right, choose `Show system`, then open **Files**.
2. On the app info screen, tap `⋮` in the top right → **Uninstall updates**, and confirm.
3. Open the Files app. If filter buttons like `Images` and `Audio` are back, you're on the stock app again.

> [!NOTE]
> To install it again, start over from [First-time install](#first-time-install). Just opening the APK won't install it over the stock app.

<details>
<summary>Tools (<code>tools/</code>)</summary>

| File | What it does |
|---|---|
| `thor-files-install.sh` | A one-liner that starts the install without a PC. It extracts `promote.sh` from the APK and runs it. |
| `promote.sh` | Runs as root on the device: `install`, `start`, `update`, `restore`. |
| `status.sh` | Checks the install location, signature and permissions. |
| `rsh.sh`, `PsExec.java` | Run a root script from a PC through AYN's `pservice`. To build `psx.dex`, compile `PsExec.java` with `javac`, then run `d8`. |

</details>

## License

[Apache License 2.0](LICENSE). This is a modified version of AOSP DocumentsUI (`android13-release`). See [NOTICE](NOTICE).
