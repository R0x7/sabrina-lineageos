#!/bin/bash
# Regenerates tree-patches/*.patch: every local edit in ~/android16 that the ROM repo does not already carry
# (its patches from scripts/apply-patches.sh and its device tree). Only reads the source tree.
# Run from WSL after any tree edit:  bash tree-patches/make.sh
# Re-apply on a fresh tree, after Phase 4:  cat tree-patches/*.patch | patch -p1 -d ~/android16
set -euo pipefail
TREE=${TREE:-$HOME/android16}
ROM=${ROM:-$HOME/lineageos-23.2-sabrina}
OUT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
rm -f "$OUT"/*.patch

# git projects: (HEAD + the ROM repo's patches for that project) against the working tree
cd "$TREE"
dirty=$(python3 .repo/repo/repo forall -j8 -c '[ -z "$(git status --porcelain)" ] || echo "$REPO_PATH"')
for p in $dirty; do
    g=(git -C "$TREE/$p")
    GIT_INDEX_FILE=$tmp/a "${g[@]}" read-tree HEAD
    { grep -oP "^apply \Q$p\E \"\\\$here/\K[^\"]+" "$ROM/scripts/apply-patches.sh" || true; } | while read -r f; do
        GIT_INDEX_FILE=$tmp/a "${g[@]}" apply --cached "$ROM/$f"
    done
    cp "$("${g[@]}" rev-parse --absolute-git-dir)/index" "$tmp/b"
    GIT_INDEX_FILE=$tmp/b "${g[@]}" add -A
    b=$(GIT_INDEX_FILE=$tmp/b "${g[@]}" write-tree)
    patch=$OUT/${p//\//_}.patch
    "${g[@]}" diff --src-prefix="a/$p/" --dst-prefix="b/$p/" "$(GIT_INDEX_FILE=$tmp/a "${g[@]}" write-tree)" "$b" > "$patch"
    if [ -s "$patch" ]; then
        # self-check: ROM state + this patch must give exactly the working tree
        GIT_INDEX_FILE=$tmp/a "${g[@]}" apply --cached -p$(( $(awk -F/ '{print NF}' <<<"$p") + 1 )) "$patch"
        [ "$(GIT_INDEX_FILE=$tmp/a "${g[@]}" write-tree)" = "$b" ] || { echo "MISMATCH in $p" >&2; exit 1; }
    else
        rm "$patch"
    fi
done

# device tree (not a git project): the ROM repo's copy against the tree's copy.
# proprietary/ holds stock blobs (never commit); SabrinaHome/ is this repo's launcher/ (launcher/sync.sh).
d=device/google/sabrina16
mkdir -p "$tmp/d/a/device/google" "$tmp/d/b/device/google"
ln -s "$ROM/$d" "$tmp/d/a/$d"; ln -s "$TREE/$d" "$tmp/d/b/$d"
# sed drops the file timestamps, so an unchanged tree regenerates an unchanged patch
(cd "$tmp/d" && { diff -ruN -x proprietary -x SabrinaHome "a/$d" "b/$d" || [ $? -eq 1 ]; }) |
    sed -E 's/^(---|\+\+\+) (\S+)\t.*/\1 \2/' > "$OUT/device_google_sabrina16.patch"
! grep -q '^Binary files' "$OUT/device_google_sabrina16.patch" || { echo "binary file in $d: not captured" >&2; exit 1; }

git -C "$ROM" rev-parse HEAD > "$OUT/ROM-REPO-COMMIT"
wc -l "$OUT"/*.patch
