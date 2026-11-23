#!/bin/sh
echo "Generating sources for MaplePile"
cd MaplePile
sh gen_sources.sh
cd ../
echo "Setting up projects"
./gradlew --refresh-dependencies --stacktrace --info applyAllPatches
echo "RESULT1=$?"
echo "Building"
./gradlew --refresh-dependencies --stacktrace createPaperclipJar
echo "RESULT2=$?"
echo "=== SCANNING FOR CORRUPT JARS in gradle caches ==="
python3 - <<'EOF'
import zipfile, os
bad = []
total = 0
for root, dirs, files in os.walk(os.path.expanduser("~/.gradle")):
    for f in files:
        if f.endswith(".jar"):
            total += 1
            p = os.path.join(root, f)
            try:
                size = os.path.getsize(p)
                with zipfile.ZipFile(p) as z:
                    n = len(z.namelist())
            except Exception as e:
                bad.append((type(e).__name__, os.path.getsize(p), p))
selected = []
for b in bad:
    print("BAD:", b[0], b[1], b[2])
print("TOTAL JARS:", total, "BAD:", len(bad))
EOF