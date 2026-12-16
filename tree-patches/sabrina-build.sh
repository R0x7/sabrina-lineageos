#!/bin/bash
# Phase 5: system image build, per BUILDING.md. Log: ~/android16/build.log
set -eo pipefail   # no -u: envsetup.sh/lunch read unset variables
cd ~/android16
# Undocumented prerequisite: the vendor/lineage patch makes ninja read this instead of running repo
# in its sandbox (see scripts/pipeline/apply_build_fixes.py). Only replaced when changed, to keep incremental builds.
mkdir -p out
python3 .repo/repo/repo manifest -r -o out/sabrina-source-manifest.xml.tmp
cmp -s out/sabrina-source-manifest.xml.tmp out/sabrina-source-manifest.xml || mv out/sabrina-source-manifest.xml.tmp out/sabrina-source-manifest.xml
source build/envsetup.sh
source vendor/lineage/vars/aosp_target_release
lunch lineage_gsi_sabrina16 "$aosp_target_release" user
# TARGETS="fastboot adb" ~/sabrina-build.sh   builds the host flashing tools instead
m -j4 ${TARGETS:-systemimage checkvintf lpmake lpdump}
