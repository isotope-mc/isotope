#!/usr/bin/env python3
"""
Generates "new file" patch sections for custom Java files and appends them
to the 0001-Rebrand-to-Isotope.patch files.

Uses git archive to extract files from the reference branch, performs
package name replacement (me.earthme.luminol -> me.earthme.isotope),
and generates unified diff patches.
"""

import subprocess
import os
import sys
import tempfile
import shutil

REPO = r"D:\Project\luminol"
REF = "archive/ver/1.21.11"
SEARCH = b"me.earthme.luminol"
REPLACE = b"me.earthme.isotope"

def run(cmd, **kwargs):
    """Run a command and return stdout."""
    result = subprocess.run(cmd, capture_output=True, cwd=REPO, **kwargs)
    if result.returncode != 0:
        stderr = result.stderr.decode("utf-8", errors="replace")
        raise RuntimeError(f"Command failed: {cmd}\n{stderr}")
    return result.stdout

def get_file_list(prefix, patterns):
    """Get list of Java files under a prefix from the reference branch."""
    output = run(["git", "ls-tree", "-r", REF, "--name-only"])
    lines = output.decode("utf-8").strip().split("\n")
    result = []
    for line in lines:
        if line.startswith(prefix) and line.endswith(".java"):
            rel = line[len(prefix):]
            if any(p in rel for p in patterns):
                result.append(rel)
    return sorted(result)

def extract_files(prefix, extract_dir):
    """Extract files from git archive into extract_dir."""
    os.makedirs(extract_dir, exist_ok=True)
    # git archive outputs a tar stream
    archive_proc = subprocess.Popen(
        ["git", "archive", REF, prefix],
        stdout=subprocess.PIPE,
        cwd=REPO
    )
    tar_proc = subprocess.Popen(
        ["tar", "-x", "-C", extract_dir],
        stdin=archive_proc.stdout,
        cwd=REPO
    )
    archive_proc.stdout.close()
    tar_proc.wait()
    archive_proc.wait()
    if archive_proc.returncode != 0 or tar_proc.returncode != 0:
        raise RuntimeError(f"Failed to extract archive for {prefix}")

def generate_diff(repo_path, source_file):
    """Generate a unified diff for a new file."""
    with open(source_file, "rb") as f:
        content = f.read()
    
    # Replace package names
    content = content.replace(SEARCH, REPLACE)
    
    # Write modified content to temp file
    tmp = tempfile.NamedTemporaryFile(delete=False, suffix=".java")
    tmp.write(content)
    tmp.close()
    
    try:
        # Compute git blob hash
        hash_result = run(["git", "hash-object", tmp.name])
        blob_hash = hash_result.decode("utf-8").strip()
        
        # Count lines
        text = content.decode("utf-8")
        lines = text.split("\n")
        # Remove trailing empty line
        if lines and lines[-1] == "":
            lines = lines[:-1]
        # Strip \r from each line
        lines = [line.rstrip("\r") for line in lines]
        line_count = len(lines)
        
        # Build diff
        diff_lines = [
            f"diff --git a/{repo_path} b/{repo_path}",
            "new file mode 100644",
            f"index 0000000000000000000000000000000000000000..{blob_hash}",
            "--- /dev/null",
            f"+++ b/{repo_path}",
            f"@@ -0,0 +1,{line_count} @@",
        ]
        for line in lines:
            diff_lines.append(f"+{line}")
        
        return "\n".join(diff_lines) + "\n"
    finally:
        os.unlink(tmp.name)

def process_patch(patch_file, ref_prefix, source_prefix, path_prefix, files):
    """Process a set of files and append their diffs to a patch file."""
    print(f"\n=== Processing {len(files)} files for {patch_file} ===")
    
    # Check if already applied
    with open(patch_file, "r", encoding="utf-8") as f:
        existing = f.read()
    
    first_file = files[0].replace("me/earthme/luminol/", "me/earthme/isotope/")
    check_path = path_prefix + first_file
    if f"diff --git a/{check_path} b/{check_path}" in existing:
        print(f"  Already contains new file diffs for {check_path}. Skipping.")
        return
    
    # Extract files
    extract_dir = os.path.join(tempfile.gettempdir(), f"isotope_extract_{os.getpid()}")
    try:
        extract_files(source_prefix, extract_dir)
        
        all_diffs = []
        processed = 0
        skipped = 0
        
        for file in files:
            source_file = os.path.join(extract_dir, source_prefix, file)
            
            if not os.path.exists(source_file):
                print(f"  ! Not found: {source_file}")
                skipped += 1
                continue
            
            try:
                new_path = path_prefix + file.replace("me/earthme/luminol/", "me/earthme/isotope/")
                diff = generate_diff(new_path, source_file)
                all_diffs.append(diff)
                print(f"  + {new_path}")
                processed += 1
            except Exception as e:
                print(f"  ! Skipped {file}: {e}")
                skipped += 1
        
        # Append to patch file
        if not existing.endswith("\n"):
            existing += "\n"
        
        with open(patch_file, "w", encoding="utf-8", newline="\n") as f:
            f.write(existing)
            for diff in all_diffs:
                f.write(diff)
        
        total_chars = sum(len(d) for d in all_diffs)
        print(f"Updated: {patch_file}")
        print(f"  Processed: {processed}, Skipped: {skipped}")
        print(f"  Appended: {total_chars} chars")
    finally:
        shutil.rmtree(extract_dir, ignore_errors=True)

def main():
    os.chdir(REPO)
    
    # === API files (16 files) ===
    api_files = [
        "gg/pufferfish/pufferfish/sentry/SentryContext.java",
        "gg/pufferfish/pufferfish/simd/SIMDChecker.java",
        "gg/pufferfish/pufferfish/simd/SIMDDetection.java",
        "gg/pufferfish/pufferfish/simd/VectorMapPalette.java",
        "me/earthme/luminol/api/RegionStats.java",
        "me/earthme/luminol/api/ThreadedRegion.java",
        "me/earthme/luminol/api/ThreadedRegionizer.java",
        "me/earthme/luminol/api/TickRegionData.java",
        "me/earthme/luminol/api/entity/EntityTeleportAsyncEvent.java",
        "me/earthme/luminol/api/entity/PostEntityPortalEvent.java",
        "me/earthme/luminol/api/entity/PreEntityPortalEvent.java",
        "me/earthme/luminol/api/entity/player/PostPlayerRespawnEvent.java",
        "me/earthme/luminol/api/portal/EndPlatformCreateEvent.java",
        "me/earthme/luminol/api/portal/PortalLocateEvent.java",
        "org/leavesmc/leaves/plugin/FeatureManager.java",
        "org/leavesmc/leaves/plugin/Features.java",
    ]
    
    process_patch(
        "isotope-api/paper-patches/features/0001-Rebrand-to-Isotope.patch",
        REF,
        "luminol-api/src/main/java",
        "src/main/java/",
        api_files
    )
    
    # === Server files (146 files) ===
    print("\nFetching server file list from archive...")
    server_files = get_file_list(
        "luminol-server/src/main/java/",
        ["me/earthme/luminol/", "gg/pufferfish/", "org/leavesmc/"]
    )
    print(f"Found {len(server_files)} server files")
    
    process_patch(
        "isotope-server/minecraft-patches/features/0001-Rebrand-to-Isotope.patch",
        REF,
        "luminol-server/src/main/java",
        "",
        server_files
    )
    
    print("\n=== Done! ===")
    print("Verify with:")
    print("  git diff --stat")
    print("  git diff --check")

if __name__ == "__main__":
    main()
