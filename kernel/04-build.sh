#!/bin/bash
# Phase 6 step 4/5: build the kernel from the stock config.
#   04-build.sh baseline   -> stock config unchanged (proves we reproduce the stock ABI)
#   04-build.sh dmkey      -> stock config + CONFIG_DM_DEFAULT_KEY=y (what Android 16 needs)
# Output: ~/sabrina-kernel/out/<variant>/{vmlinux,vmlinux.symvers,arch/arm64/boot/Image}
set -euo pipefail
variant=${1:?usage: $0 baseline|dmkey}
root=$HOME/sabrina-kernel
rom=$HOME/lineageos-23.2-sabrina
src=$root/common
out=$root/out/$variant

# The ROM repo's two kernel patches, applied once. The kABI one only takes effect with DM_DEFAULT_KEY on,
# and the uapi one only affects the userspace-header self-test, so both are safe for the baseline too.
cd "$src"
# (no `git log | grep -q` here: grep exiting early kills git with SIGPIPE, which pipefail reports as "not found")
if [ -z "$(git log -n 5 --format=%H --grep='^sabrina: ROM repo kernel patches$')" ]; then
  git apply "$rom/patches/kernel/kernel-dm-default-key-kabi.patch" "$rom/patches/kernel/kernel-userspace-header.patch"
  git commit -q -am 'sabrina: ROM repo kernel patches'
fi
# Stock modules check the kernel release string (vermagic), so it has to match exactly.
# setlocalversion prints .scmversion verbatim instead of asking git.
echo '-android14-11-gf4a1f03072af' > .scmversion

# pahole needs Google's libc++; wrap it so LD_LIBRARY_PATH doesn't leak into the rest of the build.
mkdir -p "$root/host-tools/bin"
printf '#!/bin/sh\nLD_LIBRARY_PATH=%s exec %s "$@"\n' "$root/host-tools/lib64" "$root/host-tools/pahole" > "$root/host-tools/bin/pahole"
chmod +x "$root/host-tools/bin/pahole"
export PATH="$root/clang-r487747c/bin:$root/host-tools/bin:$PATH"

mk() { make -C "$src" O="$out" ARCH=arm64 LLVM=1 LLVM_IAS=1 \
         CROSS_COMPILE=aarch64-linux-gnu- CROSS_COMPILE_COMPAT=arm-linux-gnueabi- \
         KBUILD_BUILD_USER=build-user KBUILD_BUILD_HOST=build-host "$@"; }

mkdir -p "$out"
cp "$root/stock/stock.config" "$out/.config"
if [ "$variant" = dmkey ]; then
  "$src/scripts/config" --file "$out/.config" -e DM_DEFAULT_KEY
fi
mk olddefconfig
if [ "$variant" = dmkey ]; then
  grep -q '^CONFIG_DM_DEFAULT_KEY=y' "$out/.config" || { echo "DM_DEFAULT_KEY did not stick" >&2; exit 1; }
fi
# Anything olddefconfig changed relative to stock is a place our tree differs from the stock one.
diff <(grep -E '^(CONFIG_|# CONFIG_)' "$root/stock/stock.config" | sort) \
     <(grep -E '^(CONFIG_|# CONFIG_)' "$out/.config" | sort) > "$out/config-vs-stock.diff" || true
echo "config lines differing from stock: $(grep -c '^[<>]' "$out/config-vs-stock.diff" || true)"
cat "$out/config-vs-stock.diff"

mk -j12 vmlinux Image
echo "release: $(cat "$out/include/config/kernel.release")"
ls -l "$out/vmlinux" "$out/vmlinux.symvers" "$out/arch/arm64/boot/Image"
echo "BUILD OK ($variant)"
