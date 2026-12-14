#!/bin/bash
# Phase 6 step 2: pull the ground truth out of the stock OTA — kernel config, version string, and the
# symbol CRCs every stock module expects. Everything we build is checked against ~/sabrina-kernel/stock.
set -euo pipefail
root=$HOME/sabrina-kernel
stock=$root/stock
ota=$HOME/sabrina-stock/ota/sabrina-ota-0d0a14a0.zip
mkdir -p "$stock" && cd "$stock"

[ -f boot.img ] || unzip -o -q "$ota" boot.img dt.img dtbo.img vbmeta.img recovery.img -d .
[ -d boot ] || python3 -I ~/android16/system/tools/mkbootimg/unpack_bootimg.py --boot_img boot.img --out boot > boot-header.txt
cat boot-header.txt
file boot/kernel

# Decompress the kernel (gzip or lz4, whichever the header says) to a raw arm64 Image.
if [ ! -f Image ]; then
  case "$(file -b boot/kernel)" in
    gzip*) gzip -dc boot/kernel > Image ;;
    LZ4*)  lz4 -dc boot/kernel > Image ;;
    LZMA*) xz --format=lzma -dc boot/kernel > Image ;;   # sabrina stock: LZMA, 8.8 MB in a 16 MB boot partition
    *)     cp boot/kernel Image ;;
  esac
fi
[ "$(head -c 60 Image | tail -c 4)" = "ARMd" ] || { echo "Image is not a raw arm64 kernel" >&2; exit 1; }
strings Image | grep '^Linux version' > linux-version.txt   # no grep -m1: early exit trips pipefail
cat linux-version.txt
"$root/common/scripts/extract-ikconfig" Image > stock.config
echo "config lines: $(grep -c '^CONFIG_' stock.config)"

# Stock modules live in two places: 126 in vendor/lib/modules, and 17 in the boot ramdisk (the ones needed
# before /vendor is mounted: usb, thermal, mmc_block...). The ramdisk ones export symbols the vendor ones import.
if [ ! -d modules ]; then
  mkdir modules
  debugfs -R 'rdump /lib/modules modules' ~/sabrina-stock/partitions/vendor.img >/dev/null 2>&1 || true
fi
if [ ! -d ramdisk ]; then
  mkdir ramdisk
  # Not root, so device nodes are skipped; fine for reading. Repacking in Phase 7 needs the real list.
  gzip -dc boot/ramdisk | (cd ramdisk && cpio -idm --quiet --no-absolute-filenames 2>/dev/null) || true
fi
find modules ramdisk -name '*.ko' | sort > modules.list
rm -f module-exports.txt   # cache used by 05-check-abi.sh
echo "stock .ko files: $(wc -l < modules.list)"
modinfo -F vermagic "$(head -n1 modules.list)" | tee vermagic.txt

# Every (symbol, CRC) a stock module imports from the kernel. This is the ABI contract.
: > needed-crcs.raw
while read -r ko; do modprobe --dump-modversions "$ko" >> needed-crcs.raw; done < modules.list
awk '{print $2, $1}' needed-crcs.raw | sort -u > needed-crcs.txt
echo "distinct imported symbols: $(cut -d' ' -f1 needed-crcs.txt | sort -u | wc -l), distinct (symbol,crc) pairs: $(wc -l < needed-crcs.txt)"
echo STOCK REFERENCE OK
