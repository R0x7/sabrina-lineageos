#!/usr/bin/env python3
"""Read every partition back out of a raw super image and compare it with the image that went in.

usage: verify-super.py <lpdump> <super.raw.img> name=path [name=path ...]
Exits non-zero on any mismatch, overlap, or missing partition. Offline only.
"""
import hashlib
import re
import subprocess
import sys

lpdump, super_img, *pairs = sys.argv[1:]
inputs = dict(p.split("=", 1) for p in pairs)


def sha(path, length=None):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while chunk := f.read(1 << 20):
            h.update(chunk)
    return h.hexdigest()


dump = subprocess.check_output([lpdump, super_img], text=True)
table = dump.split("Partition table:", 1)[1].split("Super partition layout:", 1)[0]
records = re.findall(r"  Name: (\w+)\n(.*?)(?=  Name: |\Z)", table, re.S)
seen, ranges = set(), []
with open(super_img, "rb") as stream:
    for name, body in records:
        assert name in inputs, f"unexpected partition {name}"
        h, logical = hashlib.sha256(), 0
        for first, last, physical in re.findall(r"\s+(\d+) \.\. (\d+) linear super (\d+)", body):
            first, last, physical = int(first), int(last), int(physical)
            assert first == logical, f"{name}: extents not contiguous"
            length, offset = (last - first + 1) * 512, physical * 512
            ranges.append((offset, offset + length))
            stream.seek(offset)
            while length:
                chunk = stream.read(min(length, 1 << 20))
                assert chunk, f"{name}: extent runs past end of super"
                h.update(chunk)
                length -= len(chunk)
            logical = last + 1
        assert h.hexdigest() == sha(inputs[name]), f"{name}: contents differ from input image"
        print(f"  {name}: {logical * 512} bytes, matches input")
        seen.add(name)
assert seen == set(inputs), f"missing from super: {set(inputs) - seen}"
ranges.sort()
assert all(a[1] <= b[0] for a, b in zip(ranges, ranges[1:])), "overlapping extents"
print("SUPER READBACK OK")
