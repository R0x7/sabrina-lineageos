#!/usr/bin/env python3
# Group SELinux denials from logcat/dmesg files into unique (source, target, class, perms) rules.
import re, sys, collections
pat = re.compile(r'avc:\s+denied\s+\{([^}]*)\}.*?scontext=u:(?:object_)?r:([^:\s]+):\S*\s+tcontext=u:(?:object_)?r:([^:\s]+):\S*\s+tclass=(\S+)(.*)')
rules = collections.defaultdict(lambda: [set(), 0, set()])
total = 0
for path in sys.argv[1:]:
    for line in open(path, errors='replace'):
        m = pat.search(line)
        if not m: continue
        total += 1
        perms, s, t, c, rest = m.groups()
        r = rules[(s, t, c)]
        r[0].update(perms.split()); r[1] += 1
        d = re.search(r'(?:name|path|comm)="([^"]+)"', line)
        if d and len(r[2]) < 3: r[2].add(d.group(1)[:50])
        p = re.search(r'property=(\S+)', line)
        if p and len(r[2]) < 4: r[2].add('prop:' + p.group(1))
print(f"{total} denial lines -> {len(rules)} unique (source, target, class) rules")
by_src = collections.Counter(); by_tgt = collections.Counter()
for (s, t, c), (perms, n, _) in rules.items(): by_src[s] += 1; by_tgt[t] += 1
print("\nrules per source domain:"); print("  " + ", ".join(f"{s}={n}" for s, n in by_src.most_common(45)))
print("\nrules per target type (top 25):"); print("  " + ", ".join(f"{t}={n}" for t, n in by_tgt.most_common(25)))
print("\nall rules (count, rule, examples):")
for (s, t, c), (perms, n, ex) in sorted(rules.items(), key=lambda kv: (kv[0][0], -kv[1][1])):
    print(f"  {n:5d}  allow {s} {t}:{c} {{ {' '.join(sorted(perms))} }};  {' '.join(sorted(ex))}")
