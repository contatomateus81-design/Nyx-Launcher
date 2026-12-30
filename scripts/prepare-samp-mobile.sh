#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM="$ROOT/vendor/samp-mobile"
HEADER="$UPSTREAM/app/src/main/cpp/SAMPMOBILE/Game/AudioStream.h"

if [[ ! -f "$HEADER" ]]; then
  echo "SA-MP Mobile submodule is missing. Run: git submodule update --init --recursive" >&2
  exit 1
fi

# The pinned upstream revision stores Deps/Bass/Bass.h but several C++
# translation units include <bass.h>. Linux filesystems are case-sensitive;
# normalize all occurrences locally without changing the upstream submodule.
while IFS= read -r -d '' file; do
  sed -i 's/#include <bass\\.h>/#include <Bass.h>/g' "$file"
done < <(grep -RIlZ '#include <bass.h>' "$UPSTREAM/app/src/main/cpp")

if grep -RIn '#include <bass.h>' "$UPSTREAM/app/src/main/cpp"; then
  echo "Unpatched lowercase BASS include remains." >&2
  exit 1
fi
grep -q '#include <Bass.h>' "$UPSTREAM/app/src/main/cpp/SAMPMOBILE/Game/AudioStream.h"
echo "Applied Nyx compatibility patch: BASS includes use Bass.h."
