#!/bin/bash
# Phase 7 step 2: boot.img = stock boot with (a) our DM_DEFAULT_KEY kernel, (b) a first-stage fstab without
# the /product entry, (c) our AVB public key in the ramdisk. The cmdline stays stock's: SELinux enforcing.
# Also creates the AVB key on first run and writes the edited fstab that 03-vendor.sh reuses.
#   SELINUX=permissive 02-boot.sh   -> add the permissive switch to the cmdline. Only works while system's
#                                      init carries the ROM's diagnostic patch (04-assemble.sh checks).
# Output: ~/sabrina-images/rom/boot.img
set -euo pipefail
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
host=$HOME/android16/out/host/linux-x86/bin
mkbootimg=$HOME/android16/system/tools/mkbootimg
kstock=$HOME/sabrina-kernel/stock
image=$HOME/sabrina-kernel/out/dmkey/arch/arm64/boot/Image
certs=$HOME/.android-certs
out=${OUT:-$HOME/sabrina-images/rom}   # OUT=... builds a trial boot image without touching the flashed set
work=$out/work-boot
selinux=${SELINUX:-enforcing}
rm -rf "$work" && mkdir -p "$work" && cd "$work"

# --- AVB key: yours, private, never in a repo. No passphrase (avbtool can't prompt for one). ---
if [ ! -f "$certs/avb.pem" ]; then
  mkdir -p "$certs" && chmod 700 "$certs"
  (umask 077 && openssl genrsa -out "$certs/avb.pem" 4096 2>/dev/null)
  echo "generated new AVB key: $certs/avb.pem  <-- back this up offline"
fi
"$host/avbtool" extract_public_key --key "$certs/avb.pem" --output "$out/sabrina.avbpubkey"

# --- proof that our repack recipe is faithful: stock pieces in -> stock boot image out, byte for byte ---
python3 -I "$mkbootimg/unpack_bootimg.py" --boot_img "$kstock/boot.img" --out stock --format mkbootimg > mkbootimg-args.txt
eval "set -- $(cat mkbootimg-args.txt)"
python3 "$mkbootimg/mkbootimg.py" "$@" --output stock-repack.img
orig=$("$host/avbtool" info_image --image "$kstock/boot.img" | awk '/Original image size/ {print $4}')
cmp <(head -c "$orig" "$kstock/boot.img") stock-repack.img
echo "stock repack is byte-identical ($orig bytes)"

# --- fstab: drop /product (our system image carries its own /system/product), trust our key for system ---
src=stock-fstab; gzip -dc stock/ramdisk > /dev/null
cp "$kstock/ramdisk/first_stage_ramdisk/fstab.amlogic" $src
sed -E -e '/^product[[:space:]]+\/product[[:space:]]/d' \
       -e '/^system[[:space:]]+\/system[[:space:]]/ s#avb_keys=.*$#avb_keys=/avb/sabrina.avbpubkey#' $src > "$out/fstab.amlogic"
[ "$(( $(wc -l < $src) - $(wc -l < "$out/fstab.amlogic") ))" -eq 1 ] || { echo "fstab edit removed the wrong number of lines" >&2; exit 1; }
[ "$(grep -c 'avb_keys=/avb/sabrina.avbpubkey$' "$out/fstab.amlogic")" -eq 1 ]
diff $src "$out/fstab.amlogic" || true

python3 -I "$here/ramdisk-edit.py" stock/ramdisk ramdisk.gz \
  --replace first_stage_ramdisk/fstab.amlogic="$out/fstab.amlogic" \
  --add avb/sabrina.avbpubkey="$out/sabrina.avbpubkey"

# --- kernel: same container as stock (legacy .lzma, 64 MiB dictionary, streamed) ---
xz --format=lzma -9 -c < "$image" > kernel.lzma
cmp <(head -c 13 kernel.lzma) <(head -c 13 stock/kernel) || { echo "lzma header differs from stock" >&2; exit 1; }
cmp <(xz --format=lzma -dc kernel.lzma) "$image"

# --- pack with stock's exact header values; only kernel, ramdisk and (optionally) cmdline change ---
args=(); skip=0
for a in "$@"; do
  if [ $skip = kernel ]; then args+=("$work/kernel.lzma"); skip=0
  elif [ $skip = ramdisk ]; then args+=("$work/ramdisk.gz"); skip=0
  elif [ $skip = cmdline ]; then
    [ "$selinux" = permissive ] && a="$a sabrina.selinux=permissive"   # read by the diagnostic init patch
    args+=("$a"); skip=0
  else
    args+=("$a")
    case $a in --kernel) skip=kernel;; --ramdisk) skip=ramdisk;; --cmdline) skip=cmdline;; esac
  fi
done
python3 "$mkbootimg/mkbootimg.py" "${args[@]}" --output "$out/boot.img"
python3 -I "$mkbootimg/unpack_bootimg.py" --boot_img "$out/boot.img" --out readback | grep -E 'kernel_size|ramdisk size|command line args'
cmp readback/kernel kernel.lzma && cmp readback/ramdisk ramdisk.gz && cmp readback/dtb stock/dtb && cmp readback/second stock/second

# --- AVB hash footer, signed with our key, stock's descriptive props retained ---
props=()
while IFS= read -r line; do props+=(--prop "$line"); done < <("$host/avbtool" info_image --image "$kstock/boot.img" | sed -n "s/^    Prop: \(\S*\) -> '\(.*\)'$/\1:\2/p")
"$host/avbtool" add_hash_footer --image "$out/boot.img" --partition_name boot --partition_size 16777216 \
  --algorithm SHA256_RSA4096 --key "$certs/avb.pem" --rollback_index 0 --hash_algorithm sha256 "${props[@]}"
"$host/avbtool" verify_image --image "$out/boot.img" --key "$certs/avb.pem"
[ "$(stat -c %s "$out/boot.img")" -eq 16777216 ]
echo "BOOT OK ($selinux): $out/boot.img"
