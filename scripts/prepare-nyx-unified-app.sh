#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
NYX_APP="$ROOT/app/src/main"
UPSTREAM="$ROOT/vendor/samp-mobile/app/src/main"
UPSTREAM_GRADLE="$ROOT/vendor/samp-mobile/app/build.gradle"

test -f "$NYX_APP/assets/backgrounds/nyx-landscape.jpg"
test -f "$NYX_APP/res/drawable-nodpi/ic_launcher.jpg"
test -f "$UPSTREAM/res/layout/activity_main.xml"
test -f "$UPSTREAM/res/values/strings.xml"
test -f "$UPSTREAM_GRADLE"

# Keep the upstream launcher, game Activity, native engine and mod managers
# together in one application. Only replace its Android application identity.
python3 - "$UPSTREAM_GRADLE" <<'PY'
from pathlib import Path
import sys
p = Path(sys.argv[1])
s = p.read_text()
old = 'applicationId "com.sampmobile.launcher"'
if old not in s:
    raise SystemExit("Expected upstream applicationId was not found; refusing to patch.")
s = s.replace(old, 'applicationId "com.nyxlauncher.app"', 1)
if 'applicationId "com.nyxlauncher.app"' not in s:
    raise SystemExit("Nyx applicationId patch failed.")
s = s.replace('outputFileName = "samp.apk"', 'outputFileName = "nyx-launcher-unified-debug.apk"', 1)
p.write_text(s)
PY

# Nyx visual identity: landscape background, brand mark and purple accent.
mkdir -p "$UPSTREAM/res/drawable-nodpi"
cp "$NYX_APP/assets/backgrounds/nyx-landscape.jpg" "$UPSTREAM/res/drawable-nodpi/launcher_backdrop.jpg"
cp "$NYX_APP/res/drawable-nodpi/ic_launcher.jpg" "$UPSTREAM/res/drawable-nodpi/brand_art.jpg"

python3 - "$UPSTREAM/res/values/strings.xml" "$UPSTREAM/res/values/colors.xml" "$UPSTREAM/res/layout/activity_splash.xml" <<'PY'
from pathlib import Path
import sys
strings, colors, splash = map(Path, sys.argv[1:])
s = strings.read_text()
s = s.replace('<string name="app_name">SAMP</string>', '<string name="app_name">Nyx Launcher</string>', 1)
s = s.replace('<string name="app_title">SAMP</string>', '<string name="app_title">NYX LAUNCHER</string>', 1)
s = s.replace('<string name="launcher_title">圣安地列斯多人联机</string>', '<string name="launcher_title">NYX LAUNCHER</string>', 1)
strings.write_text(s)

c = colors.read_text()
replacements = {
    '<color name="launcher_accent">#F2B32C</color>': '<color name="launcher_accent">#B86BFF</color>',
    '<color name="launcher_accent_dim">#29F2B32C</color>': '<color name="launcher_accent_dim">#29B86BFF</color>',
    '<color name="launcher_on_accent">#15110A</color>': '<color name="launcher_on_accent">#160D20</color>',
    '<color name="launcher_gold">#F2B32C</color>': '<color name="launcher_gold">#B86BFF</color>',
}
for old, new in replacements.items():
    if old not in c:
        raise SystemExit("Expected launcher palette token missing: " + old)
    c = c.replace(old, new, 1)
colors.write_text(c)

sp = splash.read_text()
old = 'android:background="@color/launcher_bg"'
if old not in sp:
    raise SystemExit("Splash background anchor not found.")
sp = sp.replace(old, 'android:background="@drawable/launcher_backdrop"', 1)
splash.write_text(sp)
PY

# Assert the final package identity and image resources before Gradle runs.
grep -q 'applicationId "com.nyxlauncher.app"' "$UPSTREAM_GRADLE"
test -s "$UPSTREAM/res/drawable-nodpi/launcher_backdrop.jpg"
test -s "$UPSTREAM/res/drawable-nodpi/brand_art.jpg"
echo "Prepared unified Nyx application overlay (launcher + SA-MP engine + mod managers)."
echo "The APK remains compile-only until authorized GTA:SA v2.10 runtime files are supplied and device-tested."
