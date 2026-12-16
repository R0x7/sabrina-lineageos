#!/bin/bash
# Recovery image: stock recovery.img with (a) Lineage's recovery built from the tree, (b) the kernel of our
# boot.img, (c) the "also wipe env" list removed, (d) our release cert as the only OTA key.
# Recipe: upstream's scripts/pipeline/prepare_recovery_menu.py. recovery is not described in vbmeta, so the
# flashed ROM set does not change. Build the programs first:
#   TARGETS='recovery fastbootd adbd.recovery minadbd librecovery_ui_default init_second_stage.recovery linker.recovery shell_and_utilities_recovery reboot.recovery ueventd.rc.recovery' bash tree-patches/sabrina-build.sh
# Output: ~/sabrina-images/recovery/{recovery.img,SHA256SUMS}
# Try it from RAM first (writes nothing): fastboot boot ~/sabrina-images/recovery/recovery.img
set -euo pipefail
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
tree=$HOME/android16
host=$tree/out/host/linux-x86/bin
mkbootimg=$tree/system/tools/mkbootimg
built=$tree/out/target/product/generic/recovery/root
kstock=$HOME/sabrina-kernel/stock
certs=$HOME/.android-certs
out=$HOME/sabrina-images/recovery
work=$out/work
size=25165824
die() { echo "STOP: $*" >&2; exit 1; }
unroot() { mkdir "$2" && gzip -dc "$1" | (cd "$2" && cpio -id --quiet); }   # for reading only; owners are lost
[ -f "$built/system/bin/recovery" ] && [ -f "$built/system/bin/init" ] || die "recovery is not built (see the header)"
rm -rf "$work" "$out/SHA256SUMS" && mkdir -p "$work" && cd "$work"   # no checksum file = 05-flash.sh refuses the image

# --- proof that the repack recipe is faithful: stock pieces in -> stock recovery image out, byte for byte ---
python3 -I "$mkbootimg/unpack_bootimg.py" --boot_img "$kstock/recovery.img" --out stock --format mkbootimg > mkbootimg-args.txt
eval "set -- $(cat mkbootimg-args.txt)"
python3 "$mkbootimg/mkbootimg.py" "$@" --output stock-repack.img
orig=$("$host/avbtool" info_image --image "$kstock/recovery.img" | awk '/Original image size/ {print $4}')
cmp <(head -c "$orig" "$kstock/recovery.img") stock-repack.img
echo "stock repack is byte-identical ($orig bytes)"

# --- kernel: the one in the flashed boot.img. Its ABI check covers recovery only if the modules are the same files. ---
python3 -I "$mkbootimg/unpack_bootimg.py" --boot_img "$HOME/sabrina-images/rom/boot.img" --out boot > /dev/null
cmp boot/dtb stock/dtb
unroot stock/ramdisk stock-root
for ko in stock-root/lib/modules/*.ko; do cmp "$ko" "$kstock/ramdisk/lib/modules/${ko##*/}"; done

# --- prop.default: drop the list that makes a factory reset erase env (the unlock) ---
# The USB ids Lineage's init.rc reads (ro.recovery.usb.*) are already in stock's file.
wipe='ro.odm.fdr.extra_wipe_partitions=cri_data,env,param,tee'
[ "$(grep -cx "$wipe" stock-root/prop.default)" -eq 1 ] || die "wipe list line not found exactly once"
[ "$(grep -c '^ro.recovery.usb.vid=' stock-root/prop.default)" -eq 1 ] || die "stock no longer sets ro.recovery.usb.vid"
grep -vx "$wipe" stock-root/prop.default > prop.default

python3 -I "$here/ramdisk-edit.py" stock/ramdisk ramdisk.gz \
  --tree ="$built" --tree res/images="$tree/bootable/recovery/res-xhdpi/images" --replace prop.default=prop.default \
  --replace system/etc/security/otacerts.zip="$tree/out/target/product/generic/system/etc/security/otacerts.zip"
# ^ the system image's key list (ours only). The tree's own recovery list also trusts LineageOS's official
#   key, which would let an official sabrina zip — bootloader included — install without a prompt.

# --- pack with stock's exact header values; only kernel and ramdisk change ---
args=(); skip=0
for a in "$@"; do
  case $skip in kernel) a=$work/boot/kernel;; ramdisk) a=$work/ramdisk.gz;; esac
  args+=("$a"); skip=0
  case $a in --kernel) skip=kernel;; --ramdisk) skip=ramdisk;; esac
done
python3 "$mkbootimg/mkbootimg.py" "${args[@]}" --output "$out/recovery.img"

props=()
while IFS= read -r line; do props+=(--prop "$line"); done < <("$host/avbtool" info_image --image "$kstock/recovery.img" | sed -n "s/^    Prop: \(\S*\) -> '\(.*\)'$/\1:\2/p")
"$host/avbtool" add_hash_footer --image "$out/recovery.img" --partition_name recovery --partition_size $size \
  --algorithm SHA256_RSA4096 --key "$certs/avb.pem" --rollback_index 0 --hash_algorithm sha256 "${props[@]}"
"$host/avbtool" verify_image --image "$out/recovery.img" --key "$certs/avb.pem"
[ "$(stat -c %s "$out/recovery.img")" -eq $size ]

# --- everything below rereads the finished image ---
python3 -I "$mkbootimg/unpack_bootimg.py" --boot_img "$out/recovery.img" --out readback --format mkbootimg > readback-args.txt
for f in dtb second recovery_dtbo; do cmp readback/$f stock/$f; done
cmp readback/kernel boot/kernel
strip() { sed -E 's/--(kernel|ramdisk|second|dtb|recovery_dtbo) [^ ]+//g' "$1"; }
cmp <(strip mkbootimg-args.txt) <(strip readback-args.txt)
unroot readback/ramdisk root
for f in init system/bin/init system/bin/linker system/bin/adbd system/bin/fastbootd res/images/font_menu.png sepolicy \
         system/etc/init/hw/init.rc plat_file_contexts lib/modules/modules.load.recovery lib/modules/amlogic-input.ko lib/modules/dwc_otg.ko; do
  [ -e root/$f ] || [ -L root/$f ] || die "missing $f"
done
cmp root/system/bin/recovery "$built/system/bin/recovery"
# The stock plugin (ChromecastDevice::PostWipeData) erased env after a factory reset; Lineage's must have replaced it.
[ "$(grep -c -e extra_wipe_partitions -e ChromecastDevice root/system/lib/librecovery_ui_ext.so)" -eq 0 ] || die "stock wipe plugin still present"
[ "$(grep -c extra_wipe_partitions root/prop.default)" -eq 0 ] || die "wipe list still present"
# Nothing else may name env. Upstream's allowance: Amlogic's display service and the SELinux label files.
envrefs=$(grep -rl 'by-name/env' root | grep -v -e '/systemcontrol_static$' -e 'file_contexts$' || true)
[ -z "$envrefs" ] || die "env named in: $envrefs"
# Only zips signed with our release key verify; Google's OTAs do not.
cmp <(unzip -p root/system/etc/security/otacerts.zip) "$tree/vendor/lineage-priv/keys/releasekey.x509.pem" || die "otacerts.zip is not exactly our release cert"

(cd "$out" && sha256sum recovery.img | tee SHA256SUMS)
echo "RECOVERY OK: $out/recovery.img  (payload $("$host/avbtool" info_image --image "$out/recovery.img" | awk '/Original image size/ {print $4}') of $size bytes)"
