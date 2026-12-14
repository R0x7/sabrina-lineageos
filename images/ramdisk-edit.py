#!/usr/bin/env python3
"""Edit a gzip'd cpio (newc) ramdisk in memory, so ownership, modes and inode order are preserved
exactly (extracting to disk as a normal user would lose them).

usage: ramdisk-edit.py <in.gz> <out.gz> [--replace NAME=FILE]... [--add NAME=FILE]...
With no edits it must reproduce the input archive byte for byte (checked on every run).
"""
import gzip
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
    assert build(entries) == raw, "cpio round trip is not byte-exact; refusing to edit"
    by_name = {e["name"]: e for e in entries}
    next_ino = max(e["ino"] for e in entries) + 1
    i = 0
    while i < len(ops):
        op, (name, path) = ops[i], ops[i + 1].split("=", 1)
        data = open(path, "rb").read()
        if op == "--replace":
            by_name[name]["data"] = data
        elif op == "--add":
            assert name not in by_name, f"{name} already exists"
            new = []
            parent = name.rsplit("/", 1)[0] if "/" in name else None
            if parent and parent not in by_name:   # one level is all we need
                new.append(dict(ino=next_ino, mode=0o040755, uid=0, gid=0, nlink=1, mtime=0, devmajor=0,
                                devminor=0, rdevmajor=0, rdevminor=0, check=0, name=parent, data=b""))
                next_ino += 1
            new.append(dict(ino=next_ino, mode=0o100644, uid=0, gid=0, nlink=1, mtime=0, devmajor=0,
                            devminor=0, rdevmajor=0, rdevminor=0, check=0, name=name, data=data))
            next_ino += 1
            entries[-1:-1] = new            # before TRAILER!!!
            by_name.update({e["name"]: e for e in new})
        else:
            raise SystemExit(f"unknown option {op}")
        i += 2
    out = build(entries)
    check, _ = parse(out)
    assert [(e["name"], e["data"]) for e in check] == [(e["name"], e["data"]) for e in entries]
    open(dst, "wb").write(gzip.compress(out, 9, mtime=0))
    print(f"ramdisk: {len(entries) - 1} entries, {len(out)} bytes uncompressed")


if __name__ == "__main__":
    main()
