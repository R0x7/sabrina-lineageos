#!/bin/bash
# Phase 6 step 1: pinned kernel sources into ~/sabrina-kernel (same pins as the ROM repo's prepare_kernel_repair.py).
set -euo pipefail
root=$HOME/sabrina-kernel
mkdir -p "$root" && cd "$root"

fetch() { # name remote revision
  if [ "$(git -C "$1" rev-parse HEAD 2>/dev/null)" != "$3" ]; then
    git init -q "$1"
    git -C "$1" remote add origin "$2" 2>/dev/null || true
    git -C "$1" fetch --depth=1 origin "$3"
    git -C "$1" checkout -q --detach FETCH_HEAD
  fi
  [ "$(git -C "$1" rev-parse HEAD)" = "$3" ] || { echo "pin mismatch in $1" >&2; exit 1; }
  echo "$1 at $3"
}
fetch common https://android.googlesource.com/kernel/common c0bad795ed1a0c02f9af7d8622ebe0cf9b446c9c
fetch common_drivers https://nest-open-source.googlesource.com/manifest_repos/amlogic-driver 997cd70d4a7705a53d751b3703cf0e9a600e42bc

# Google's published manifest for this device, to see how the two trees are laid out and built.
mkdir -p reference
curl -fsSL 'https://nest-open-source.googlesource.com/manifests/+/refs/heads/main/chromecast_with_google_tv_4k/499393.xml?format=TEXT' | base64 -d > reference/sabrina-499393.xml
curl -fsSL 'https://nest-open-source.googlesource.com/manifests/+/refs/heads/main/README.md?format=TEXT' | base64 -d > reference/nest-readme.md
echo FETCH OK
