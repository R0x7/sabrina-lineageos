#!/bin/bash
# Log-capture helper: STOCK boot image with adb forced on and unauthenticated, for `fastboot boot` ONLY.
# Use: after a failed ROM boot the watchdog drops to the bootloader. Without removing power:
#   05-flash.sh restore --authorized, then `fastboot boot` this image, then `adb logcat -L` / `adb bugreport`
#   to read the retained kernel log of the failed boot. (fastboot -w clears saved adb keys, hence unauthenticated.)
# NEVER flash this image: it has no AVB footer and leaves adb wide open.
# Output: ~/sabrina-images/stock/boot-debug-RAMBOOT-ONLY.img
set -euo pipefail
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
mkbootimg=$HOME/android16/system/tools/mkbootimg
kstock=$HOME/sabrina-kernel/stock
out=$HOME/sabrina-images/stock
# SRC/DST: make the same debug variant of another boot image (e.g. the ROM's, to watch its boot live over adb).
src=${SRC:-$kstock/boot.img}
dst=${DST:-$out/boot-debug-RAMBOOT-ONLY.img}
work=$out/work-debug
rm -rf "$work" && mkdir -p "$work" && cd "$work"

python3 -I "$mkbootimg/unpack_bootimg.py" --boot_img "$src" --out stock --format mkbootimg > args.txt
: > force_debuggable
printf 'ro.adb.secure=0\nro.debuggable=1\nro.force.debuggable=1\n' > adb_debug.prop
python3 -I "$here/ramdisk-edit.py" stock/ramdisk ramdisk.gz --add force_debuggable=force_debuggable --add adb_debug.prop=adb_debug.prop

eval "set -- $(cat args.txt)"
args=(); swap=0
for a in "$@"; do
  if [ $swap = 1 ]; then args+=("$work/ramdisk.gz"); swap=0; else args+=("$a"); [ "$a" = --ramdisk ] && swap=1; fi
done
python3 "$mkbootimg/mkbootimg.py" "${args[@]}" --output "$dst"
python3 -I "$mkbootimg/unpack_bootimg.py" --boot_img "$dst" --out readback > /dev/null
cmp readback/kernel stock/kernel && cmp readback/dtb stock/dtb && cmp readback/second stock/second && cmp readback/ramdisk ramdisk.gz
echo "DEBUG BOOT OK (source kernel/dtb unchanged; RAM-boot only): $dst"
