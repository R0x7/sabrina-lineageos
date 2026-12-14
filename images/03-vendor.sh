#!/bin/bash
# Phase 7 step 3: vendor.img = stock vendor + /etc/cgroups.json (makes the missing `schedtune` controller
# optional; without it Android 16 reboots ~18 s in) + the same edited fstab that went into the boot ramdisk.
# + /etc/init/sabrina-perf.rc (speed settings; its source is next to this script).
# Nothing else in vendor may change, and that is checked file by file.
# Output: ~/sabrina-images/rom/vendor.img   (run 02-boot.sh first: it writes fstab.amlogic and the key)
set -euo pipefail
host=$HOME/android16/out/host/linux-x86/bin
export PATH="$host:$PATH"                      # avbtool finds `fec` here
stockimg=$HOME/sabrina-stock/partitions/vendor.img
cgroups=$HOME/android16/device/google/sabrina16/vendor-config/cgroups.json
perfrc=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/sabrina-perf.rc
certs=$HOME/.android-certs
out=$HOME/sabrina-images/rom
work=$out/work-vendor
dbg=$host/debugfs_static
rm -rf "$work" && mkdir -p "$work" && cd "$work"

cp "$stockimg" vendor.img
avbtool erase_footer --image vendor.img

# Keep the stock file's SELinux label for the replacement fstab; cgroups.json gets the label init expects.
$dbg -R "ea_get -f $work/fstab.label /etc/fstab.amlogic security.selinux" "$stockimg"
[ -s fstab.label ]
printf 'u:object_r:vendor_cgroup_desc_file:s0\0' > cgroups.label
# The new rc gets the label of a stock rc in the same folder.
$dbg -R "ea_get -f $work/rc.label /etc/init/performance_settings.rc security.selinux" "$stockimg"
[ -s rc.label ]
cat > edit.debugfs <<EOF
rm /etc/fstab.amlogic
write $out/fstab.amlogic /etc/fstab.amlogic
set_inode_field /etc/fstab.amlogic mode 0100644
set_inode_field /etc/fstab.amlogic uid 0
set_inode_field /etc/fstab.amlogic gid 0
ea_set -f $work/fstab.label /etc/fstab.amlogic security.selinux
write $cgroups /etc/cgroups.json
set_inode_field /etc/cgroups.json mode 0100644
set_inode_field /etc/cgroups.json uid 0
set_inode_field /etc/cgroups.json gid 0
ea_set -f $work/cgroups.label /etc/cgroups.json security.selinux
write $perfrc /etc/init/sabrina-perf.rc
set_inode_field /etc/init/sabrina-perf.rc mode 0100644
set_inode_field /etc/init/sabrina-perf.rc uid 0
set_inode_field /etc/init/sabrina-perf.rc gid 0
ea_set -f $work/rc.label /etc/init/sabrina-perf.rc security.selinux
EOF
$dbg -w -f edit.debugfs vendor.img > debugfs.log 2>&1
! grep -i -E 'error|fail|no space|not found' debugfs.log || { echo "debugfs reported a problem" >&2; exit 1; }
"$host/e2fsck" -f -n vendor.img > e2fsck.log 2>&1 || { cat e2fsck.log; exit 1; }

# The stock image uses shared (deduplicated) blocks, so prove the edit touched nothing else:
# dump both filesystems and compare every file, symlink and directory.
mkdir before after
$dbg -R "rdump / $work/before" "$stockimg" > /dev/null 2>&1
$dbg -R "rdump / $work/after"  vendor.img  > /dev/null 2>&1
diff -r --no-dereference before after > inventory.diff || true
grep -v -E '^(Only in after/etc: cgroups\.json|Only in after/etc/init: sabrina-perf\.rc|diff -r --no-dereference before/etc/fstab\.amlogic after/etc/fstab\.amlogic)$' inventory.diff \
  | grep -E '^(Only in|diff -r|Binary files|File .* is a)' > unexpected.txt || true
[ ! -s unexpected.txt ] || { echo "vendor contents changed unexpectedly:" >&2; cat unexpected.txt >&2; exit 1; }
cmp after/etc/fstab.amlogic "$out/fstab.amlogic" && cmp after/etc/cgroups.json "$cgroups" && cmp after/etc/init/sabrina-perf.rc "$perfrc"
echo "files in vendor: before=$(find before | wc -l) after=$(find after | wc -l) (expect +2)"
$dbg -R "ea_get -f $work/readback3.label /etc/init/sabrina-perf.rc security.selinux" vendor.img && cmp readback3.label rc.label
$dbg -R "ea_get -f $work/readback.label /etc/cgroups.json security.selinux" vendor.img && cmp readback.label cgroups.label
$dbg -R "ea_get -f $work/readback2.label /etc/fstab.amlogic security.selinux" vendor.img && cmp readback2.label fstab.label
$dbg -R 'stat /etc/cgroups.json' vendor.img | grep -E 'Mode:|User:' | tr -s ' '
rm -rf before after

# Sign: same partition size as stock, our key, stock's descriptive props.
props=()
while IFS= read -r line; do props+=(--prop "$line"); done < <(avbtool info_image --image "$stockimg" | sed -n "s/^    Prop: \(\S*\) -> '\(.*\)'$/\1:\2/p")
[ ${#props[@]} -eq 6 ]
avbtool add_hashtree_footer --image vendor.img --partition_name vendor --partition_size "$(stat -c %s "$stockimg")" \
  --algorithm SHA256_RSA4096 --key "$certs/avb.pem" --rollback_index 0 --hash_algorithm sha256 "${props[@]}"
avbtool verify_image --image vendor.img --key "$certs/avb.pem"
mv vendor.img "$out/vendor.img"
echo "VENDOR OK: $out/vendor.img"
