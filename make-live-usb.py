"""Write an Ubuntu ISO raw to a USB stick with the `persistent` boot flag patched in.

Run elevated:  python make-live-usb.py <iso> <disk-number> <expected-name-fragment>
Ubuntu's casper creates an ext4 `writable` partition in the stick's free space on first
boot; with `persistent` on the kernel line it becomes the overlay that survives reboots.
ERASES THE WHOLE DISK.
"""
import hashlib, mmap, subprocess, sys

OLD, NEW = b"quiet splash", b"persistent  "  # same length, so the ISO layout is untouched
MB = 1 << 20
HEAD = MB  # written last: no partition table on the stick = Windows mounts nothing mid-write


def ps(cmd):
    return subprocess.run(["powershell", "-NoProfile", "-Command", cmd],
                          capture_output=True, text=True, check=True).stdout.strip()


def patch_offsets(iso):
    """Offsets of OLD that sit on a casper kernel line (i.e. in grub.cfg / loopback.cfg)."""
    offs, i = [], iso.find(OLD)
    while i != -1:
        if b"/casper/vmlinuz" in iso[max(0, i - 80):i]:
            offs.append(i)
        i = iso.find(OLD, i + 1)
    return offs


def patched(iso, offs, a, b):
    buf = bytearray(iso[a:b])
    for o in offs:
        for k in range(len(NEW)):
            if a <= o + k < b:
                buf[o + k - a] = NEW[k]
    return bytes(buf)


def main(iso_path, disk, name):
    # Trust boundary: refuse anything that is not the small USB stick we were told about.
    bus, size, friendly = ps(
        f"$d=Get-Disk -Number {disk}; \"$($d.BusType)|$($d.Size)|$($d.FriendlyName)\"").split("|")
    assert bus == "USB", f"disk {disk} is {bus}, not USB"
    assert int(size) < 64 * 1024 * MB, f"disk {disk} is {int(size) >> 30} GB, too big to be the stick"
    assert name.lower() in friendly.lower(), f"disk {disk} is '{friendly}', expected '{name}'"

    with open(iso_path, "rb") as f:
        iso = mmap.mmap(f.fileno(), 0, access=mmap.ACCESS_READ)
    n = len(iso)
    assert n % 512 == 0 and n < int(size)
    offs = patch_offsets(iso)
    assert offs, "no 'quiet splash' kernel line found - ISO layout changed, nothing written"
    assert all(o >= HEAD for o in offs)
    print(f"patching {len(offs)} kernel line(s); writing {n >> 20} MB to disk {disk} ({friendly})", flush=True)

    ps(f"Clear-Disk -Number {disk} -RemoveData -RemoveOEM -Confirm:$false")
    want = hashlib.sha256()
    with open(rf"\\.\PhysicalDrive{disk}", "r+b", buffering=0) as dev:
        for a in list(range(HEAD, n, 4 * MB)) + [0]:
            b = HEAD if a == 0 else min(a + 4 * MB, n)
            dev.seek(a)
            dev.write(patched(iso, offs, a, b))
            if a % (512 * MB) < 4 * MB:
                print(f"  written {a >> 20} MB", flush=True)
        # read back the whole image: a flaky stick must not be found out mid-unlock
        got = hashlib.sha256()
        dev.seek(0)
        for a in range(0, n, 4 * MB):
            b = min(a + 4 * MB, n)
            want.update(patched(iso, offs, a, b))
            got.update(dev.read(b - a))
    assert got.digest() == want.digest(), "READ-BACK MISMATCH - stick is bad or write failed"
    print("OK: verified", got.hexdigest(), flush=True)


if __name__ == "__main__":
    try:
        main(sys.argv[1], int(sys.argv[2]), sys.argv[3])
    except BaseException as e:  # elevated window closes on exit; the log must say why
        print("FAILED:", repr(e), flush=True)
        raise
