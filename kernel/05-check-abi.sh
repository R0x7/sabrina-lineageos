#!/bin/bash
# Phase 6 step 6: would the 143 stock modules (126 in vendor + 17 in the boot ramdisk) load against our kernel?
# A module loads only if (a) the kernel release string matches its vermagic and (b) every symbol it
# imports has the same CRC in the kernel. Symbols exported by other stock modules are not our concern.
#   05-check-abi.sh baseline|dmkey     exit 0 = all match
set -euo pipefail
variant=${1:?usage: $0 baseline|dmkey}
root=$HOME/sabrina-kernel
stock=$root/stock
out=$root/out/$variant
nm=$root/clang-r487747c/bin/llvm-nm

if [ ! -f "$stock/module-exports.txt" ]; then
  while read -r ko; do "$nm" "$stock/$ko" 2>/dev/null; done < "$stock/modules.list" \
    | awk '$3 ~ /^__ksymtab_/ {sub(/^__ksymtab_/, "", $3); print $3}' | sort -u > "$stock/module-exports.txt"
fi

ours=$(cat "$out/include/config/kernel.release")
theirs=$(cut -d' ' -f1 "$stock/vermagic.txt")
echo "release: ours=$ours stock=$theirs"
rc=0
[ "$ours" = "$theirs" ] || { echo "RELEASE MISMATCH"; rc=1; }

awk -v exports="$stock/module-exports.txt" -v symvers="$out/vmlinux.symvers" -v report="$out/abi-problems.txt" '
  BEGIN {
    while ((getline line < exports) > 0) modexp[line] = 1
    while ((getline line < symvers) > 0) { split(line, f, "\t"); kernel[f[2]] = f[1] }
    printf "" > report
  }
  { sym = $1; crc = $2
    if (sym in kernel) { if (kernel[sym] == crc) ok++; else { bad++; print "CRC " sym " stock=" crc " ours=" kernel[sym] >> report } }
    else if (sym in modexp) frommod++
    else { missing++; print "MISSING " sym " " crc >> report } }
  END {
    printf "imported symbols: %d | match: %d | CRC mismatch: %d | missing from kernel: %d | provided by other stock modules: %d\n",
           NR, ok, bad, missing, frommod
    exit (bad + missing > 0) }
' "$stock/needed-crcs.txt" || rc=1

if [ -s "$out/abi-problems.txt" ]; then echo "--- first problems (full list: $out/abi-problems.txt)"; head -n 40 "$out/abi-problems.txt"; fi
[ $rc -eq 0 ] && echo "ABI OK ($variant)" || echo "ABI NOT OK ($variant)"
exit $rc
