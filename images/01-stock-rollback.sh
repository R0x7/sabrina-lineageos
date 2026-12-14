#!/bin/bash
# Phase 7 step 1: the ROLLBACK set — stock super/boot/vbmeta, rebuilt from the OTA and checked against
# Google's own signature. INSTALL.md wants these ready before anything is flashed.
# Output: ~/sabrina-images/stock/{super.sparse.img,boot.img,vbmeta.img}
set -euo pipefail
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
host=$HOME/android16/out/host/linux-x86/bin
parts=$HOME/sabrina-stock/partitions
kstock=$HOME/sabrina-kernel/stock          # boot.img, vbmeta.img, dt.img, dtbo.img unzipped by kernel/02
out=$HOME/sabrina-images/stock
mkdir -p "$out" && cd "$out"

for f in boot vbmeta dt dtbo; do cp --update=none "$kstock/$f.img" .; done
for p in system vendor product odm system_dlkm; do ln -sf "$parts/$p.img" "$p.img"; done

# Stock vbmeta carries Google's signature and a hash for each of the 8 images. If this passes, our
# reconstructed images are bit-for-bit what Google signed.
"$host/avbtool" verify_image --image vbmeta.img | tee verify-stock.log
grep -q 'Verifying image vbmeta.img using embedded public key' verify-stock.log
# 9 lines: the vbmeta struct itself + 8 partitions.
[ "$(grep -c ': Successfully verified' verify-stock.log)" -eq 9 ] || { echo "expected vbmeta + 8 verified partitions" >&2; exit 1; }

# Same geometry as the OTA's super_empty_all.img: 2 metadata slots of 64 KiB, 1 MiB alignment.
args=(--metadata-size=65536 --metadata-slots=2 --device=super:2084569088:1048576:0 --super-name=super
      --group=amlogic_dynamic_partitions:2080374784 --block-size=4096 --force-full-image --output=super.raw.img)
pairs=()
for p in system vendor product odm system_dlkm; do
  args+=("--partition=$p:readonly:$(stat -L -c %s "$p.img"):amlogic_dynamic_partitions" "--image=$p=$parts/$p.img")
  pairs+=("$p=$parts/$p.img")
done
rm -f super.raw.img super.sparse.img
"$host/lpmake" "${args[@]}"
[ "$(stat -c %s super.raw.img)" -eq 2084569088 ]
python3 -I "$here/verify-super.py" "$host/lpdump" super.raw.img "${pairs[@]}"
"$host/img2simg" super.raw.img super.sparse.img
# Sparse round trip must give back the raw image exactly.
"$host/simg2img" super.sparse.img super.roundtrip.img
cmp super.raw.img super.roundtrip.img && rm super.roundtrip.img super.raw.img
sha256sum super.sparse.img boot.img vbmeta.img | tee SHA256SUMS
echo "STOCK ROLLBACK SET OK: $out"
