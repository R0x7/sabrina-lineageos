#!/bin/bash
# Phase 7 step 4: sign system, make the placeholder product, then build vbmeta and super and verify the set.
# Run after 02-boot.sh and 03-vendor.sh. Offline only; nothing here talks to a device.
# Output: ~/sabrina-images/rom/{super.sparse.img,boot.img,vbmeta.img}  — the three files INSTALL.md flashes.
set -euo pipefail
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
tree=$HOME/android16
host=$tree/out/host/linux-x86/bin
export PATH="$host:$PATH"
prod=$tree/out/target/product/generic
stock=$HOME/sabrina-images/stock
certs=$HOME/.android-certs
key=$certs/avb.pem
out=$HOME/sabrina-images/rom
cd "$out"
[ -f boot.img ] && [ -f vendor.img ] || { echo "run 02-boot.sh and 03-vendor.sh first" >&2; exit 1; }
sign=(--algorithm SHA256_RSA4096 --key "$key" --rollback_index 0 --hash_algorithm sha256)
props_of() { avbtool info_image --image "$1" | sed -n "s/^    Prop: \(\S*\) -> '\(.*\)'$/\1:\2/p"; }

# --- system: filesystem bytes untouched, AOSP test-key footer replaced by one signed with our key ---
cp "$prod/system.img" system.img
size=$(stat -c %s system.img)
fsbytes=$(avbtool info_image --image system.img | awk '/Original image size/ {print $4}')
before=$(head -c "$fsbytes" system.img | sha256sum)
props=(); while IFS= read -r l; do props+=(--prop "$l"); done < <(props_of system.img)
[ ${#props[@]} -eq 6 ]
avbtool erase_footer --image system.img
avbtool add_hashtree_footer --image system.img --partition_name system --partition_size "$size" "${sign[@]}" "${props[@]}"
[ "$(head -c "$fsbytes" system.img | sha256sum)" = "$before" ]
# If boot.img asks for permissive, the init inside system must be the one that understands the request.
# (captured first: `cmd | grep -q` under pipefail can report "no match" when it matches, and skip this check)
bootinfo=$(python3 -I "$tree/system/tools/mkbootimg/unpack_bootimg.py" --boot_img boot.img --out work-boot/check)
if grep -q 'sabrina.selinux=permissive' <<<"$bootinfo"; then
  n=$(debugfs_static -R 'cat /system/bin/init' system.img 2>/dev/null | grep -a -c 'sabrina.selinux' || true)
  [ "$n" -ge 1 ] || { echo "boot.img requests permissive but system's init lacks the diagnostic patch" >&2; exit 1; }
  echo "init in system.img honours sabrina.selinux"
fi

# --- product: 4 MiB empty ext4. Never mounted (fstab entry removed); it only keeps the stock partition list. ---
rm -f product.img && truncate -s 4M product.img
mke2fs -q -t ext4 -F -b 4096 -L product product.img
e2fsck -f -n product.img > /dev/null
get() { sed -n "s/^$1=//p" "$prod/system/product/etc/build.prop"; }
patch=$(printf '%s\n' "${props[@]}" | sed -n 's/^com.android.build.system.security_patch://p')
avbtool add_hashtree_footer --image product.img --partition_name product --partition_size 8388608 "${sign[@]}" \
  --prop "com.android.build.product.os_version:$(get ro.product.build.version.release)" \
  --prop "com.android.build.product.fingerprint:$(get ro.product.build.fingerprint)" \
  --prop "com.android.build.product.security_patch:$patch"

# --- unchanged stock pieces ---
for p in dt dtbo; do cp "$stock/$p.img" .; done
for p in odm system_dlkm; do cp "$HOME/sabrina-stock/partitions/$p.img" .; done

# --- vbmeta: one root, our key, rollback 0, flags 0 (verification stays ON), all 8 images described ---
names=(boot dt dtbo odm product system system_dlkm vendor)
inc=(); for n in "${names[@]}"; do inc+=(--include_descriptors_from_image "$n.img"); done
avbtool make_vbmeta_image --output vbmeta.img --key "$key" --algorithm SHA256_RSA4096 \
  --rollback_index 0 --rollback_index_location 0 --flags 0 --padding_size 65536 "${inc[@]}"
avbtool verify_image --image vbmeta.img --key "$key" | tee verify-rom.log
[ "$(grep -c ': Successfully verified' verify-rom.log)" -eq 9 ]
info=$(avbtool info_image --image vbmeta.img)
grep -q '^Rollback Index: *0$' <<<"$info" && grep -q '^Flags: *0$' <<<"$info"
! grep -q 'Chain Partition descriptor' <<<"$info"

# --- super: same geometry as stock ---
args=(--metadata-size=65536 --metadata-slots=2 --device=super:2084569088:1048576:0 --super-name=super
      --group=amlogic_dynamic_partitions:2080374784 --block-size=4096 --force-full-image --output=super.raw.img)
pairs=(); total=0
for p in system vendor product odm system_dlkm; do
  s=$(stat -c %s "$p.img"); total=$((total + s))
  args+=("--partition=$p:readonly:$s:amlogic_dynamic_partitions" "--image=$p=$out/$p.img"); pairs+=("$p=$out/$p.img")
done
echo "logical partitions: $total of 2080374784 bytes"
[ "$total" -le 2080374784 ]
rm -f super.raw.img super.sparse.img
lpmake "${args[@]}" 2>&1 | grep -v 'Invalid sparse file format' || true
[ "$(stat -c %s super.raw.img)" -eq 2084569088 ]
python3 -I "$here/verify-super.py" "$host/lpdump" super.raw.img "${pairs[@]}"
img2simg super.raw.img super.sparse.img
simg2img super.sparse.img super.roundtrip.img && cmp super.raw.img super.roundtrip.img && rm super.roundtrip.img super.raw.img

[ "$(stat -c %s boot.img)" -eq 16777216 ] && [ "$(stat -c %s vbmeta.img)" -le 2097152 ]
sha256sum super.sparse.img boot.img vbmeta.img | tee SHA256SUMS
ls -l super.sparse.img boot.img vbmeta.img
echo "ROM IMAGE SET OK (offline-verified, NEVER BOOTED): $out"
