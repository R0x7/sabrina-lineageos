#!/bin/bash
# Phase 8: guarded flashing, modelled on the ROM author's watchdog_trial.py.
# Writes ONLY super, boot and vbmeta (and recovery, only when asked). Wipes ONLY with `fastboot -w`.
# Never touches bootloader or env.
#
#   05-flash.sh preflight               read-only checks; run this first, every time
#   05-flash.sh install --authorized    flash the ROM set, then fastboot -w        (stock -> ROM)
#   05-flash.sh update  --authorized    flash the ROM set, NO wipe      (ROM -> newer build of the same ROM, same keys)
#                                       SET=<dir> flashes another ROM set, e.g. a kept rollback copy
#   05-flash.sh restore --authorized    flash the stock rollback set, then fastboot -w
#   05-flash.sh recovery --authorized   flash ONLY recovery, from 07-recovery.sh; no wipe, ROM set untouched
#   05-flash.sh reboot  --authorized    fastboot reboot
#
# The device must already be in the bootloader's fastboot (not fastbootd) and visible to WSL (usbipd).
# Set SERIAL=... if more than one fastboot device is attached.
set -euo pipefail
step=${1:?usage: $0 preflight|install|update|restore|recovery|reboot [--authorized]}
auth=${2:-}
fb=$HOME/android16/out/host/linux-x86/bin/fastboot
img=$HOME/sabrina-images
[ -x "$fb" ] || { echo "fastboot not built: TARGETS='fastboot adb' ~/sabrina-build.sh" >&2; exit 1; }
f() { "$fb" ${SERIAL:+-s "$SERIAL"} "$@" 2>&1; }
getvar() { f getvar "$1" | sed -n "s/^$1: *//p" | tr -d '\r'; }
die() { echo "ABORT: $*" >&2; exit 1; }
# This bootloader reports sizes in hex, with or without 0x (e.g. 000000007c400000, 0x08000000).
hex() { local v=${1#0x}; [[ $v =~ ^[0-9a-fA-F]+$ ]] || return 1; echo $((16#$v)); }

require_unlocked() { local u; u=$(getvar unlocked); [ "$u" = yes ] || die "unlocked=$u — do not flash, do not wipe"; }

preflight() {
  require_unlocked
  [ "$(getvar product)" = sabrina ] || die "product is not sabrina"
  [ "$(getvar is-userspace)" = no ] || die "this is fastbootd, not the bootloader"
  local name want got
  for pair in super:2084569088 boot:16777216 vbmeta:2097152; do
    name=${pair%%:*}; want=${pair##*:}; got=$(hex "$(getvar "partition-size:$name")") || die "cannot read size of $name"
    [ "$got" -eq "$want" ] || die "partition $name is $got bytes, expected $want"
  done
  got=$(hex "$(getvar max-download-size)") || die "cannot read max-download-size"
  [ "$got" -ge $((96 * 1024 * 1024)) ] || die "max-download-size below 96M"
  echo "preflight OK: sabrina, unlocked, real bootloader, partition sizes as expected"
  pre_ok=1
}

flash_set() {  # directory
  (cd "$1" && sha256sum -c SHA256SUMS) || die "image checksums do not match SHA256SUMS in $1"
  local p out
  for p in super:super.sparse.img boot:boot.img vbmeta:vbmeta.img; do
    out=$(f -S 96M flash "${p%%:*}" "$1/${p##*:}") || { echo "$out"; die "flash ${p%%:*} failed — device state is MIXED; fix before rebooting"; }
    echo "$out"
    ! grep -q FAILED <<<"$out" || die "flash ${p%%:*} reported FAILED — device state is MIXED; fix before rebooting"
  done
  require_unlocked
}

flash_recovery() {
  local got out
  got=$(hex "$(getvar partition-size:recovery)") || die "cannot read size of recovery"
  [ "$got" -eq 25165824 ] || die "partition recovery is $got bytes, expected 25165824"
  (cd "$img/recovery" && sha256sum -c SHA256SUMS) || die "recovery.img does not match SHA256SUMS; re-run 07-recovery.sh"
  out=$(f flash recovery "$img/recovery/recovery.img") || { echo "$out"; die "flash recovery failed"; }
  echo "$out"; ! grep -q FAILED <<<"$out" || die "flash recovery reported FAILED"
}

wipe() {
  local out; out=$(f -w) || { echo "$out"; die "fastboot -w failed"; }
  echo "$out"; ! grep -q FAILED <<<"$out" || die "fastboot -w reported FAILED"
}

preflight
# A bash expansion error abandons the function but not the script, so success must be explicit.
[ "${pre_ok:-0}" = 1 ] || die "preflight did not complete"
[ "$step" = preflight ] && exit 0
[ "$auth" = --authorized ] || die "'$step' changes the device; re-run with --authorized once you mean it"
case $step in
  install) flash_set "$img/rom";   wipe ;;
  update)  flash_set "${SET:-$img/rom}" ;;
  restore) flash_set "$img/stock"; wipe ;;
  recovery) flash_recovery ;;
  reboot)  f reboot; exit 0 ;;
  *) die "unknown step $step" ;;
esac
require_unlocked
echo "$step done; still unlocked. Not rebooted — run: $0 reboot --authorized"
