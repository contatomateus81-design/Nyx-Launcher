#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
NYX_APP="$ROOT/app/src/main"
UPSTREAM="$ROOT/vendor/samp-mobile/app/src/main"
UPSTREAM_GRADLE="$ROOT/vendor/samp-mobile/app/build.gradle"
PTBR_STRINGS="$ROOT/scripts/locales/pt-rBR/strings.xml"
UPSTREAM_SETTINGS="$ROOT/vendor/samp-mobile/app/src/main/java/com/sampmobile/launcher/ui/fragment/SettingsPageFragment.java"

test -f "$NYX_APP/assets/backgrounds/nyx-landscape.jpg"
test -f "$NYX_APP/res/drawable-nodpi/ic_launcher.jpg"
test -f "$UPSTREAM/res/layout/activity_main.xml"
test -f "$UPSTREAM/res/values/strings.xml"
test -f "$UPSTREAM_GRADLE"
test -f "$PTBR_STRINGS"
test -f "$UPSTREAM_SETTINGS"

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

# Install the complete Brazilian Portuguese resource table. This keeps every
# existing resource key while replacing the upstream Chinese text.
cp "$PTBR_STRINGS" "$UPSTREAM/res/values/strings.xml"

# Translate settings labels and option arrays that the upstream app hardcodes
# in Java instead of loading from Android string resources.
python3 - "$UPSTREAM_SETTINGS" "$UPSTREAM/res/values/colors.xml" "$UPSTREAM/res/layout/activity_splash.xml" <<'PY'
from pathlib import Path
import sys
settings, colors, splash = map(Path, sys.argv[1:])
s = settings.read_text(encoding="utf-8")
replacements = {
    '"联机"': '"Multijogador"',
    '"画面"': '"Gráficos"',
    '"镜头"': '"Câmera"',
    '"操作"': '"Controles"',
    '"音频"': '"Áudio"',
    '"界面与聊天"': '"Interface e chat"',
    '"截图库"': '"Galeria de capturas"',
    '"问题反馈"': '"Relatar problema"',
    '"帮助与关于"': '"Ajuda e sobre"',
    '"无限制"': '"Sem limite"',
    '"自动适配屏幕"': '"Ajustar à tela"',
    '"16:9 标准宽屏"': '"16:9 padrão"',
    '"20:9 全面屏"': '"20:9 tela ampla"',
    '"21:9 超宽屏"': '"21:9 ultrawide"',
    '"16:10 平板比例"': '"16:10 tablet"',
    '"4:3 经典比例"': '"4:3 clássico"',
    '"低"': '"Baixo"',
    '"中"': '"Médio"',
    '"高"': '"Alto"',
    '"极高"': '"Muito alto"',
    '"关闭"': '"Desativado"',
    '"经典"': '"Clássico"',
    '"高级实时"': '"Avançado em tempo real"',
    '"稀少"': '"Baixa"',
    '"适中"': '"Média"',
    '"密集"': '"Alta"',
    '"近距"': '"Próxima"',
    '"标准"': '"Padrão"',
    '"远距"': '"Distante"',
    '"低视角"': '"Ângulo baixo"',
    '"高视角"': '"Ângulo alto"',
    '"锁定辅助"': '"Mira assistida"',
    '"自由准星"': '"Mira livre"',
    '"虚拟摇杆"': '"Joystick virtual"',
    '"左右按键"': '"Botões direcionais"',
    '"滑动转向"': '"Deslizar para virar"',
    '"经典布局"': '"Layout clássico"',
    '"双侧自适应"': '"Adaptável em ambos os lados"',
    '"轻度"': '"Leve"',
    '"重度"': '"Intenso"',
    '"关闭电台"': '"Desligar rádio"',
    '"自定义音乐"': '"Música personalizada"',
    '"按住说话"': '"Segurar para falar"',
    '"点击切换"': '"Toque para alternar"',
    '"原版经典准星"': '"Mira clássica original"',
    '"精简十字准星"': '"Mira em cruz simples"',
    '"中心高亮圆点"': '"Ponto central destacado"',
    '"十字加圆点"': '"Cruz com ponto"',
    '"隐藏准星"': '"Ocultar mira"',
    '"默认中文黑体"': '"Fonte padrão"',
    '"经典西文粗体"': '"Fonte ocidental clássica"',
    '"自定义字体"': '"Fonte personalizada"',
}
for old, new in replacements.items():
    s = s.replace(old, new)
settings.write_text(s, encoding="utf-8")

c = colors.read_text(encoding="utf-8")
palette = {
    '<color name="launcher_accent">#F2B32C</color>': '<color name="launcher_accent">#B86BFF</color>',
    '<color name="launcher_accent_dim">#29F2B32C</color>': '<color name="launcher_accent_dim">#29B86BFF</color>',
    '<color name="launcher_on_accent">#15110A</color>': '<color name="launcher_on_accent">#160D20</color>',
    '<color name="launcher_gold">#F2B32C</color>': '<color name="launcher_gold">#B86BFF</color>',
}
for old, new in palette.items():
    if old not in c:
        raise SystemExit("Expected launcher palette token missing: " + old)
    c = c.replace(old, new, 1)
colors.write_text(c, encoding="utf-8")

sp = splash.read_text(encoding="utf-8")
old = 'android:background="@color/launcher_bg"'
if old not in sp:
    raise SystemExit("Splash background anchor not found.")
sp = sp.replace(old, 'android:background="@drawable/launcher_backdrop"', 1)
splash.write_text(sp, encoding="utf-8")
PY

# Translate all remaining hard-coded upstream Java strings. The script fails
# the build if any Chinese string literal remains in the launcher-facing files.
python3 "$ROOT/scripts/localize-upstream-ptbr.py" "$UPSTREAM"

# The importer and game host must use the same app-private game-data directory.
SAMP_SOURCE="$UPSTREAM/java/com/sampmobile/game/SAMP.java"
MAIN_SOURCE="$UPSTREAM/java/com/sampmobile/launcher/MainActivity.java"
IMPORTER_SOURCE="$UPSTREAM/java/com/sampmobile/launcher/utils/GameDataImporter.java"
test -f "$SAMP_SOURCE"
test -f "$MAIN_SOURCE"
test -f "$IMPORTER_SOURCE"
grep -q 'getExternalFilesDir(null)' "$SAMP_SOURCE"
grep -q 'getExternalFilesDir(null)' "$MAIN_SOURCE"
grep -q 'GameDataImporter.findMissingCoreFiles' "$MAIN_SOURCE"
grep -q 'ensureGameDataOrPrompt()' "$MAIN_SOURCE"
grep -q 'String gameDir = extDir.toString().concat("/")' "$SAMP_SOURCE"
grep -q 'applicationId "com.nyxlauncher.app"' "$UPSTREAM_GRADLE"
grep -q 'nyx-launcher-unified-debug.apk' "$UPSTREAM_GRADLE"

echo "Nyx unified app overlay, PT-BR localization and GTA data import checks passed."
