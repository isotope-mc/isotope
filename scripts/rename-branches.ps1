# Batch rename Isotope -> Isotope across all branches
# Usage: pwsh scripts/rename-branches.ps1

$branches = @(
    "ver/1.20.2", "ver/1.20.4", "ver/1.21.4", "ver/1.21.5", "ver/26.1.2",
    "dev/1.20.6", "dev/1.21", "dev/1.21.1", "dev/1.21.3",
    "dev/1.21.4-hardfork", "dev/1.21.4-hardfork-with-new-scheduler",
    "dev/1.21.5", "dev/26.2", "dev/per-virtual-thread-tickregion",
    "exp/neo-scheduler", "ci-debug-stack"
)

function Clean-Worktree {
    # Remove untracked leftover dirs that would block checkout or git mv
    foreach ($d in @("isotope-api", "isotope-server", "maven-repo")) {
        if (Test-Path $d) {
            $tracked = git ls-files $d 2>$null
            if (-not $tracked) {
                Remove-Item -Recurse -Force $d -ErrorAction SilentlyContinue
                Write-Output "  cleaned untracked: $d"
            }
        }
    }
    # Remove untracked generated src leftovers under old names
    foreach ($d in @("isotope-api/src", "isotope-server/src")) {
        if (Test-Path $d) {
            $tracked = git ls-files $d 2>$null
            if (-not $tracked) {
                Remove-Item -Recurse -Force $d -ErrorAction SilentlyContinue
                Write-Output "  cleaned untracked: $d"
            }
        }
    }
}

$results = @{}

foreach ($branch in $branches) {
    Write-Output "`n========== $branch =========="
    
    Clean-Worktree
    git checkout $branch 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Output "ERROR: checkout failed for $branch - SKIPPING"
        $results[$branch] = "CHECKOUT-FAILED"
        continue
    }
    Clean-Worktree
    Write-Output "Checked out $branch"
    
    # 1. Remove .java from index
    $javaFiles = git ls-files '*.java'
    if ($javaFiles) {
        $javaFiles | ForEach-Object { git rm --cached $_ 2>&1 | Out-Null }
        Write-Output "Removed $(($javaFiles | Measure-Object -Line).Lines) .java from index"
    }
    
    # 2. git mv directories
    if (Test-Path "isotope-api") {
        git mv isotope-api isotope-api 2>&1 | Out-Null
        if ($LASTEXITCODE -ne 0) {
            Write-Output "ERROR: git mv isotope-api failed - SKIPPING"
            $results[$branch] = "MV-FAILED"
            continue
        }
        Write-Output "Renamed isotope-api -> isotope-api"
    }
    if (Test-Path "isotope-server") {
        git mv isotope-server isotope-server 2>&1 | Out-Null
        if ($LASTEXITCODE -ne 0) {
            Write-Output "ERROR: git mv isotope-server failed - SKIPPING"
            $results[$branch] = "MV-FAILED"
            continue
        }
        Write-Output "Renamed isotope-server -> isotope-server"
    }
    
    # 3. Rename patch files
    $patchDirs = @("isotope-api/paper-patches/features", "isotope-server/minecraft-patches/features", "isotope-server/paper-patches/features")
    foreach ($pd in $patchDirs) {
        $old = Join-Path $pd "0001-Rebrand-to-Isotope.patch"
        $new = Join-Path $pd "0001-Rebrand-to-Isotope.patch"
        if (Test-Path $old) {
            git mv $old $new 2>&1 | Out-Null
            Write-Output "Renamed patch: $old"
        }
    }
    
    # 4. Rename image files
    for ($i = 1; $i -le 6; $i++) {
        $pngOld = "public/image/Isotope_$i.png"
        $pngNew = "public/image/Isotope_$i.png"
        if (Test-Path $pngOld) { git mv $pngOld $pngNew 2>&1 | Out-Null }
        $svgOld = "public/image/SVG/Isotope_$i.svg"
        $svgNew = "public/image/SVG/Isotope_$i.svg"
        if (Test-Path $svgOld) { git mv $svgOld $svgNew 2>&1 | Out-Null }
    }
    
    # 5. Content replacement in all tracked files
    # Working-tree grep outputs bare paths (no ref: prefix); strip prefix if present
    $f1 = git grep -il "isotope" -- 2>$null | ForEach-Object { if ($_ -match ':') { ($_ -split ':', 2)[1] } else { $_ } }
    $f2 = git grep -il "Isotope" -- 2>$null | ForEach-Object { if ($_ -match ':') { ($_ -split ':', 2)[1] } else { $_ } }
    $allFiles = @(($f1 + $f2) | Sort-Object -Unique)
    
    $updated = 0
    foreach ($f in $allFiles) {
        if (-not (Test-Path $f)) { continue }
        $content = [System.IO.File]::ReadAllText($f, [System.Text.Encoding]::UTF8)
        $newContent = $content -replace 'isotope', 'isotope' -replace 'Isotope', 'Isotope'
        if ($newContent -ne $content) {
            [System.IO.File]::WriteAllText($f, $newContent, (New-Object System.Text.UTF8Encoding $false))
            $updated++
        }
    }
    Write-Output "Updated $updated files"
    
    # 6. Update .gitignore
    $gi = ".gitignore"
    if (Test-Path $gi) {
        $giContent = [System.IO.File]::ReadAllText($gi, [System.Text.Encoding]::UTF8)
        $rules = @(
            "isotope-server/src/main/java/",
            "isotope-api/src/main/java/",
            "isotope-server/src/test/",
            "isotope-api/src/test/",
            "isotope-server/src/main/resources/",
            "isotope-api/src/main/resources/",
            "isotope-server/src/log4jPlugins/",
            "isotope-server/src/assembly/",
            "isotope-server/build/",
            "isotope-api/build/",
            "/maven-repo/"
        )
        $missing = $rules | Where-Object { $giContent -notmatch [regex]::Escape($_) }
        if ($missing) {
            $append = "`n# Build artifacts (generated by applyAllPatches)`n" + ($missing -join "`n") + "`n"
            [System.IO.File]::AppendAllText($gi, $append, (New-Object System.Text.UTF8Encoding $false))
            Write-Output "Added $($missing.Count) .gitignore rules"
        }
    }
    
    # 6.5 Verify no isotope remains (case-insensitive) before committing
    $remaining = git grep -il "isotope" -- 2>$null
    if ($remaining) {
        Write-Output "WARNING: $($remaining.Count) files still contain 'isotope' (case-insensitive) - SKIPPING commit"
        $remaining | Select-Object -First 10 | ForEach-Object { Write-Output "  $_" }
        git reset --hard HEAD 2>&1 | Out-Null
        $results[$branch] = "OLDNAMES-REMAINING"
        continue
    }
    
    # 7. Stage and verify
    git add -A 2>&1 | Out-Null
    # Exclude this script itself from the commit
    git reset HEAD scripts/rename-branches.ps1 2>&1 | Out-Null
    
    $javaAdded = git diff --cached --name-status 2>$null | Where-Object { $_ -match '^A.*\.java$' }
    if ($javaAdded) {
        Write-Output "WARNING: .java files being added! Aborting commit for $branch"
        git reset --hard HEAD 2>&1 | Out-Null
        $results[$branch] = "JAVA-LEAK-ABORTED"
        continue
    }
    
    # 8. Commit
    $status = git status --short | Where-Object { $_ -notmatch 'rename-branches' }
    if (-not $status) {
        Write-Output "Nothing to commit for $branch (already clean)"
        $results[$branch] = "ALREADY-CLEAN"
        continue
    }
    
    git commit -m "Rebrand Isotope to Isotope

- Rename isotope-api -> isotope-api, isotope-server -> isotope-server
- Update all build scripts, gradle.properties, settings.gradle.kts
- Update all .patch files (package names, class names, paths)
- Update README, docs, CI workflows, badges
- Rename image files
- Remove accidentally committed generated .java source files
- Update .gitignore with isotope-* build artifact rules
- Update Java package: me.earthme.isotope -> me.earthme.isotope" 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Output "ERROR: commit failed for $branch"
        $results[$branch] = "COMMIT-FAILED"
        continue
    }
    Write-Output "Committed"
    
    # 9. Push
    git push --quiet origin $branch 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Output "ERROR: push failed for $branch (commit exists locally)"
        $results[$branch] = "PUSH-FAILED"
        continue
    }
    Write-Output "Pushed $branch"
    $results[$branch] = "OK"
}

Write-Output "`n========== SUMMARY =========="
foreach ($k in $results.Keys) {
    Write-Output ("{0,-45} {1}" -f $k, $results[$k])
}

git checkout ver/1.21.6 2>&1 | Out-Null
Write-Output "`nBack on ver/1.21.6"
