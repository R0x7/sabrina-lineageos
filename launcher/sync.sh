#!/bin/bash
# Copy the launcher source into the Android tree. Run from WSL after editing anything in this folder,
# then: ~/sabrina-build.sh && bash images/04-assemble.sh
set -euo pipefail
here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
dst=$HOME/android16/device/google/sabrina16/SabrinaHome
rm -rf "$dst" && mkdir -p "$dst"
cp -r "$here/Android.bp" "$here/AndroidManifest.xml" "$here/privapp-permissions-sabrinahome.xml" \
    "$here/src" "$here/res" "$here/power" "$here/overlay" "$dst/"
echo "launcher source copied to $dst"
