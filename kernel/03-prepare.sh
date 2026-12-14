#!/bin/bash
# Phase 6 step 3: Amlogic patch set onto kernel/common, plus the stock-matching compiler and pahole.
# Mirrors the ROM repo's prepare_kernel_baseline.py / prepare_kernel_host_tools.py.
set -euo pipefail
root=$HOME/sabrina-kernel
cd "$root"
patches=$root/common_drivers/auto_patch/common14-5.15/common

# --- Amlogic patches, in auto_patch.sh's order (subdir order, then filename order) ---
cd common
git checkout -q -B sabrina-patched 2>/dev/null || true
applied=0; skipped=0
for p in $(find "$patches" -name '*.patch' | sort); do
  cid=$(grep -m1 '^Change-Id:' "$p" | awk '{print $2}' || true)
  if [ -n "$cid" ] && [ -n "$(git log -n 1 --format=%H --grep="$cid")" ]; then continue; fi
  if git apply --reverse --check "$p" 2>/dev/null; then skipped=$((skipped+1)); echo "already present: ${p#$patches/}"; continue; fi
  git am -q "$p" || { echo "FAILED: ${p#$patches/}" >&2; git am --show-current-patch=diff | head -n 5 >&2; exit 1; }
  applied=$((applied+1))
done
echo "patches applied this run: $applied, already present: $skipped, commits on top of base: $(git rev-list --count c0bad795ed1a0c02f9af7d8622ebe0cf9b446c9c..HEAD)"
# Amlogic's build expects the driver tree inside the kernel tree.
[ -e common_drivers ] || ln -s ../common_drivers common_drivers
cd "$root"

# --- clang r487747c (the compiler named in the stock kernel's version string) ---
# Both downloads are pinned to a commit (the 2023 heads of android14-release and main-kernel-build-2023),
# not a branch name. No checksum of the tarball: the server builds it per request, so its bytes vary.
if [ ! -x clang-r487747c/bin/clang ]; then
  mkdir -p clang-r487747c
  curl -fL --retry 3 -o clang-r487747c.tar.gz \
    'https://android.googlesource.com/platform/prebuilts/clang/host/linux-x86/+archive/425c8149f17c8d9914bf690b4d5abe45a13fb993/clang-r487747c.tar.gz'
  tar -xzf clang-r487747c.tar.gz -C clang-r487747c && rm clang-r487747c.tar.gz
fi
clangv=$(clang-r487747c/bin/clang --version)
echo "${clangv%%$'\n'*}"
[[ $clangv == *"(10087095,"*"based on r487747c)"* ]] || { echo "not the stock kernel's compiler" >&2; exit 1; }

# --- pahole v1.23 from Google's kernel build-tools prebuilts (+ the libc++ it links against) ---
bt='https://android.googlesource.com/kernel/prebuilts/build-tools/+/e905be252a53d20c52bd9e59df3ff8fdd46b9eab/linux-x86'
if [ ! -x host-tools/pahole ]; then
  mkdir -p host-tools/lib64
  curl -fsSL "$bt/bin/pahole?format=TEXT" | base64 -d > host-tools/pahole && chmod +x host-tools/pahole
  lib=libc++.so
  for _ in 1 2 3; do   # published file may be a symlink whose content is the target name
    curl -fsSL "$bt/lib64/$lib?format=TEXT" | base64 -d > host-tools/lib64/libc++.so
    [ "$(head -c 4 host-tools/lib64/libc++.so | tail -c 3)" = "ELF" ] && break
    lib=$(cat host-tools/lib64/libc++.so)
  done
fi
[ "$(LD_LIBRARY_PATH=host-tools/lib64 host-tools/pahole --version)" = v1.23 ] || { echo "pahole is not v1.23" >&2; exit 1; }
echo "pahole v1.23"
echo PREPARE OK
