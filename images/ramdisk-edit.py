#!/usr/bin/env python3
"""Edit a gzip'd cpio (newc) ramdisk in memory, so ownership, modes and inode order are preserved
exactly (extracting to disk as a normal user would lose them).

usage: ramdisk-edit.py <in.gz> <out.gz> [--replace NAME=FILE]... [--add NAME=FILE]... [--tree PREFIX=DIR]...
--tree lays a build output folder over the archive (PREFIX may be empty): files replace or are added.
With no edits it must reproduce the input archive byte for byte (checked on every run).
"""
import gzip
import os
import sys

FIELDS = ["ino", "mode", "uid", "gid", "nlink", "mtime", "filesize",
          "devmajor", "devminor", "rdevmajor", "rdevminor", "namesize", "check"]


def parse(raw):
    entries, o = [], 0
    while True:
        assert raw[o:o + 6] == b"070701", f"not a newc cpio entry at {o}"
        h = {k: int(raw[o + 6 + i * 8:o + 14 + i * 8], 16) for i, k in enumerate(FIELDS)}
        name = raw[o + 110:o + 110 + h["namesize"] - 1].decode()
        o = (o + 110 + h["namesize"] + 3) & ~3
        data = raw[o:o + h["filesize"]]
        o = (o + h["filesize"] + 3) & ~3
        entries.append(dict(h, name=name, data=data))
        if name == "TRAILER!!!":
            return entries, len(raw)


def build(entries, total_multiple=512):
    out = bytearray()
    for e in entries:
        name = e["name"].encode() + b"\0"
        h = dict(e, namesize=len(name), filesize=len(e["data"]))
        out += b"070701" + b"".join(b"%08x" % h[k] for k in FIELDS) + name
        out += b"\0" * (-len(out) % 4) + e["data"]
        out += b"\0" * (-len(out) % 4)
    return bytes(out + b"\0" * (-len(out) % total_multiple))


def main():
    src, dst, *ops = sys.argv[1:]
    raw = gzip.decompress(open(src, "rb").read())
    entries, _ = parse(raw)
    # stock boot ramdisks are padded to 512 bytes, the recovery ramdisk to 256
    pad = next((m for m in (512, 256) if build(entries, m) == raw), None)
    assert pad, "cpio round trip is not byte-exact; refusing to edit"
    by_name = {e["name"]: e for e in entries}
    ino = max(e["ino"] for e in entries)

    def put(name, mode, data, gid=0):   # add or replace one entry, making parent folders as needed
        nonlocal ino
        if name in by_name:
            assert by_name[name]["mode"] >> 12 != 0o04, f"{name} is a folder"
            by_name[name].update(mode=mode, uid=0, gid=gid, data=data)
            return
        parent = name.rpartition("/")[0]
        if parent and parent not in by_name:
            put(parent, 0o040755, b"")
        ino += 1
        by_name[name] = dict(ino=ino, mode=mode, uid=0, gid=gid, nlink=1, mtime=0, devmajor=0, devminor=0,
                             rdevmajor=0, rdevminor=0, check=0, name=name, data=data)
        entries.insert(-1, by_name[name])   # before TRAILER!!!

    i = 0
    while i < len(ops):
        op, (name, path) = ops[i], ops[i + 1].split("=", 1)
        if op == "--replace":
            by_name[name]["data"] = open(path, "rb").read()
        elif op == "--add":
            assert name not in by_name, f"{name} already exists"
            put(name, 0o100644, open(path, "rb").read())
        elif op == "--tree":
            found = []
            for root, dirs, files in os.walk(path):   # does not descend into linked folders; they are entries
                found += [os.path.join(root, f) for f in files + [d for d in dirs if os.path.islink(os.path.join(root, d))]]
            for p in sorted(found):
                n = os.path.join(name, os.path.relpath(p, path))
                # owner and mode as upstream's prepare_recovery_menu.py: programs root:shell 0755, the rest root 0644
                bin_ = n.startswith("system/bin/")
                if os.path.islink(p):
                    put(n, 0o120777, os.readlink(p).encode(), 2000 * bin_)
                else:
                    put(n, 0o100755 if bin_ else 0o100644, open(p, "rb").read(), 2000 * bin_)
        else:
            raise SystemExit(f"unknown option {op}")
        i += 2
    out = build(entries, pad)
    check, _ = parse(out)
    assert [(e["name"], e["data"]) for e in check] == [(e["name"], e["data"]) for e in entries]
    open(dst, "wb").write(gzip.compress(out, 9, mtime=0))
    print(f"ramdisk: {len(entries) - 1} entries, {len(out)} bytes uncompressed")


if __name__ == "__main__":
    main()
