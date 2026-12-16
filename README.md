# sabrina-lineageos

Working notes, scripts and local changes for building **LineageOS 23.2 (Android 16)** for the
**Chromecast with Google TV 4K (sabrina)** and running it on one device.

This is a learning project on a single, expendable Chromecast. It is not a ROM release: there are no images,
no Google files and no signing keys here.

> **Read the brick rules before touching a device:** the [runbook](sabrina-lineageos-runbook.md#brick-avoidance-rules-non-negotiable)
> and upstream's [RISKS.md](https://github.com/fidalgojoao/lineageos-23.2-sabrina/blob/main/docs/RISKS.md).
> A factory reset or an OTA can relock the bootloader for good.

![Home screen](launcher/screenshot-home.png)

## Based on

Everything here sits on top of **[fidalgojoao/lineageos-23.2-sabrina](https://github.com/fidalgojoao/lineageos-23.2-sabrina)**
by João Fidalgo, the Android 16 port for this device. That repo supplies the device tree
(`device/google/sabrina16`), the pinned source manifests, the patches to AOSP, LineageOS and the kernel, and the
guides this project followed.

- Built from upstream commit `d50e03b` (2026-11-02), recorded in [tree-patches/ROM-REPO-COMMIT](tree-patches/ROM-REPO-COMMIT).
- A fork of that exact commit is kept at [R0x7/lineageos-23.2-sabrina](https://github.com/R0x7/lineageos-23.2-sabrina).
- Source base: AOSP `android-16.0.0_r4` + LineageOS `lineage-23.2`, pinned by upstream's manifest.
- Stock build the device was on: `UTTC.250917.004`.

Upstream in turn depends on **[oddsolutions/sabrina-unlock-v2](https://github.com/oddsolutions/sabrina-unlock-v2)**
(Nolen Johnson, Jan Altensen, Ray Volpe) for the bootloader unlock, which uses
[k-o-n-t-o-r/ghostlock-sabrina](https://github.com/k-o-n-t-o-r/ghostlock-sabrina) for temporary root. Full credits
are in upstream's [CREDITS.md](https://github.com/fidalgojoao/lineageos-23.2-sabrina/blob/main/CREDITS.md).

None of upstream's files are copied here. To rebuild you need both repos.

## How this differs from upstream

| | Upstream | This project |
|---|---|---|
| How the image is made | Source build, then edits to the finished image by its `scripts/pipeline/` | Source build only, plus the three small patches in `tree-patches/` and the scripts in `kernel/` and `images/` |
| SELinux | Tested permissive | Enforcing since 2026-12-06 |
| Home screen | Google TV launcher | Own launcher, `SabrinaHome` |
| Signing | Guide for `sign_target_files_apks` | Own keys set in the product makefile; APKs re-keyed, APEX modules still on AOSP test keys |
| Speed | Stock vendor tuning | CPU, dexopt and governor changes, measured before and after |
| Extra stock apps | Gboard, Google screensaver, TVAxel remote setup, added by image edits | Gboard only, built in from the tree; own screensaver |

## What was done

The full log, with dates, checksums and every dead end, is the [runbook](sabrina-lineageos-runbook.md). In short:

1. **Unlock (2026-12-06).** Bootloader unlocked with sabrina-unlock-v2 from a persistent Ubuntu live USB written by
   [make-live-usb.py](make-live-usb.py). `env` backed up off the device.
2. **Build host.** WSL2 (Ubuntu 26.04, 20 GB RAM, 32 GB swap). `repo sync` is 185 GB.
3. **System image (2026-12-05).** Upstream's device tree and 13 patches, then two build fixes upstream's guide
   doesn't mention: a source manifest ninja expects (`out/sabrina-source-manifest.xml`), and a duplicate Bluetooth
   property that stops the build at 96 %. [tree-patches/sabrina-build.sh](tree-patches/sabrina-build.sh) does the whole build.
4. **Kernel (2026-12-05).** Android 16 storage needs `CONFIG_DM_DEFAULT_KEY`, which the stock 5.15 kernel lacks.
   Rebuilt from `kernel/common` `c0bad795ed1a` + Google's Amlogic driver tree with 91 Amlogic patches, the stock
   config and the stock compiler (clang `r487747c`). All 1,851 symbol CRCs the stock modules import match, so the
   stock vendor modules still load.
5. **Images (2026-12-05).** `boot` = stock boot + the new kernel + an edited fstab + our AVB key. `vendor` = stock
   vendor with two files added and its fstab edited. `super` and `vbmeta` assembled and signed with our own AVB key. A bit-exact stock rollback
   set is built first.
6. **First flashes (2026-12-06).** Flashed from WSL through usbipd with a guarded script that writes only `super`,
   `boot` and `vbmeta`. Two boot failures found and fixed in source:
   - `system_server` crash loop: TvSettings uses `HDMI_CEC` without an allowlist entry.
   - Setup wizard crash loop: three setup wizards installed, so Android granted the network-setup permission to none.
7. **SELinux enforcing (2026-12-06).** Denials grouped with [avc.py](avc.py) (233 unique rules under permissive),
   trial-booted enforcing from RAM, then flashed without upstream's diagnostic watchdog.
8. **Remote dropping out (closed 2026-12-07).** Fixed by turning Bluetooth LE privacy off in the build *and*
   re-pairing the remote once. The 30-minute disconnect that remains is the remote's own idle timer.
9. **Own home screen (2026-12-07).** `SabrinaHome` replaces Google TV home: a row of app cards (most recently opened
   first), clock, weather, a rotating background photo and a gear menu of settings shortcuts.
10. **Speed pass (2026-12-08).** Numbers below.
11. **Own release keys (2026-12-14/15).** Flashed with a wipe. The first build had no Bluetooth because the SELinux
    policy still expected the test-key Bluetooth certificate; one more makefile line fixed it.
12. **Power mode (2026-12-15).** Balanced / High / Low in the gear menu, switching the CPU governor through a small
    system app (`SabrinaPower`).
13. **Lineage recovery (2026-12-15).** Replaces stock recovery, whose factory reset erases `env` and relocks the
    bootloader. Stock recovery image + Lineage's recovery built from the tree + our kernel; trusts only our own
    release key. RAM-booted first, then flashed to `recovery` alone and booted from there; the menu works with the
    device button.
14. **Home screen, round two (2026-12-15).** After a survey of other TV devices and launchers
    ([reports/](reports/Android%20TV%20feature%20gap%20analysis.md)):
    - Apps installed without a TV entry are listed; holding OK on a card opens its menu (favourite, move, hide,
      App info, Force stop, Uninstall); order is favourites, then Android's own record of most recent use.
    - The remote's YouTube and Netflix buttons open whichever app is chosen for each in that menu.
    - Own screensaver ("Photos and clock") and a button beside the gear that starts the chosen screensaver.
    - Gear menu: sleep timer, Restart, show hidden apps, back up and restore the home screen's settings.
    - Stock Gboard for TV replaces the Leanback keyboard.

### Speed, before and after

Measured on the device with [bench/bench.ps1](bench/bench.ps1), median of 3. Raw results are in `bench/`.

| | Before | After |
|---|---|---|
| Cold start to first frame: Settings / YouTube / Play Store / Netflix | 767 / 869 / 816 / 1105 ms | 690 / 777 / 667 / 995 ms |
| Return to home | ~135 ms | ~70 ms |
| Reopen YouTube from the background | 186 ms | 119 ms |
| Home screen frame time, 50th / 90th / 99th percentile | 26 / 36 / 57 ms | 22 / 25 / 28 ms |
| Launcher memory, home visible | 115 MB | 30 MB |

"After" is with the `performance` governor. The flashed default (Balanced: `schedutil` with a 1.5 GHz floor) is
within 2–8 % of it and ran about 1 °C cooler after the benchmark.

## Changes on top of upstream's tree

These three files are every local edit to the source tree. [tree-patches/make.sh](tree-patches/make.sh)
regenerates them and checks its own output.

| Patch | What it changes | Why |
|---|---|---|
| [device_google_sabrina16.patch](tree-patches/device_google_sabrina16.patch) | `SabrinaHome` + `SabrinaPower` instead of the Google TV launcher | Own home screen |
| | `SabrinaGboard` (stock Gboard for TV from `proprietary/`) instead of `LeanbackIME` | Keyboard |
| | `TvProvision` and `LineageSetupWizard` kept out of the image | Setup wizard crash loop |
| | `bluetooth.core.gap.le.privacy.enabled=false` | Remote stopped reconnecting |
| | Cortex-A55 CPU variant, `pm.dexopt.shared=speed`, `speed`-compiled system_server, low-RAM overlay, cached-process cap of 32 | Speed |
| | Default certificate and Bluetooth sepolicy certificate point at own keys | Release keys |
| [device_generic_goldfish.patch](tree-patches/device_generic_goldfish.patch) | Removes `bluetooth.profile.bas.client.enabled=false` | It contradicts the device tree's `=true` and fails the build |
| [packages_apps_TvSettings.patch](tree-patches/packages_apps_TvSettings.patch) | Allowlists `HDMI_CEC` for TvSettings | `system_server` crash loop on first boot |

## What's in this repository

| Path | Contents |
|---|---|
| [sabrina-lineageos-runbook.md](sabrina-lineageos-runbook.md) | The full dated log of the project |
| [tree-patches/](tree-patches) | Local source-tree changes, the script that regenerates them, the build script |
| [kernel/](kernel) | Fetch, prepare, build and ABI-check the kernel (`01` to `05`) |
| [images/](images) | Rollback set, `boot`, `vendor`, `super`/`vbmeta` assembly, guarded flashing, debug boot image, recovery image |
| [launcher/](launcher) | `SabrinaHome` (home screen, screensaver, remote buttons), `SabrinaPower`, and the framework overlay and permission list they need; `sync.sh` copies it into the tree |
| [bench/](bench) | Speed benchmark, temperature logger for long playback, a minimal adb client for Windows, results |
| [avc.py](avc.py) | Groups SELinux denials from logs into unique rules |
| [make-live-usb.py](make-live-usb.py) | Writes a persistent Ubuntu live USB from Windows |

Not here, on purpose: signing keys, the AVB key, proprietary blobs, the stock OTA, device backups, built images.

## Rebuilding

Paths are the ones the scripts expect, all in the WSL home folder. Run the scripts from WSL.

1. Unlock the device with sabrina-unlock-v2 and back up `env`.
2. Clone upstream into `~/lineageos-23.2-sabrina` at the commit in `tree-patches/ROM-REPO-COMMIT`. Follow its
   `docs/BUILDING.md` to sync the source into `~/android16`, copy the device tree, apply its patches and extract the
   proprietary files from your own stock OTA (kept at `~/sabrina-stock/ota/`).
3. Apply this project's changes and copy the launcher in:
   ```
   cat tree-patches/*.patch | patch -p1 -d ~/android16
   bash launcher/sync.sh
   ```
4. Make your own keys with `development/tools/make_key` and copy them to `~/android16/vendor/lineage-priv/keys/`.
5. Build the system image: `bash tree-patches/sabrina-build.sh`
6. Build the kernel: `kernel/01-fetch.sh` to `kernel/05-check-abi.sh`, in order (`04` and `05` take `dmkey`).
7. Assemble: `images/01-stock-rollback.sh` to `images/04-assemble.sh`, in order.
8. Flash: `images/05-flash.sh preflight`, then `install --authorized` (wipes) or `update --authorized` (same keys, no wipe).
9. Recovery: build its programs (the command is in the header of `images/07-recovery.sh`), run that script, try the
   image with `fastboot boot`, then `images/05-flash.sh recovery --authorized`.

## Current state

Running on the device: enforcing SELinux, own kernel, own home screen, own release keys, Lineage recovery,
unlocked bootloader.

Not done or not tested:

- HDR, DRM video, Cast and audio formats.
- Voice: the Assistant button opens Google's voice search, but the device is not signed in to Google and the
  remote's microphone has not been tried with a real press.
- Temperature during long 4K playback. [bench/temp-log.ps1](bench/temp-log.ps1) is ready to log it; no run yet.
- APEX modules are still signed with AOSP test keys.
- Upstream's extra stock apps and overlays are not in the build.
- A factory reset in the new recovery. That it spares `env` is read from code only, so the rule stays: never reset.

## Licence and disclaimer

Upstream's own files are Apache-2.0 and its kernel patches GPL-2.0; see its
[NOTICE](https://github.com/fidalgojoao/lineageos-23.2-sabrina/blob/main/NOTICE). The patches in `tree-patches/`
modify upstream, AOSP and LineageOS files and stay under those projects' licences.

Unofficial, not affiliated with Google or LineageOS. Android, Google TV and Chromecast are trademarks of Google LLC.
You are responsible for any damage to your device.
