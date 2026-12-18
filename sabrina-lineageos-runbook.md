# LineageOS 23.2 on Chromecast with Google TV 4K (sabrina) — Build & Flash Runbook

Target device: **Chromecast with Google TV 4K (sabrina) ONLY** — not the HD. (Retail model code **GZNRL** = the 4K.)
Target stock build: **UTTC.250917.004**, security patch **2025-10-01**.
Status: experimental, one-device test build. SELinux permissive. DRM/Cast/HDR untested.
Treat this Chromecast as expendable.

**Purpose: learning project — building the OS is the goal.** This is NOT required to use Jellyfin
(the Jellyfin Android TV app runs fine on stock). So keep a backup streamer, or Jellyfin-on-stock,
running in parallel — the household shouldn't depend on this build succeeding. That removes all
pressure and lets you brick-and-learn freely.

## Repos
- Unlock (prerequisite): https://github.com/oddsolutions/sabrina-unlock-v2
- ROM (build-it-yourself): https://github.com/fidalgojoao/lineageos-23.2-sabrina
- Temp root used by unlock: https://github.com/k-o-n-t-o-r/ghostlock-sabrina
- GApps (added via local manifest): MindTheGapps vendor_gapps_tv

## Reference docs (in the ROM repo — read before the matching phase)
- `RISKS.md` — brick triggers; read FIRST
- `BUILDING.md` — the build steps (Phases 3–7)
- `SIGNING.md` — generating + using your own release keys
- `INSTALL.md` — exact flash + rollback commands  ← **pull these in before Phase 8**
- `KNOWN-ISSUES.md` — what's broken / untested
- `ROOT-CAUSES.md` — why each thing broke and how it was fixed (best doc for learning + debugging)
- `SELINUX-API-MIGRATION-REVIEW.md` — for moving to SELinux enforcing later
- `scripts/README.md` — how the tested images were actually assembled (build-then-patch, not one clean build)

## Build strategy (learning project)
Get the **system image building first (Phases 3–5) before touching the kernel (Phase 6).** The system
build teaches the AOSP toolchain on forgiving ground; the kernel is the one genuinely hard step
(ABI/CRC matching). First real milestone: `m` produces a signed system image. Don't save the scary
part for last — get fluent with `lunch`/`m` first.

## Machine split (decided)
- **Build** → WSL2 on the PC (persistent, on SSD)
- **Unlock** → PC booted from an Ubuntu LTS live USB (native Linux + powered USB-C port)
- **Flash** → back in Windows (`fastboot` runs natively)
- Old 2014 laptop: not used (no USB-C port)

Build and unlock are independent; do them in any order. Only hard rule: **unlock before flash**.

---

## Hardware checklist
- [x] Confirmed it's the 4K (sabrina), not HD — GZNRL
- [x] USB-C **to** USB-C **data** cable (A-to-C can't power the device to boot)
- [x] Ubuntu LTS ISO for the live USB (64-bit) — 24.04.5.1 desktop, `Downloads\ubuntu-iso\`, SHA-256 checked
- [ ] ~500 GB free on the drive backing WSL

---

## Phase 1 — Unlock (live-USB Ubuntu on the PC)
Install tools: `adb`, `fastboot`, `python3`, `mke2fs` (package `e2fsprogs`).
1. On the Chromecast: Settings → System → About → click "Android TV OS build" 7x → enable USB debugging, accept "always allow".
2. Connect via USB-C-to-C, let it boot fully.
3. Clone sabrina-unlock-v2, run `./unlock.sh`, follow prompts. Flaky — swap port/cable and retry; can take several attempts.
4. **BACK UP `env` and `bootloader`** with the unlock tool. This is the lifeline. Keep private (holds serial/MAC).
5. **Copy those backups OFF the live session before rebooting** (second USB stick / scp), or use a *persistent* live USB. A plain live session is RAM-only — reboot = backups gone.
6. Verify: `fastboot getvar unlocked` → `yes`.

Lock-state checks:
- `adb shell getprop ro.boot.flash.locked` → `0` means unlocked
- `fastboot getvar unlocked` → `yes` means unlocked
- NOTE: "OEM unlocking" showing disabled in Dev Options is normal here and means nothing.

---

## Phase 2 — WSL2 build host
- `.wslconfig` at `C:\Users\Hunter\.wslconfig`: set `memory=` high (16 GB min, 24–32 better) and **`swap=32GB`** (15 GB RAM + 4 GB swap *hung* mid-build per docs).
- Work inside the WSL ext4 home (`~/android16`), **never** under `/mnt/c/...`.
- Install `repo` + AOSP build dependencies.
- Run long builds under `tmux`/`screen` so WSL doesn't shut the VM down partway.
- Have your own copy of the stock UTTC.250917.004 OTA (linked from the unlock project).

---

## Phase 3 — Sync source
```
mkdir android16 && cd android16
repo init -u https://github.com/LineageOS/android.git -b lineage-23.2
cp /path/to/repo/manifests/platform-manifest-pinned.xml .repo/manifests/sabrina-pinned.xml
repo init -m sabrina-pinned.xml
mkdir -p .repo/local_manifests
cp /path/to/repo/manifests/gapps-local-manifest.xml .repo/local_manifests/   # SKIP — see note
repo sync -c -j4
```
NOTE (2026-12-05): the pinned manifest already contains `vendor/gapps_tv` at the same revision, so
adding the local manifest too fails with `duplicate path vendor/gapps_tv`. Left it out.
ROM repo is cloned at `~/lineageos-23.2-sabrina` (that's `/path/to/repo`); `repo init` used `--git-lfs`.
Base: AOSP `android-16.0.0_r4` + LineageOS `lineage-23.2` (pinned).

## Phase 4 — Device tree, patches, blobs
```
cp -r /path/to/repo/device/google/sabrina16 device/google/
/path/to/repo/scripts/apply-patches.sh "$PWD"
# extract system, vendor, product from your stock OTA, then:
/path/to/repo/scripts/extract-proprietary.sh /path/to/stock/product device/google/sabrina16/proprietary
```
Proprietary blobs stay local — never commit/publish.

NOTE (2026-12-14): every local edit on top of the ROM repo is in this project's `tree-patches/` — one patch per
tree project, regenerated by `bash tree-patches/make.sh` (run it after any tree edit; it checks its own output).
On a fresh tree, after the commands above: `cat tree-patches/*.patch | patch -p1 -d ~/android16`, then
`bash launcher/sync.sh`, then copy the signing keys in (Phase 7).
ROM repo commit this was built from: `tree-patches/ROM-REPO-COMMIT` (`d50e03b8…`). It is a one-person repo, so a
fork is kept at https://github.com/R0x7/lineageos-23.2-sabrina (public, as forks of public repos are).
`~/sabrina-build.sh` is now a link to `tree-patches/sabrina-build.sh`.

NOTE (2026-12-05): stock OTA is done, all under `~/sabrina-stock/` in WSL:
- `ota/sabrina-ota-0d0a14a0.zip` — UTTC.250917.004, from the link in the unlock README; SHA-1 matches the URL,
  SHA-256 matches the one pinned in the ROM repo's `extract_stock_partitions.py`. **Never sideload this zip.**
- `partitions/{system,vendor,product,odm,system_dlkm}.img` — ext4, rebuilt with that script (needs `python3-brotli`).
- `product/` — unpacked with `debugfs -R 'rdump / product'`; this is `/path/to/stock/product`.
The OTA zip also holds stock `boot.img`, `vbmeta.img`, `recovery.img`, `dt.img` — needed in Phase 7.

## Phase 5 — Build system image
```
source build/envsetup.sh
source vendor/lineage/vars/aosp_target_release
lunch lineage_gsi_sabrina16 "$aosp_target_release" user
m -j4 systemimage checkvintf lpmake lpdump
```
NOTE (2026-12-05): before `lunch`, generate `out/sabrina-source-manifest.xml` with
`python3 .repo/repo/repo manifest -r -o out/sabrina-source-manifest.xml`. BUILDING.md omits this; without it
ninja fails with `'out/sabrina-source-manifest.xml' ... missing and no known rule to make it`
(the vendor/lineage patch expects it; the author's `apply_build_fixes.py` made it). `~/sabrina-build.sh` does all of this.
Ubuntu 26.04 got through soong + kati fine, so the host toolchain is OK at least that far.

NOTE 2 (2026-12-05): build #2 ran 3 h to 96% (124978/129968) then failed in `product-build.prop`:
`found duplicate sysprop assignments: bluetooth.profile.bas.client.enabled=false / =true`.
The device .mk sets `=true` (remote battery level); `device/generic/goldfish/product/bluetooth.prop` sets `=false`.
Local fix: deleted that one line from the goldfish prop file (uncommitted change in `device/generic/goldfish`).
The author never hit this — they flipped the prop by editing the finished image (`update_release_set.py`).

## Phase 6 — Kernel (the hard step)
Stock 5.15 lacks `CONFIG_DM_DEFAULT_KEY`, which A16 storage needs.
- Source: stock kernel `5.15.170-android14-11-gf4a1f03072af` (`kernel/common` at `f4a1f03072af` + Amlogic driver repo from Google's Nest open-source manifests)
- Toolchain: clang `r487747c`, pahole 1.23
- Apply Amlogic patchset, then the two patches in `patches/kernel/`
- Set `CONFIG_DM_DEFAULT_KEY=y`
- Keep module symbol CRCs matching stock so stock vendor modules still load (that's what the ABI patch is for)

NOTE (2026-12-05): done. Scripts are in this project's `kernel/` folder, run in order from WSL
(`bash /mnt/c/Users/Hunter/Projects/sabrina-lineageos/kernel/NN-*.sh`); everything lands in `~/sabrina-kernel`.
- `01-fetch.sh` — `kernel/common` @ `c0bad795ed1a` (5.15.170) + Amlogic driver tree @ `997cd70d4a77`. The
  `f4a1f03072af` in the stock version string is NOT an upstream commit — it's Google's tree after patching.
- `02-stock-reference.sh` — from the OTA's `boot.img`: stock config (embedded, 1,977 options), version string,
  and the CRC of every kernel symbol the stock modules import. Stock kernel is **LZMA**-compressed, header v2.
  Stock modules are in TWO places: 126 in `vendor/lib/modules` + **17 in the boot ramdisk** (usb, thermal, mmc_block…).
- `03-prepare.sh` — 91 Amlogic patches (`git am`), clang r487747c (build 10087095, same as stock), pahole 1.23.
- `04-build.sh baseline|dmkey` — stock config through plain `make LLVM=1` (NOT Amlogic's build system; the ROM
  author's real build scripts aren't published). `.scmversion` forces the release string, which modules check.
- `05-check-abi.sh baseline|dmkey` — release string + all imported symbol CRCs vs stock.
Results: baseline = same release, same Image size as stock (28,600,328), 1,851/1,851 CRCs match.
dmkey (`CONFIG_DM_DEFAULT_KEY=y` + the two ROM patches) = same, 1,851/1,851, driver confirmed built in.
**Kernel to use in Phase 7: `~/sabrina-kernel/out/dmkey/arch/arm64/boot/Image`** (raw; must be LZMA'd for boot.img).
Stock `boot.img` pieces (kernel, ramdisk, dtb, header values) are unpacked in `~/sabrina-kernel/stock/`.
Bash gotcha that bit three times: `cmd | grep -q` / `grep -m1` under `set -o pipefail` fails when it MATCHES.

## Phase 7 — Assemble + sign
Images needed: matching `boot`, `super`, `vbmeta` (+ optional `recovery`).
- `lpmake`: size `2084569088`, metadata `65536`, 2 slots, group `amlogic_dynamic_partitions` = `2080374784`, block `4096`
- Partition sizes: super 2,084,569,088 / boot 16,777,216 / vbmeta 2,097,152 / recovery 25,165,824
- `vbmeta`: signed with your key, rollback index 0, flags 0
- **Generate your own release keys and sign** (SIGNING.md). Your key in `otacerts.zip` is what makes the Updater accept your zips and reject stock/hostile ones.

NOTE (2026-12-05): done, except APK release-key signing. Scripts are in this project's `images/` folder, run in
order from WSL; output in `~/sabrina-images/`.
- `01-stock-rollback.sh` → `~/sabrina-images/stock/{super.sparse.img,boot.img,vbmeta.img}` — the **rollback set**.
  All 8 stock images verify against Google's signed vbmeta, so they are bit-exact.
- `02-boot.sh` → `rom/boot.img`: stock boot + our kernel (LZMA, same container as stock) + ramdisk with the
  edited fstab and our AVB public key + ` sabrina.selinux=permissive` on the cmdline. Repacking the *stock*
  pieces reproduces stock boot byte-for-byte, so the recipe is faithful. Stock header values kept (os 14.0.0, 2025-10).
- `03-vendor.sh` → `rom/vendor.img`: stock vendor + `/etc/cgroups.json` + edited `/etc/fstab.amlogic`.
  File-by-file diff against stock: exactly those two changes. Same partition size as stock.
- `04-assemble.sh` → `rom/{super.sparse.img,vbmeta.img}`: system re-signed with our AVB key, 4 MiB placeholder
  `product`, stock `odm`/`system_dlkm`/`dt`/`dtbo`. vbmeta: rollback 0, flags 0, all 8 images verify.
- fstab edit (both copies): `/product` line removed; system `avb_keys=/avb/sabrina.avbpubkey`.
- **AVB key: `~/.android-certs/avb.pem` (WSL, no passphrase). BACK IT UP OFFLINE.** Lose it and the next build
  needs a wipe. Never copy it into this project folder or any repo.
- **SELinux is permissive via the ROM's diagnostic init patch** (`patches/diagnostic/system_core-init-watchdog.patch`,
  applied in `~/android16/system/core`), which BUILDING.md says to skip. Reason: the author's boot-tested builds
  all used it; an enforcing build was never booted and had known `vendor_init` denials. It also adds a boot
  watchdog: if boot doesn't complete in 150 s (900 s once zygote is up) it warm-reboots to the **bootloader** —
  not recovery. Remove it (`git checkout` in system/core, rebuild, `SELINUX=enforcing 02-boot.sh`) before daily use.
- NOT done: APKs are still signed with public **test-keys** (fine for a boot test, not for daily use). SIGNING.md
  step 3 needs `target-files-package`, which this product config disables. Switching keys later needs `fastboot -w`.
- **Own release keys: FLASHED WITH A WIPE 2026-12-14 23:04** (`05-flash.sh install --authorized`, log
  `~/sabrina-images/install-releasekeys-20261214.log`): preflight OK, `super` in 17 pieces (143 s), `boot`, `vbmeta`
  all OKAY, `fastboot -w` re-made userdata/cache/metadata, still unlocked, rebooted. **First boot NOT confirmed
  from the PC**: a wiped device has no adb until USB debugging is turned on again.
  **THAT BUILD WAS BROKEN: no Bluetooth, so no remote** (user: setup wizard shows only "Restart now", remote will
  not pair). Cause, found offline: the Bluetooth app is signed with `keys/bluetooth`, but the SELinux policy
  (`plat_mac_permissions.xml`) takes its Bluetooth cert from `build/make/target/product/security/` unless
  `PRODUCT_MAINLINE_BLUETOOTH_SEPOLICY_DEV_CERTIFICATES` is set (`build/make/core/config.mk`). Wrong cert → the app
  gets `seinfo=default` → no SELinux domain → Bluetooth cannot start. The first check only looked for the platform
  cert in the policy. Fix: second line in the mk, `PRODUCT_MAINLINE_BLUETOOTH_SEPOLICY_DEV_CERTIFICATES :=
  vendor/lineage-priv/keys`. Check after any key change: all six policy signers (platform, media, network_stack,
  sdk_sandbox, bluetooth, nfc) are our certs.
  **Fixed set built 2026-12-15 07:24, FLASHED WITH A WIPE the same morning** (log
  `~/sabrina-images/install-releasekeys-btfix-20261215.log`, all steps OKAY, still unlocked, rebooted; first boot
  not confirmed from the PC). Checks made before the flash: all six signers ours, read back out of
  `rom/system.img` itself; Bluetooth.apk signer = the policy's bluetooth entry.
  **Confirmed on the device 2026-12-15 18:10 (debug RAM boot, logs `~/sabrina-images/logs/20261215-restartnow/`):**
  `release-keys`, `flash.locked=0`, Bluetooth ON with 0 crashes, Chromecast Remote bonded, Wi-Fi on RX2.4.
  **The user still saw "Restart now": that screen is SetupWraith's `CheckinConnectionErrorState`** — the Pi-hole
  `android.googleapis.com` rule blocks the check-in (see Status), nothing to do with keys or Bluetooth. Restarting
  just repeats it. In that boot the wizard was taken past it into basic mode (no Google account) and landed on
  SabrinaHome, so the wizard → SabrinaHome hand-off after a wipe works. For a wipe: turn that Pi-hole rule off
  BEFORE the setup wizard, back on after sign-in.
  **Button → fastboot that worked (twice):** plug in with the button NOT pressed, press it within about a second,
  hold ~5 s (u-boot's `upgrade_key` check). **Holding the button while plugging in gave Amlogic USB burn mode
  instead** (`1b8e:c003` "GX-CHIP", black screen; seen 3× 2026-12-15). Send nothing to it in that mode; unplug
  and replug to leave it. After `fastboot boot` the adb identity (`4ee7`) would not attach to WSL; the Windows adb
  server had it — use `bench/adbtcp.ps1`.
  Route used instead of SIGNING.md step 3: one line at the end
  of `lineage_gsi_sabrina16.mk`, `PRODUCT_DEFAULT_DEV_CERTIFICATE := vendor/lineage-priv/keys/releasekey` (in
  `tree-patches/`). The build signs with those keys directly, and that path makes it report `release-keys`.
  - Keys: `~/.android-certs/release/` (ten pairs, made with `development/tools/make_key`, no passphrase, like the
    AVB key), copied to `~/android16/vendor/lineage-priv/keys/`. On a fresh tree:
    `mkdir -p vendor/lineage-priv/keys && cp ~/.android-certs/release/* vendor/lineage-priv/keys/`.
    Backed up with the AVB key (see Status). Lose them and the next build needs a wipe.
  - Checked in the built image: 85 APKs signed by our keys (42 platform, 36 releasekey, 3 shared, 2 media,
    2 networkstack), 13 Google prebuilts keep Google's signatures, none left on an AOSP test key;
    `ro.build.tags=release-keys`; `otacerts.zip` and the sepolicy `plat_mac_permissions.xml` carry our certs.
  - **`~/sabrina-images/rom/` holds the fixed set** (super `725f8bc9…3372ba5e`, boot `6a3f0edc…` unchanged, vbmeta
    `6c9789fc…6ec905f9`; the broken first set was overwritten) and it is what is on the device. Later builds signed with the same keys go on with `update`
    (no wipe). To redo after the wipe: setup wizard (decline every update prompt), re-pair the remote, sign in,
    reinstall apps, USB debugging on, then the Phase 11 runtime settings and `ota_disable_automatic_update 1`.
  - The last test-key build (07:55 speed build) is kept at `~/sabrina-images/rom-speed-schedutil-20261208/`.
    Going back to it needs a wipe (`install`, not `update`): the keys differ.
  - Limit: the 36 APEX modules keep AOSP's test keys (container and payload). This route only re-keys APKs;
    re-keying APEXes needs SIGNING.md step 3 (`sign_target_files_apks`).
- NOT known: BUILDING.md says vendor also got "sepolicy adjustments" — no published script shows what. Stock
  vendor sepolicy is unchanged here; under permissive that should only matter if the policy fails to compile.

## Phase 8 — Install (Windows fastboot)
NOTE (2026-12-05): INSTALL.md says Windows fastboot was unreliable for the author; their tested setup was Linux
`fastboot` in WSL with the device forwarded by usbipd-win. So flashing is planned from **WSL**, not Windows:
`fastboot`/`adb` are built from the tree (`~/android16/out/host/linux-x86/bin/`, via `TARGETS='fastboot adb' ~/sabrina-build.sh`).
Built 2026-12-05, both run (`fastboot version 36.0.1`, `adb 1.0.41`); not yet used against a device.

**Boot-test sequence** (decided 2026-12-05: boot-test with test-keys first, sign apps later):
0. Before anything: device unlocked (Phase 1), `env`/`bootloader` backups off the live USB, AVB key backed up.
   Install usbipd-win on Windows (needs admin): `winget install usbipd`. Then, admin PowerShell, device plugged in:
   `usbipd list` → `usbipd bind --busid <id>` → `usbipd attach --wsl --auto-attach --busid <id>`
   (auto-attach matters: the device re-enumerates every time it switches between Android and fastboot).
1. Get to the bootloader: `adb reboot bootloader` from stock, or the button.
2. `bash images/05-flash.sh preflight` — read-only: unlocked=yes, product=sabrina, real bootloader, partition sizes.
3. `bash images/05-flash.sh install --authorized` — checksums, flashes super/boot/vbmeta only, re-checks unlocked, `fastboot -w`.
4. `bash images/05-flash.sh reboot --authorized`. First boot 2–3 min; a long logo is normal. The watchdog returns
   the device to the **bootloader** by itself if boot hasn't completed in 150 s (900 s once apps start loading).
5. Booted: decline every update, enable USB debugging, `adb shell settings put global ota_disable_automatic_update 1`,
   `adb shell getprop ro.boot.flash.locked` → `0`.
6. Back in the bootloader instead = boot failed. **Do not unplug power** (the failed boot's log lives in RAM). Then:
   `bash images/05-flash.sh restore --authorized` → `fastboot boot ~/sabrina-images/stock/boot-debug-RAMBOOT-ONLY.img`
   → `adb logcat -L -d -b all > failed-boot.txt` and `adb bugreport`. Stock is now running with NO OTA blocks: keep it off Wi-Fi.
   (`06-debug-boot.sh` built that image: stock boot with adb forced open. RAM-boot only, never flash it. Untested.)
The rollback set's three SHA-256s are identical to the ones hard-coded in the author's own restore script
(`watchdog_trial.py`), so it is the same set they restored with.
**Preflight passed 2026-12-06** (device in fastboot, usbipd 5.3.0, bus `2-1`, attached to WSL):
`unlocked=yes`, `product=sabrina`, real bootloader `01.01.250121.051205`, super/boot/vbmeta sizes as expected,
max-download 128 MiB; device serial == `serial` in `env.orig.img`; userdata/cache/metadata all report ext4 and
`mke2fs` is next to `fastboot`, so `fastboot -w` has what it needs. Two fixes this needed:
- WSL udev rule `/etc/udev/rules.d/51-android.rules` (`idVendor 18d1 → MODE 0666`); without it fastboot says "no permissions".
- `05-flash.sh`: this bootloader reports partition sizes as bare hex (`000000007c400000`); the old decimal parse
  errored and the script carried on. Now parsed as hex, and preflight must finish explicitly or the script aborts.
**ROM flashed 2026-12-06** (`05-flash.sh install --authorized`, log `~/sabrina-images/install-20261206.log`):
`super` in 17 pieces (143 s), `boot`, `vbmeta` all OKAY; `fastboot -w` erased and re-made userdata/cache/metadata
(ext4) all OKAY; still `unlocked=yes` afterwards.

**First boot 2026-12-06: FAILED (boot loop), cause found.** Logo swirled for 15 min, watchdog returned the device
to the bootloader at 920 s. Kernel, init, vendor HALs, SurfaceFlinger and zygote all come up; `system_server`
dies ~8 s into every start (74 starts) with
`IllegalStateException: Signature|privileged permissions not in privileged permission allowlist:
{com.android.tv.settings (/system/system_ext/priv-app/TvSettingsTwoPanel): android.permission.HDMI_CEC}`.
The ROM's TvSettings patch adds that `uses-permission`; the published patches never allowlist it (the author's
unpublished image step `prepare_watchdog_images.py` injects an allowlist file after the build instead).
- Fix (local, uncommitted): one line `<permission name="android.permission.HDMI_CEC"/>` in
  `~/android16/packages/apps/TvSettings/Settings/com.android.tv.settings.xml`; then rebuild systemimage,
  re-run `04-assemble.sh`, reflash.
- Rebuilt + reassembled 2026-12-06 20:16 (1 min 39 s incremental): fix confirmed inside `rom/system.img`; new
  `super.sparse.img` SHA-256 `fc090f9a…b4694a`, `vbmeta.img` `ccbda4e5…495d66`, `boot.img` unchanged. Not flashed yet.
- **Second flash 2026-12-06 20:17, debug RAM boot: BOOT COMPLETED** (`sys.boot_completed=1`, system_server started
  once). Running: self-built kernel `5.15.170-android14-11-gf4a1f03072af`, Mali-G31 GLES 3.2, 1080p display,
  audio HAL, Wi-Fi on with 25 scan results, `/data` file-encrypted (so `dm-default-key` works).
- **Next failure: Google's setup wizard crash-loops** (`com.google.android.tungsten.setupwraith`,
  `SecurityException: WifiService: Permission denied`, every ~1.5 s). This is ROOT-CAUSES.md "Google sign-in
  returned to the home screen": `TvProvision` + `LineageSetupWizard` are installed next to SetupWraith, Android
  then recognises no setup wizard, and SetupWraith is not granted `NETWORK_SETUP_WIZARD`.
  Fix (local, uncommitted): both names added to the `overrides` list of `SabrinaGoogleTVLauncher` in
  `~/android16/device/google/sabrina16/Android.bp`.
  Rebuilt + reassembled 20:29 (3 min 41 s): both apps absent from `rom/system.img`, SetupWraith present; new
  `super.sparse.img` SHA-256 `343b939c…95f2e7`, `vbmeta.img` `52bb2506…77a8a3`. Not flashed yet.
- **Third flash 2026-12-06 20:30, debug RAM boot: boots to Google's setup wizard.** `boot_completed=1` at ~134 s,
  system_server started once, `NETWORK_SETUP_WIZARD: granted=true`, SetupWraith's `MainActivity` on screen and
  staying up. One SetupWraith crash on a Bluetooth bond event (`NoSuchMethodException:
  BluetoothHidHost.setPriority`) — the one-off KNOWN-ISSUES.md lists as "Bluetooth crash during setup"; it
  restarted by itself. Logs: `~/sabrina-images/logs/20261206-2034-rom-debugboot-setupfix/`.
  Normal reboot from the flashed `boot.img` at 20:37: reached the setup wizard with the remote connected
  (user's report; no adb on a normal boot).
- **Closed: remote's D-pad RIGHT did nothing — the button was physically sticky** (user, 2026-12-06); not the ROM.
  What was checked before that was known: Android loaded
  stock's `/odm/usr/keylayout/Vendor_18d1_Product_9450.kl`, which has `key 106 DPAD_RIGHT`. Next step: debug
  RAM boot + `getevent -lt` while pressing RIGHT, to see whether the remote sends scancode 106 at all.
- **Why these keep turning up:** the author's working image was the source build PLUS image edits made by
  `scripts/pipeline/prepare_watchdog_images.py` (BUILDING.md line 88 mentions it in passing). Edits in that script
  NOT yet reproduced here (none needed to boot): remove `LeanbackIME` + add stock Gboard; remove `Backdrop` + add
  `TVDreamXPrebuilt` with its allowlist; add `TVAxel` (IR remote setup) + its overlay, allowlist and default
  permissions; overlays `SabrinaWifiOverlay`, `SabrinaFrameworkOverlay`, `SabrinaTvSettingsOverlay`; product
  `build.prop` tweaks (`bluetooth.core.gap.le.privacy.enabled=false`, device/model `sabrina`/`Chromecast`,
  stock Bluetooth class and client id); baked-in Play Store app updates.
- SELinux really is permissive on the device (8386 denials in 14 min, all `permissive=1`) — a lot to clear
  before enforcing is possible.
- How the logs were read: `SRC=~/sabrina-images/rom/boot.img DST=~/sabrina-images/rom/boot-debug-RAMBOOT-ONLY.img
  bash images/06-debug-boot.sh`, then `fastboot boot` that image (writes nothing) → adb comes up unauthenticated
  as `shell`. `adb root` is refused (LineageOS wants it enabled in Developer options); `logcat -b all` and
  `dmesg` still work. Logs: `~/sabrina-images/logs/20261206-195746-rom-debugboot/`.
- usbipd gotchas: each USB identity (fastboot `4ee0`, MTP `4ee1`, adb `4ee7`) must be bound separately — an
  admin loop doing `bind` + `attach --wsl` on bus `2-1` every 2 s handles it. An elevated `adb.exe` server on
  Windows (127.0.0.1:5037) grabs the adb interface first and then WSL's attach fails with "Device busy".
Follow the repo's INSTALL.md for exact commands (walk it together when images are ready).
- Flash **only** `super`, `boot`, `vbmeta` (+ `recovery` if wanted). **NEVER** `bootloader` or `env`.
- Wipe with **`fastboot -w` only** (spares `env`).
- First boot: decline every update prompt, then:
  `adb shell settings put global ota_disable_automatic_update 1`

---

## Phase 9 — Toward SELinux enforcing (started 2026-12-06)
**Where the author left it:** never ran enforcing on a device (KNOWN-ISSUES.md, SELINUX-API-MIGRATION-REVIEW.md).
Their plan was a full port of the vendor policy to API 202504; its scripts and reports are not published.
**What the device says** (permissive denials from three boots, grouped by this project's `avc.py`; summary in
`~/sabrina-images/logs/avc-summary-20261206.txt`): 8,090 denial lines = **233 unique rules**, of which 178 are
one helper (`flags_health_check` opening every property file). The other ~55, by kind:
- **Property reads** — apps, `surfaceflinger`, `bootanim`, `audioserver`, `system_server` reading
  `vendor_default_prop`; HALs reading `system_prop`; `setupwraith_app` reading `vendor_oem_prop`;
  `system_server` reading `system_user_mode_emulation_prop`. Denied reads return defaults — may or may not matter.
- **Unlabeled services** (`default_android_service` find): `mapper/arm` (graphics mapper lookup, 18×) and three
  `vendor.lineage.*` HALs this device doesn't have.
- **`vendor_init` / `init` writing files that don't exist** in this kernel's sysfs/proc (zram `comp_algorithm`,
  `backing_dev`, `watermark_boost_factor`, codec tunables) — expected noise.
- **`vendor_init` property sets denied:** `ro.media.maxmem`, `config.disable_bluetooth`,
  `bluetooth.core.le.privacy.apply_identity_addr_after_paired.enabled` — these will NOT be set under enforcing.
- **Likely to break something real:** `system_server` reading the audio **extcon** state under
  `/sys/devices/platform/soc/ff660000.audiobus/...` (label `sysfs`) — ROOT-CAUSES says HDMI audio depends on it;
  `hal_usb_gadget_default`/`system_suspend` reading `sysfs_typec`; `netd` creating under `proc_net`;
  `vold` scanning `factory_file`; `system_app` (TV Settings) reading `/sys/fs/selinux/enforce`.
Caveat: permissive logs each denial once and lets code run on, so enforcing can differ. Early-boot denials
(before logd) were only partly captured.
**Trial image (built, not flashed):** `SELINUX=enforcing OUT=~/sabrina-images/rom-enforcing-trial bash
images/02-boot.sh` → `rom-enforcing-trial/boot.img` (no `sabrina.selinux` key, AVB-signed with our key).
Use with `fastboot boot` only: same flashed system, enforcing for that one boot; a plain reboot returns to the
flashed permissive boot. The watchdog still protects it (back to bootloader after 150 s / 900 s).
**ENFORCING TRIAL 2026-12-06 21:57: BOOTS.** `fastboot boot rom-enforcing-trial/boot.img` → `getenforce` =
`Enforcing`, `boot_completed=1` ~45 s after start, system_server started once, Google TV home screen on top,
Wi-Fi connected, 1080p display, Bluetooth on with the remote bonded, `HDMI Out` audio port present.
- Denials actually enforced in the first minute: 99 lines = **28 unique rules** (list:
  `~/sabrina-images/logs/20261206-enforcing-trial/avc-summary.txt`). Same families as above; nothing new.
  `vendor_init` could not set `ro.media.maxmem`, `config.disable_bluetooth`, `ro.sys.hdmiin.enable`,
  `libplayer.*`, and the Bluetooth identity-address switch.
- One native crash, once: `/apex/com.google.android.widevine/bin/hw/android.hardware.drm-service.widevine`
  aborted at start (`Scudo ERROR: corrupted chunk header`, in `CdmEngine::QueryStatus`). Not seen in the
  permissive boot logs. The vendor's own Widevine HAL is separate. DRM playback under enforcing is UNTESTED.
- Reading `getprop` as `shell` under enforcing hides `init.svc.vendor.*` (not readable), so service state can't
  be compared that way — judge by function instead.
- NOT tested under enforcing: remote keys, audio over HDMI (the Dell U2412M has no speakers), video/DRM
  playback, sleep/wake, the Updater's recovery switch (KNOWN-ISSUES says it relies on permissive).
**Enforcing set built 2026-12-06 22:25, NOT FLASHED** (user tried remote + video on the trial: "works"):
- `patches/diagnostic/system_core-init-watchdog.patch` reverse-applied in `~/android16/system/core` (tree clean
  there again); system rebuilt (1 min 51 s); `SELINUX=enforcing 02-boot.sh`; `04-assemble.sh`.
  New init has no watchdog and ignores `sabrina.selinux`; boot cmdline is stock's.
- `~/sabrina-images/rom/` now holds this NEW set (super `3a5ca502…`, boot `6a3f0edc…`, vbmeta `40b10f45…`) —
  it is **not** what is on the device.
- What is on the device (permissive + watchdog, known-good) is kept at
  `~/sabrina-images/rom-permissive-watchdog-20261206/` (checksums verified) for rollback.
- Without the watchdog a failed boot no longer returns to the bootloader by itself: get there with the button.
- **Remote "stops working after a while"** (user, 2026-12-06; they also suspect the remote itself — its RIGHT
  key was sticky). Not confirmed from logs: a log-spamming app (`TrustedTimeHelper`) had already rotated the
  Bluetooth lines out. What is known: the device had `bluetooth.core.gap.le.privacy.enabled=true` (from stock
  `vendor/build.prop`, next to `apply_identity_addr_after_paired`, which Android 16 doesn't implement). That is
  ROOT-CAUSES.md "Remote needed the two-button press": with a rotating private address the sleeping remote's
  reconnect goes unanswered. Author's fix, which their image had and this build lacked, now added to
  `device/google/sabrina16/lineage_gsi_sabrina16.mk`:
  `PRODUCT_PRODUCT_PROPERTIES += bluetooth.core.gap.le.privacy.enabled=false` (product loads after vendor, so
  it wins). Cost: the Chromecast's Bluetooth address no longer rotates.
  Rebuilt 22:31 and folded into the pending enforcing set: super `428bd5c3…`, boot `6a3f0edc…`, vbmeta `7be02d49…`.
  Until it's flashed, holding the remote's Back + Home (pairing) buttons should reconnect it.
**ENFORCING IS NOW THE FLASHED BUILD (2026-12-06 22:35).** `05-flash.sh update --authorized` (new step: same
three partitions, NO wipe; log `~/sabrina-images/update-enforcing-20261206.log`), then a normal reboot:
`getenforce` = `Enforcing`, no `sabrina.selinux` on the kernel cmdline, `boot_completed=1` in under a minute,
Google TV home screen, Wi-Fi reconnected by itself, setup kept (`user_setup_complete=1`, OTA switch still `1`),
`ro.boot.flash.locked=0`, `bluetooth.core.gap.le.privacy.enabled=false`, zero crashes in the first minute
(the Widevine apex crash from the trial did not recur). Diagnostic watchdog is gone.
Still open: audio/DRM/sleep untested (remote after a long idle: closed 2026-12-07, see below); apps still test-keys; author's extra apps/overlays not added.
**"Remote no longer wakes the Chromecast" (user, 23:00) — it is the remote not reconnecting, not sleep.**
Device was alive under enforcing, `mWakefulness=Dreaming` (screensaver after the 15 min timeout), display on;
the remote was bonded and in the Bluetooth accept list with HID waiting to reconnect, but not connected, so
its key presses never arrive. Same symptom as before the privacy change. Working theory (not proven): the
remote was paired while the Chromecast still used a rotating private address, so it keeps calling an address
the Chromecast no longer answers to; a fresh pairing with privacy off should store the fixed address.
Bluetooth log lines are gone again (log spam), so there is still no direct evidence.
The device can be driven without the remote: `input keyevent …` and `screencap -p` work over adb as `shell`
(woke it with `KEYCODE_WAKEUP`; Google TV basic-mode home screen, not signed in to Google).
**Remote re-paired 23:08 with privacy off** (Settings → Remotes & Accessories → Forget, then Pair accessory,
all driven over adb). The remote showed up in the scan before anyone touched it — so it was alive and
advertising, the Chromecast just wasn't reconnecting to it — and bonded within 10 s: LE link up, encrypted,
HOGP connected, listed in `dumpsys input`. NOT yet proven to fix the idle drop: test = leave the remote
untouched 20+ min (past the 15 min screensaver), then press a button. If it fails again, next step is a
live filtered Bluetooth logcat while pressing a button (the main log rotates out within minutes).
First idle test after the re-pair, 23:11–23:27 (16 min, screensaver from 23:25): the LE link never dropped
and the first key press arrived and woke the device (user: "still working"). Good sign, not proof — the
earlier failure may need a longer idle. Monitoring left running: on-device
`logcat --pid=<com.android.bluetooth> -f /data/local/tmp/btmon.log -r 8192 -n 4` with
`log.tag.bluetooth=VERBOSE` (both end at reboot), plus a PC-side poll of `dumpsys bluetooth_manager`.
**Overnight watch 23:30–07:00 (2026-12-07): the drop is the remote's own 30-minute idle timer, not a fault.**
Last key report 23:29:05, link closed 23:59:05 — exactly 30 min — with reason
`REMOTE_USER_TERMINATED_CONNECTION (0x13)`, i.e. the remote hung up to save battery. The Chromecast reacted
correctly: "Rearm HoGP reconnection", remote added to the filter accept list, LE connect state `ARMED`
(mode AGGRESSIVE), HID in `W4_CONN`; still armed at 07:00, no errors, device awake (Dreaming) all night.
Nobody pressed a button after the drop, so **the reconnect on a key press is still unobserved** — that is
the one remaining test. The capture is still running, so the first press of the morning will be on record
(look for `LE_CONNECTION_COMPLETE` / `OnLeConnectSuccess` vs nothing at all after the press).
**CLOSED 2026-12-07 07:12 — remote reconnects after a long idle** (user: "It worked"). After 7 h 13 min
disconnected, the first press gave `OnLeConnectSuccess … initiator:local` at 07:12:25.9, link encrypted and
HID connected 0.3 s later, first key report 0.8 s after the connect. So the fix was the pair of changes:
`bluetooth.core.gap.le.privacy.enabled=false` in the build AND a fresh pairing made with it off (the
property alone, with the old bond, did not help). After any future wipe or Bluetooth reset: re-pair once.
Monitoring removed (logcat stopped, `log.tag.bluetooth` cleared, device log file deleted).
Risk to respect: if `/data` fails to mount under enforcing, Android may reboot into STOCK recovery's
"Can't load Android system" screen — pick NOTHING there (brick rules).

---

## Phase 10 — Own home screen (started 2026-12-07)
Decided 2026-12-07: write our own launcher and have it **replace** Google TV home (TVLauncherX).
- Source: this project's `launcher/` — `HomeActivity.java` (one grid of every `LEANBACK_LAUNCHER` app, sorted by
  name, then TV Settings' `LEANBACK_SETTINGS` entries, because Settings has no launcher entry of its own),
  `AndroidManifest.xml` (package `org.sabrina.home`, HOME + DEFAULT), `Android.bp` (module `SabrinaHome`,
  plain product app, no privileged permissions; carries the override list the Google launcher module had).
- Edit → build: `bash launcher/sync.sh` (copies to `~/android16/device/google/sabrina16/SabrinaHome/`) →
  `~/sabrina-build.sh` → `bash images/04-assemble.sh`.
- Tree change (local): `lineage_gsi_sabrina16.mk` now has `PRODUCT_PACKAGES += SabrinaHome …` instead of
  `SabrinaGoogleTVLauncher`. Swap the name back to return to Google TV home. The Google module and its three
  permission XMLs are still in the tree, unused/harmless.
- **First flash 2026-12-07 19:53 (`update`, no wipe): black screen, home crash loop.** Android booted fine
  (enforcing, 54 s) but HOME resolved to `com.google.android.tungsten.setupwraith/.RecoveryActivity`, which died
  every ~0.4 s with `IllegalArgumentException: Unknown component …launcherx/…home.HomeActivity`.
  Cause: HOME filters are ranked by `android:priority` before anything else. SetupWraith has two — the setup
  wizard at 4 (disabled once setup is done) and a "recovery" one at 1 that tries to re-enable Google's launcher.
  TVLauncherX declared 2; ours declared nothing (0), so recovery won. `cmd package set-home-activity` does NOT
  help: the role only picks among equal-priority candidates.
  Fix: `android:priority="2"` on our HOME filter + `privileged: true` in `Android.bp` (PackageManager resets the
  priority of non-privileged apps to 0). The app now installs under `/system/product/priv-app/`.
- **Second flash 20:02: WORKS — `SabrinaHome` IS THE FLASHED HOME SCREEN.** `boot_completed` in 48 s, enforcing,
  `ro.boot.flash.locked=0`, HOME resolves to `org.sabrina.home/.HomeActivity` (priority 2 > 1 > −1000), zero
  crashes. Seen in a screenshot: grid with Play Store, Settings, Settings, Network. Over adb key events:
  D-pad moves the selection, OK opens Settings, Home returns. Not yet tried with the real remote.
  Flashed set = `rom/`: super `36017dbc…61fc2c7`, boot `6a3f0edc…` (unchanged), vbmeta `aa3b7328…38ce30`.
  Logs: `~/sabrina-images/update-sabrinahome-20261207{,-2}.log`.
- **Seventh flash 21:58** (superseded 2026-12-08 by the speed build, Phase 11; kept as its rollback set). On top of the sixth:
  - Clock moved to the top left and enlarged (40 sp); the gear is alone at the top right.
  - **Weather line under the clock** ("55°F · Clear · Pasadena"): one request to `https://wttr.in` (free, no
    account), which locates the device by its internet address and picks °F/°C by country. Fetched on the
    launcher's once-a-minute photo tick: kept 30 min after a good answer, retried a minute later after a
    failure. To pin a city, name it before the `?` in `WEATHER_URL`.
  Checked over adb: boots in 48 s, enforcing, zero crashes; clock, weather and gear as described (screenshot).
  The outline came up Green — set by the user with the remote, so the real remote works on the menu and the
  choice survived the flash.
  Flashed set = `rom/`: super `de596064…3bc43df`, boot `6a3f0edc…` (unchanged), vbmeta `aba0dbc0…1ed011e`.
  Log: `~/sabrina-images/update-sabrinahome-20261207-7.log`.
- Sixth flash 21:21 (superseded). On top of the fifth:
  - Card highlights: every card has a faint outline; the focused one has a ring plus a soft glow.
  - **Outline is configurable** from the gear menu's last two rows (each OK steps to the next choice, cards
    update at once, remembered in the `opened` preferences): colour White/Blue/Purple/Red/Green/Gold, width
    Thin/Medium/Thick/Off. Lists are the `COLORS`/`WIDTHS` constants in `HomeActivity.java`.
  - Gear menu is now a fixed list of direct shortcuts (the `MENU` constant): Network & Internet, Display &
    Sound, Apps, Pair remote or accessory, Screensaver, Date & Time, Accessibility, All settings. Each target was
    resolved on the device first. **No Storage shortcut on purpose — that page holds factory reset.**
  Checked over adb: boots in 42 s, enforcing, zero crashes; glow visible; Blue + Thick applied and then put
  back to White + Thin; "Display & Sound" opened from the menu. Screenshots: `launcher/screenshot-*.png`.
  Flashed set = `rom/`: super `4b7e5b98…5fc5df28`, boot `6a3f0edc…` (unchanged), vbmeta `c8e254bc…7923c20`.
  Log: `~/sabrina-images/update-sabrinahome-20261207-6.log`.
- Fifth flash 21:04 (superseded; redesign). Fourth (20:51) was the same thing halfway:
  centred row + recent-first order, Settings still shown as cards. Now, all in `HomeActivity.java`:
  - Middle of the screen: one horizontal row of rounded 16:9 app cards (scrolls sideways when it outgrows the
    screen); the focused card grows, brightens and gets a white ring, and its name shows large underneath.
  - **Most recently opened first**: each launch from home stores a running counter per app in the launcher's
    own preferences (`opened`); never-opened apps stay alphabetical. Only launches made from this screen count.
  - Top right: gear + clock. OK on the gear drops down a menu of the `LEANBACK_SETTINGS` entries (Settings,
    Network); Back or Home closes it. Settings entries are no longer cards. Gear icon: `res/drawable/ic_settings.xml`
    (first resource in the app — `sync.sh` now copies `res/` too).
  - Gradient over the photo (darker top and bottom) instead of the flat 50 % dim.
  Checked on the device over adb: boots in 42 s, enforcing, zero crashes; Up from a card reaches the gear, OK
  opens the menu, Down moves in it, Back closes it, OK on "Settings" opens Settings (4 of 5 tries; the one
  miss — menu reopened after Back, OK did nothing — was not reproduced and is unexplained); order changed to
  last-opened-first after opening an app (seen on the fourth flash). Screenshots: `launcher/screenshot-*.png`.
  Flashed set = `rom/`: super `aa7b9231…e1521701`, boot `6a3f0edc…` (unchanged), vbmeta `bcc11d30…74bc5c65`.
  Logs: `~/sabrina-images/update-sabrinahome-20261207-{4,5}.log`.
  The user has OK'd flashing launcher changes without asking each time **for the 2026-12-07 session only**.
- The clock shows GMT: the device's time zone was never set (`persist.sys.timezone=GMT`). Set it in
  Settings → System → Date & time.
- Third flash 20:34 (superseded) added: no duplicate "Settings" tile (settings entries
  already in the app list are skipped); Back on home does nothing (was: closed and recreated the screen);
  **rotating background photo** — a random 1920×1080 photo from `https://picsum.photos` (user's choice of
  source; free, no account) every 60 s with a 1.5 s cross-fade, dimmed 50 % behind the tiles, fetched only while
  home is showing; if a photo can't be loaded the background is pure black (user's request, for OLED).
  The app now holds `INTERNET`. URL and interval are the two constants at the top of `HomeActivity.java`.
  Checked on the device: boots in 48 s, enforcing, zero crashes; grid shows Play Store, Settings, Network;
  Back keeps the same activity; photo shown and a different one a minute later (screenshots). ~67 MB PSS.
  Flashed set = `rom/`: super `41029573…baaf63f`, boot `6a3f0edc…` (unchanged), vbmeta `10101e1e…4538b6`.
  Log: `~/sabrina-images/update-sabrinahome-20261207-3.log`.
- Known: for the first minute after a boot the background is black — the first photo request runs before
  Wi-Fi is up, and the next try is 60 s later. Photos are random, not curated like the screensaver's.
- Only Play Store has a TV launcher entry in this build — YouTube (Tubesky) etc. show up once they do.
- Previous build (enforcing, Google TV home) is kept at
  `~/sabrina-images/rom-enforcing-googletvhome-20261206/` (checksums verified). Roll back with
  `SET=~/sabrina-images/rom-enforcing-googletvhome-20261206 bash images/05-flash.sh update --authorized`.
- Lost with Google TV home: recommendation rows, its dashboard/notification panel, long-press-Home panel.
- NOT known: whether a fresh wipe's setup wizard (SetupWraith) hands off cleanly to this home screen.
- Flashing from this PC with the Windows adb server running (it holds the adb interface, so WSL can't attach
  while Android is up): send `reboot:bootloader` through that server, then
  `usbipd attach --wsl --auto-attach --busid 2-1` picks the device up in fastboot (no admin needed, it is
  already bound). After the reboot the device is back on the Windows adb server.
  2026-12-14: the bus is now `1-1` (check `usbipd list`); the attach fails with "no WSL 2 distribution running"
  unless a WSL command is already running, and the attach loop must be stopped after the flash.

---

## Phase 11 — Speed (2026-12-08)
**FLASHED BUILD (07:55, `update`, no wipe):** super `0a1ca7ab…cccc86ba`, boot `6a3f0edc…` (unchanged), vbmeta
`1eadc61a…635ce66a`. Log `~/sabrina-images/update-speed-20261208-2.log`. Boots in ~41 s, enforcing, unlocked, zero crashes.
Same as the 07:31 speed build except the CPU governor (user asked for less heat: ramp with load, but faster than stock).
Kept sets (checksums verified), flash with `SET=<dir> bash images/05-flash.sh update --authorized`:
- `~/sabrina-images/rom-speed-performance-20261208/` — the 07:31 speed build, governor `performance` (the "after" column below)
- `~/sabrina-images/rom-sabrinahome-20261207-7/` — before the speed work

Measured on the device with `bench/bench.ps1 -Label <name>` (median of 3; talks to the Windows adb server through
`bench/adbtcp.ps1`; results in `bench/bench-*.txt`):

| | before | after |
|---|---|---|
| Cold start to first frame: Settings / YouTube / Play Store / Netflix | 767 / 869 / 816 / 1105 ms | 690 / 777 / 667 / 995 ms |
| Return to home | ~135 ms | ~70 ms |
| Reopen YouTube from the background | 186 ms | 119 ms |
| Home screen frame time while moving, 50th / 90th / 99th percentile | 26 / 36 / 57 ms | 22 / 25 / 28 ms |
| Launcher memory, home visible | 115 MB | 30 MB |
| Boot: system_server start → ready | 8.9 s | 8.0 s |

"First frame" is what `am start -W` reports; how long each app then takes to load its own content was not measured.

What changed:
- **`images/sabrina-perf.rc`** → `/vendor/etc/init/sabrina-perf.rc`, added by `03-vendor.sh` (first vendor change since
  the first flash; purely additive, stock files still bit-identical). At boot-completed: cpusets `foreground` +
  `system-background` 0-3 (stock: 0-1, which confined system_server and SurfaceFlinger to two cores), and the governor:
  - 07:31 build: `performance` (always 1.9 GHz at 1.0 V). SoC 40.8–40.9 °C after the benchmark, 36.6 °C idle.
  - **07:55 build (flashed): stock's `schedutil` kept, with `scaling_min_freq 1500000` and `schedutil/rate_limit_us 2000`**
    (stock: 100 MHz floor, 10 ms). Why 1.5 GHz: the device tree's voltage table is 0.76 V up to 500 MHz, 0.80 V at
    1.0 GHz, 0.83 V at 1.5 GHz, then steeply up to 1.0 V at 1.9 GHz — so 79 % of top speed costs almost no extra voltage.
    Measured (`bench/bench-schedutil-floor.txt`): cold starts 697 / 805 / 720 / 1029 ms, return home ~80 ms, home frame
    times 22 / 26 / 30 ms — within 2–8 % of `performance`. SoC 39.5 °C after the benchmark.
  NOT tested: temperature during long 4K/HDR playback. Stock's sensors before any of this read 33–38 °C.
- **`lineage_gsi_sabrina16.mk`** (tree, local; copy of the old file at `~/lineage_gsi_sabrina16.mk.before-speed`):
  `dalvik.vm.isa.arm.variant` and `ro.bionic.cpu_variant` = `cortex-a55` (stock vendor says cortex-a9);
  `pm.dexopt.shared=speed` (stock vendor says quicken, so GMS shared modules and WebView were never compiled);
  `debug.sf.enable_gl_backpressure=0` and `ro.lmk.thrashing_limit=30` (stock product values, lost with the stock
  product partition); `PRODUCT_SYSTEM_SERVER_COMPILER_FILTER := speed` (+49 MB of system image; 403 MB still free
  in super); `TvLowRamOverlay` (keyboard process starts only for a text field — checked: it does);
  `PRODUCT_PACKAGE_OVERLAYS` → `device/google/sabrina16/overlay/` with `config_customizedMaxCachedProcesses=32`
  (stock's value; AOSP 16 default is 1024).
- **Launcher** (`HomeActivity.java`): one photo held instead of two, gradient drawn into the photo once, photo kept
  in GPU memory, no offscreen buffer per dimmed card, cards reused on return home, first photo 3 s after showing.
- **Power mode in the gear menu (2026-12-15):** row "Power mode · Balanced / High / Low", kept in the launcher's
  prefs and re-sent every time the home screen starts. Path: launcher → broadcast → `SabrinaPower`
  (`launcher/power/`, runs as system, platform-signed, in `system_ext` because product apps may not use platform
  APIs) → `debug.sabrina.power` → the `on property:` actions at the end of `images/sabrina-perf.rc`.
  Why the detour: SELinux forbids `priv_app` to set any property and only init may write the cpufreq files;
  `debug.*` because vendor_init can read it (it does not survive a reboot, hence the re-send).
  High = `performance` governor; Balanced = the 07:55 settings; Low = stock's schedutil (100 MHz floor, 10 ms).
  By hand: `adb shell setprop debug.sabrina.power high`. The "sleep" setting is on the Screensaver page, so that
  menu entry is now "Screensaver & sleep"; `EnergyModesActivity` exists but closes at once on this build.
  Built 18:51, checks as for any key change (six signers, SabrinaPower = platform cert, rc in `vendor.img`),
  **flashed with `update` (no wipe) 19:00**, log `~/sabrina-images/update-power-20261215.log`, 0 FAILED, still
  unlocked. Set: super `b79c3a69…8ac5050`, boot unchanged, vbmeta `00b65de4…c89c8d`.
  **Tested on the device 2026-12-15 19:10, normal boot, SELinux enforcing:** `setprop` by hand and the menu row
  (simulated remote keys) both give High → `performance`; Low → `schedutil`, min 100000, rate 10000; Balanced →
  `schedutil`, min 1500000, rate 2000. Low chosen, rebooted: Low again after boot. Left on Balanced.
  Not measured: temperature or speed per mode. After the flash Windows showed the Chromecast as "Unknown USB
  Device" until the cable was replugged.
- **Battery levels beside the gear (2026-12-15):** text left of the gear, one entry per paired Bluetooth device
  that is connected and reports a level, e.g. "Chromecast Remote 100%". Read with
  `BluetoothDevice.getBatteryLevel()` (a system API, so `sdk_version: "system_current"`) on return home and on
  the once-a-minute tick. Needs `BLUETOOTH_CONNECT` ("Nearby devices"); the launcher asks once on first start.
  **Flashed with `update` (no wipe) ~21:35**, log `~/sabrina-images/update-battery-20261215.log`, 0 FAILED, still
  unlocked. Set: super `3e6c0194…a24f2041`, boot unchanged, vbmeta `6044cf26…02a4d12e`.
  Seen on the device after a normal boot: `boot_completed=1`, `flash.locked=0`, `release-keys`, Enforcing, crash
  log empty, permission `granted=true` (`USER_SET`), screenshot shows "Chromecast Remote 100%". Only the remote
  was paired; a second device and a level other than 100 % were not seen.
  The power-mode set it replaced is kept at `~/sabrina-images/rom-power-20261215/` (checksums verified; same
  keys, so `SET=~/sabrina-images/rom-power-20261215 bash images/05-flash.sh update --authorized`, no wipe).
  **Changed to an icon the same evening (user's request):** a battery outline per device, filled to the level,
  red at 15 % and under; the name and percentage follow it only with the new gear-menu row "Battery text · On"
  (default Off). **Flashed with `update` ~21:45**, log `~/sabrina-images/update-battery-icon-20261215.log`,
  0 FAILED, still unlocked; super `457f126c…01ab5e28`, vbmeta `d390aa22…c972c0b0`. After the boot:
  `boot_completed=1`, `flash.locked=0`, Enforcing, crash log empty. **The icon has NOT been seen**: the remote
  was asleep (`LE:N`) after the reboot, so nothing is drawn, as intended. **Defect in that build:** the 12th menu
  row ("Battery text") is cut off at the bottom of the screen (menu 30 px too tall).
  **Fix built 21:53, flashed with `update` ~22:00** (log `~/sabrina-images/update-battery-icon-fix-20261215.log`,
  0 FAILED, still unlocked; super `85b5ac84…f6c34cbd`, vbmeta `2183964c…6552a44a`; this is `rom/` and what is on
  the device): menu row padding 8 → 6 dp (all rows fit, 33 dp to spare), and the icons redraw on
  `ACTION_BATTERY_LEVEL_CHANGED` / `ACTION_ACL_DISCONNECTED` while home is showing, so the icon appears when the
  remote reconnects instead of up to a minute later.
  **Seen on the device after a normal boot:** `boot_completed=1`, `flash.locked=0`, `release-keys`, Enforcing,
  crash log empty; screenshots show the battery icon (full, remote at 100 %) left of the gear and all 12 menu
  rows on screen, the last one "Battery text · Off". NOT seen: "Battery text · On" with the icon, a partly
  filled or red icon, a second device, and whether the icon came from the broadcast or the ordinary refresh.
  The remote was in use at the TV during this check, so no more simulated keys were sent.
- **Runtime settings (lost on a wipe — re-apply after any `fastboot -w`):**
  `adb shell settings put global window_animation_scale 0.5` and `... transition_animation_scale 0.5`
  (app open/close fades 400 ms → 200 ms; undo with 1.0).
- After flashing a build with new dexopt settings: `adb shell cmd package bg-dexopt-job` (under a minute).

Tried and dropped: `device_config put activity_manager use_compaction false` — no measurable speed change, and
shell-set device_config values were gone after the next reboot (Google's flag sync). Don't rely on device_config.
Looked at and rejected (audit, 2026-12-08): raising zram to 50 % (only if swap runs out again), `sys.use_fifo_ui`
(starvation risk, unverified), rebuilding the system for armv8-a, compiling the launcher `speed` (23 KB of code),
removing SecureElement/DSU, silencing Cast's log spam (not a speed change).
Seen while testing, not changed: with the row scrolled, the first card sits against the left screen edge after
moving back to it; system dialogs blur what is behind them (GPU cost only while a dialog is up).

---

## Phase 13 — Home screen round two, remote buttons, screensaver, Gboard (2026-12-15)
Started from a survey of other devices and launchers: `reports/Android TV feature gap analysis.md`.
- **Launcher (`launcher/src/.../HomeActivity.java`):**
  - Apps the user installed that have only a `LAUNCHER` entry get a card. System apps without a TV entry do not.
  - Hold OK on a card: Add to/Remove from favourites, Move left/right (favourites only), Hide/Unhide, "Open with
    the YouTube/Netflix button", App info, Force stop, Uninstall (not for system apps).
  - Order: favourites as arranged, then `UsageStatsManager` last-used time, then by name. The launcher's own
    launch counter is gone (its old entries stay in prefs, unused).
  - Gear menu, now in a `ScrollView` (17 rows): Sleep timer (Off/30/60/90/120 min), Restart (two presses),
    "Hidden apps · Hidden/Shown", Back up settings, Restore settings. Backup file:
    `/sdcard/Android/data/org.sabrina.home/files/sabrina-home.json` (pull it with adb before a wipe, push it back
    after, then "Restore settings").
  - New privileged permissions, allowlisted in `launcher/privapp-permissions-sabrinahome.xml`
    (→ `/product/etc/permissions/`): `PACKAGE_USAGE_STATS`, `FORCE_STOP_PACKAGES`, `REBOOT`,
    `START_ACTIVITIES_FROM_BACKGROUND`. This ROM has `ro.control_privapp_permissions=enforce`: a privileged
    permission in the manifest that is missing from that file stops the boot. Compare the two before every flash.
- **Remote buttons (`KeyReceiver.java`, `launcher/overlay/res/xml/global_keys.xml`):** the stock key layout
  (`/odm/usr/keylayout/Vendor_18d1_Product_9450.kl`, read from `~/sabrina-stock/partitions/odm.img`) sends
  YouTube as `BUTTON_3` and Netflix as `BUTTON_4`, both wake keys. `SabrinaHomeOverlay` (a static overlay of
  `android`) routes both to `org.sabrina.home/.KeyReceiver`, which opens the app chosen in the card menu, or
  `com.google.android.youtube.tv` / `com.netflix.ninja` when none is chosen.
- **Screensaver (`Screensaver.java`, `Backdrop.java`):** a `DreamService` with the home screen's photos, clock and
  weather; the clock changes corner with each photo. The button beside the gear asks `SabrinaPower` to call
  `DreamManager.startDream()` (SystemUI's `Somnambulator` activity does not exist on this build). Selected on the
  device with `settings put secure screensaver_components org.sabrina.home/org.sabrina.home.Screensaver`; a wipe
  clears that.
- **`SabrinaPower`:** besides the power mode it now starts the screensaver and runs the sleep timer (an exact
  wake-up alarm, then `goToSleep`). Its receiver now requires the sender to hold `REBOOT`.
- **Gboard:** `SabrinaGboard` = `proprietary/LatinIMEGoogleTvPrebuilt.apk` (stock, already in the tree) with
  `overrides: ["LeanbackIME"]`; in `tree-patches/device_google_sabrina16.patch`.
- Built 22:31 (3 min 45 s), assembled, **flashed with `update` (no wipe) ~22:40**, log
  `~/sabrina-images/update-launcher2-20261215.log`, 0 FAILED, still unlocked. Set: super `a223bae3…ecb74714`,
  boot unchanged, vbmeta `0fd747be…103b10df`. The set it replaced is kept at
  `~/sabrina-images/rom-battery-icon-20261215/` (checksums verified).
- **Seen on the device after a normal boot (simulated remote keys over adb, screenshots):** `boot_completed=1`,
  `flash.locked=0`, Enforcing, `release-keys`, crash log empty, all four permissions `granted=true`,
  `xml/global_keys` resolved from `SabrinaHomeOverlay`. Card menu opens. Play Store assigned to the YouTube
  button: the button opened it from inside Settings and again when the press woke the device from sleep.
  Screensaver button starts `org.sabrina.home/.Screensaver`; photo, clock and weather show; a key ends it.
  Sleep timer: 30 min sets `ELAPSED_WAKEUP … tag=*walarm*:sleep` for `org.sabrina.power`, cycling to Off removes
  it; the `sleep` action sent by hand puts the device to sleep. Force stop killed the Play Store process.
  Back up wrote the file; Restore read back an edited copy. Gboard is the default keyboard and typed "qw" with
  suggestions in TV Settings' add-network screen. Power mode still applied at boot (`balanced`). Return to the
  home screen from Settings (`am start -W`, hot): 76, 88, 82 ms, so the usage-stats query costs nothing visible.
  158 denial lines in the first 6 minutes, none naming the keyboard, the launcher or `SabrinaPower` (45 are the
  adb shell's own screenshots); not compared rule by rule with the earlier enforcing list.
- **Not seen:** any of it with the real remote; a sideloaded app (none installed); Move left/right and Hide;
  Uninstall; the sleep timer running its full 30 minutes; the screensaver starting by itself after the idle
  time; the buttons' defaults (neither YouTube nor Netflix is installed since the 2026-12-14 wipe).
- **Open:** `config_dreamsDefaultComponent` in `SabrinaHomeOverlay` did not win in the flashed build: priority
  999 sorted below MindTheGapps' `ATVOverlay` (1337). Source now says 2000, **not built or flashed**; it only
  matters after a wipe. Voice: a simulated Assistant press opens Katniss's voice plate and opens the audio
  input, but there is no Google account on the device and the remote's microphone needs a real press to test.
  The Input button could be routed the same way as YouTube and Netflix; not done.

## Phase 14 — Quick settings panel (2026-12-16)
- The gear's drop-down (cut off at the bottom of the screen) is now a full-height panel on the right, after Google
  TV's dashboard: date and an All-settings gear on top; round icon tiles four to a row, the focused one growing into a labelled pill (Screensaver, Wi-Fi, Accessibility,
  Bluetooth, Display & Sound, Apps, Sleep timer, Restart); then the plain rows. "Outline colour" is gone (the ring
  is white). New normal permission `ACCESS_NETWORK_STATE` (Wi-Fi tile says Connected / Ethernet / Not connected;
  the network's name needs location, not asked for).
- **NOT FLASHED. On the device as an update in `/data`**, over the flashed launcher: built alone with
  `TARGETS=SabrinaHome ~/sabrina-build.sh` (signed with the release key, so it installs over the system copy), sent
  with `bench/adbtcp.ps1 -Service 'exec:cmd package install -r -S <bytes>' -InFile SabrinaHome.apk`.
  Both copies are versionCode 36, and Android keeps a `/data` update unless the system copy is newer: **after the
  next flash run `pm uninstall-system-updates org.sabrina.home`**, or the flashed launcher is not the one that
  runs. The same command now returns to the flashed (old) launcher.
- Seen over adb (simulated keys, screenshots): panel opens on the first tile, Up reaches its gear, Back closes;
  Wi-Fi tile opened `NetworkActivity`; sleep timer set and cancelled its alarm; Restart's first press says
  "Press again" (second not given); moving focus across the tiles: 150 frames, 7 late, 99th percentile 23 ms; all five privileged permissions still `granted=true`; crash log empty.
  Not seen: the real remote; Ethernet; nothing paired.

## Phase 12 — Lineage recovery (2026-12-15)
**Why:** stock recovery is still on the device and its Factory data reset erases `env` (the unlock). Recipe is
upstream's `scripts/pipeline/prepare_recovery_menu.py`, redone as `images/07-recovery.sh`.
**BUILT 20:49, FLASHED 21:07** (`05-flash.sh recovery --authorized`, log `~/sabrina-images/recovery-flash-20261215.log`:
preflight OK, checksum OK, `Writing 'recovery' OKAY`, still unlocked). Android afterwards: `boot_completed=1`,
`flash.locked=0`, `release-keys`, Enforcing, SabrinaHome on top.
**Flashed copy booted 21:12** (`bench/adbtcp.ps1 -Service 'reboot:recovery'`): back on USB as `18d1:d001` with adbd
`unauthorized`, as in the RAM boot; left from its menu at the TV; Android up at 21:13 with
`sys.boot.reason=reboot,userrequested,recovery` (what recovery's "Reboot system now" sets), `flash.locked=0`,
Enforcing, SabrinaHome on top. From the PC this cannot tell Lineage's menu from stock's; the write log and the
running adbd (stock's user recovery is not known to start one) say it is ours.
`~/sabrina-images/recovery/recovery.img`, SHA-256
`8fea7caf…616baa`, payload 23,492,608 of 25,165,824 bytes.
**RAM boot 20:52 (`fastboot boot`, nothing written): it starts.** Route: `adb reboot bootloader` through the
Windows adb server (`bench/adbtcp.ps1 -Service 'reboot:bootloader'`) → fastboot `18d1:4ee0` on bus `1-1`, already
bound → `usbipd attach --wsl --busid 1-1` (no admin needed) → `05-flash.sh preflight` OK, `recovery` partition
`0x1800000` → `fastboot boot` OKAY in 1 s. 25 s later the device was back on USB as `18d1:d001` (recovery's adb
id; not bound in usbipd, so Windows has it) and the Windows adb server listed it as `unauthorized` — so the
kernel, the stock USB modules, init and the new adbd all run. **User, at the TV: the menu shows and the device
button moves through it.** The PC cannot drive it (adb stays `unauthorized` until enabled from the menu). Leave
with "Reboot system now" or by pulling power (a RAM boot leaves nothing behind).
- Programs: `TARGETS='recovery fastbootd adbd.recovery minadbd librecovery_ui_default init_second_stage.recovery
  linker.recovery shell_and_utilities_recovery reboot.recovery ueventd.rc.recovery' bash tree-patches/sabrina-build.sh`
  (5 min; output `out/target/product/generic/recovery/root`). The product makefile keeps
  `PRODUCT_BUILD_RECOVERY_IMAGE := false`, so the image is assembled by hand.
- Image = stock `recovery.img` (repacks byte-identical first) + those files laid over its ramdisk + the kernel taken
  out of `rom/boot.img` + our AVB key. `recovery` is **not** one of the 8 images in `vbmeta`, so `super`, `boot`
  and `vbmeta` are untouched. The 17 kernel modules in the recovery ramdisk are the same files as in the boot
  ramdisk, so the kernel ABI check already covers them.
- Checks the script makes on the finished image: stock plugin gone (`librecovery_ui_ext.so` 81 KB → 2.9 KB, no
  `ChromecastDevice`); `ro.odm.fdr.extra_wipe_partitions=cri_data,env,param,tee` removed from `prop.default`; only
  `systemcontrol_static` and `vendor_file_contexts` still name `by-name/env` (upstream's allowance);
  `recovery.fstab` has no `env` line; dtb, `second`, `recovery_dtbo` and header values equal stock's.
- **OTA key list: ours only.** The tree's own recovery list (`otacerts.recovery`) holds our release cert AND
  LineageOS's official one (`lineage.x509.pem`). An official LineageOS sabrina zip would then install without a
  prompt — exactly the "old bootloader = brick" case. The script puts the system image's `otacerts.zip` in instead
  and stops if the result is not exactly our cert.
- "Install anyway?" for unverified zips is on (upstream's `bootable_recovery` patch, already in the tree). It only
  shows while the menu is visible and needs a Yes with the button. Never say Yes to a zip you did not make.
- Kept from stock, never rebuilt: `charger`, `led_control_service`, `servicemanager`, `systemcontrol_static`,
  `watchdogd`, the fastboot HAL, `sepolicy` and `recovery.fstab` (Android 14 files running beside Android 16 ones).
- To try (writes nothing): `fastboot boot ~/sabrina-images/recovery/recovery.img`. The remote does not work in
  recovery; move with the device button. Upstream saw one such RAM boot end in the bootloader; a retry worked.
- To flash: `bash images/05-flash.sh recovery --authorized` — checks the partition is 25,165,824 bytes and the
  image matches `SHA256SUMS`, writes `recovery` only, no wipe. Stock's is kept at `~/sabrina-kernel/stock/recovery.img`.
- Button, as the user found it: it moves through the menu. Expected from AOSP's one-button rule (short press =
  down, long press = select); which press selected was not reported.
- Still true after flashing: **never choose Factory data reset**, here or in Settings. That `env` survives it is
  read from code, by upstream and by the checks above; no real reset has been run.

---

## BRICK-AVOIDANCE RULES (non-negotiable)
- ❌ NEVER Factory Data Reset — Settings or recovery. Wipes `env`, relocks bootloader.
- ❌ NEVER take/sideload an OTA. Relocks; a newer one adds a burn-mode password that kills the exploit permanently.
- ❌ NEVER flash LineageOS 22.2 or older sabrina builds. Old bootloader + anti-rollback = brick.
- ❌ NEVER `fastboot flashing lock` while modified.
- ❌ NEVER flash/touch `bootloader` or `env`. ROM only writes `super`/`boot`/`vbmeta` (+`recovery`).
- ✅ BLOCK Google's OTA servers at your router DNS — the only safeguard independent of device software.
- ✅ If "Can't load Android system" recovery appears, pick NOTHING. Exit: `adb reboot fastboot` → `fastboot reboot bootloader`.
- ✅ Check `ro.boot.flash.locked` = `0` before any wipe.
- ✅ Always wipe when switching between stock and this ROM.
- ✅ In Lineage recovery, only say "Install anyway?" → Yes for a zip you KNOW doesn't touch the bootloader.

## Reality check
The maintainer notes this exact source tree hasn't been through a full clean build-and-boot test — their images were built then hand-patched with scripts. Expect to debug. Kernel (Phase 6) is where most people stall. Don't count on a first-try boot.

## Status / next
- [x] Live USB made (2026-12-05) — Kingston 28.8 GB, Ubuntu 24.04.5.1, written + read-back verified by
      `make-live-usb.py`. **Persistent**: `persistent` is patched into the boot entries; Ubuntu creates the
      `writable` partition (~23 GB) itself on first boot. NOT boot-tested yet — on first boot `touch ~/persist-test`,
      reboot, confirm it's still there before trusting it with the backups. Boot-time file check will flag
      1 changed file (grub.cfg) — expected. If Windows offers to format the stick: Cancel.
- [x] OTA hosts blocked in Pi-hole (2026-12-05), **Chromecast only**: group `chromecast` holds client
      `90:CA:FA:AA:DB:60` (192.168.50.220) with denies `android.googleapis.com` (exact) and
      `(\.|^)googlezip\.net$` (regex). Both hosts serve the sabrina OTA zip. Never assign these to Default —
      phones need `android.googleapis.com`. If Google sign-in/Play breaks on the Chromecast, disable the
      `android.googleapis.com` rule temporarily (Group Management → Domains), then re-enable.
      **Seen 2026-12-08:** signing in to Google from basic mode shows "RX2.4 cannot reach internet" — that is this
      rule, not Wi-Fi (password accepted, internet validated; `https://android.googleapis.com/checkin` → 0.0.0.0,
      SetupWraith `CheckinConnectionErrorState`). Rule turned off by the user 22:14 PST (2026-12-07 local):
      check-in succeeded, `GotaUpdateGoal` skipped ("Update not required"), wizard reached the Google sign-in page.
      **At that moment `ota.googlezip.net` also resolved to a real address from the Chromecast** — check the
      `googlezip.net` regex rule is still enabled, and decide whether `android.googleapis.com` goes back on.
      **Verified from the device 2026-12-07 (running LineageOS):** on the Chromecast `android.googleapis.com`,
      `ota.googlezip.net` and `redirector.googlezip.net` resolve to the null address (blocked), `google.com` and
      `play.googleapis.com` resolve normally; its DNS server is 192.168.50.65, IP still .220, and Wi-Fi uses the
      factory MAC (= the Pi-hole client entry), not a randomized one. Same names asked from the PC resolve
      normally, so the block is Chromecast-only as intended.
      **Re-confirmed 2026-12-14:** both rules are enabled and in group `chromecast` (read from `gravity.db` over
      `ssh pihole`, which can read but not change it — no passwordless sudo); from the Chromecast all three names
      are blocked, `play.googleapis.com` and `google.com` resolve. The Google account is signed in and eleven Play apps
      are installed; whether Play keeps installing with the `android.googleapis.com` rule on was not tested.
      **OPEN GAP, proven 2026-12-14:** the Chromecast can bypass the Pi-hole. Raw DNS queries sent from it to
      8.8.8.8 and 1.1.1.1 both returned the real address of `ota.googlezip.net`, and TCP 853 (DNS-over-TLS) to
      8.8.8.8 connects. Android itself only asks the Pi-hole; the risk is an app with a hard-coded resolver, and
      stock firmware after a restore. Fix is on the ASUS router (web login only, SSH is off; menu
      place varies by firmware, not checked on this router): DNS Director → on, client `90:CA:FA:AA:DB:60` → Custom → 192.168.50.65, and exempt the Pi-hole itself
      ("No Redirection") or it loops. That covers port 53 only: also add a firewall rule dropping TCP/UDP 853 from
      192.168.50.220. DNS-over-HTTPS cannot be blocked by port. Re-test with the `nc -u … 8.8.8.8 53` query.
- [x] Device unlocked + env/bootloader backed up (OFF the live session) — 2026-12-06, as reported by the user;
      not yet re-checked from WSL (`05-flash.sh preflight` reads `unlocked`).
      Backup folder `Projects\chromecast_backup\unlock-20261206-185859` checked 2026-12-06: `env.orig.img` is a
      full 8 MiB env dump, both env copies (0x0, 0x10000) CRC-valid, `lock=10001110` (locked); `env.patched.img`
      differs only in `lock=10100010`, `bootdelay` 0→3 and `upgrade_key` (button → fastboot).
      **No `bootloader` dump in that folder** (the stock OTA zip has `bootloader.img`, not device-unique).
      Stand-in copied 2026-12-06: `Projects\chromecast_backup\bootloader-from-stock-OTA-UTTC.250917.004.img`
      (1,500,672 bytes, SHA-256 `ce8104f0…778dba`) — from the OTA, NOT a dump of this device; version match with
      the device's `01.01.250121.051205` unconfirmed. Insurance only: never flash `bootloader` (brick rules).
- [x] WSL configured (.wslconfig memory=20GB swap=32GB; build deps + `repo` installed; Ubuntu 26.04).
      24GB starved Windows during the sync — don't raise it back.
- [x] repo sync complete (2026-12-05) — 185 GB in `~/android16`
- [x] Phase 4 done (2026-12-05) — device tree copied, all 13 patches applied cleanly, 3 APKs in `proprietary/`
- [x] system image built (2026-12-05) — `~/android16/out/target/product/generic/system.img`, 1,533,591,552 bytes
      (under the 1,939,406,848 budget from the author's `build_android16.py`), API 36, `user`, **test-keys** (unsigned
      until Phase 7). `lpmake`/`lpdump`/`checkvintf` built too. Rebuild with `~/sabrina-build.sh`. `out/` is 60 GB.
      Gap: the tree only installs the launcher APK. The stock screensaver (TVDreamX) and Gboard APKs sit unused in
      `proprietary/` — the author added those by editing the image; this build has Backdrop + LeanbackIME instead.
- [x] kernel built (2026-12-05) — `~/sabrina-kernel/out/dmkey/arch/arm64/boot/Image`, DM_DEFAULT_KEY on,
      ABI check passes against all 143 stock modules. Built and checked offline only — never booted.
- [x] images assembled + AVB-signed (2026-12-05) — `~/sabrina-images/rom/{super.sparse.img,boot.img,vbmeta.img}`,
      rollback set in `~/sabrina-images/stock/`. Offline-verified only. APKs still test-keys (see Phase 7 note).
- [ ] AVB key `~/.android-certs/avb.pem` backed up offline — copy in `Projects\chromecast_backup\` is identical
      to the WSL key (2026-12-06) but sits on the same PC; still needs a copy on separate media.
      2026-12-14: that folder is now the whole backup bundle — `avb.pem`, `release-keys\` (Phase 7), the stock OTA
      zip, the env backup, and `SHA256SUMS` (check with `sha256sum -c SHA256SUMS`). Mirrored and verified to
      `E:\chromecast_backup\` (a different disk, same PC). **Still to do by hand: copy that one folder to a USB
      stick or other media that leaves the PC.** The plugged-in Kingston is the live USB (not readable in Windows).
- [x] flashed + booted (2026-12-06) — third build boots normally to Google's setup wizard, remote connected.
      Since 22:35 the flashed build is SELinux ENFORCING with no watchdog (see Phase 9); apps are still test-keys.
      First three flashes were a TEST BUILD: SELinux permissive, diagnostic watchdog in init, test-key apps. Local source fixes beyond the
      13 patches: HDMI_CEC allowlist line (TvSettings), `TvProvision`/`LineageSetupWizard` overrides (device bp).
- [x] own home screen (`SabrinaHome`) flashed and seen working over adb (2026-12-07 20:05) — see Phase 10
- [x] speed pass flashed and measured (2026-12-08) — see Phase 11
- [ ] own release keys flashed with a wipe (fixed set, 2026-12-15) — see Phase 7. Verified over adb 2026-12-15
      18:15 in a debug RAM boot: `release-keys`, `flash.locked=0`, remote bonded, setup complete (basic mode),
      `ota_disable_automatic_update 1` and both animation scales 0.5 set, OTA hosts resolve to 127.0.0.1.
      Still open: Google sign-in (Pi-hole `android.googleapis.com` rule off for it, then back on), reinstall the
      apps, USB debugging on for normal boots.
- [x] setup completed; USB debugging on; `ota_disable_automatic_update 1`; `ro.boot.flash.locked` = `0` re-checked
      (2026-12-06, over adb after 1 h 8 min uptime): `ota_disable_automatic_update` null → `1`;
      `ro.boot.flash.locked=0`, `vbmeta.device_state=unlocked`, verified boot `orange`;
      `ro.build.firmware_ota_blocked=true`; Wi-Fi connected; `user_setup_complete=1`.
      LineageOS `23.2-20261207-UNOFFICIAL-gsi_sabrina16`, Android 16, patch 2026-10-01, `user/test-keys`, Permissive.
      Only crashes: SetupWraith ×10 during setup, all the known Bluetooth `BluetoothHidHost.setPriority`
      one (KNOWN-ISSUES says "once"; here ten times, setup still finished).
      adb note: the device lands on the elevated Windows adb server, not WSL; `bench\adbtcp.ps1` (a tiny
      adb-protocol client) talks to it.
