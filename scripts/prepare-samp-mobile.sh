#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM="$ROOT/vendor/samp-mobile"
CPP="$UPSTREAM/app/src/main/cpp"
HEADER="$CPP/SAMPMOBILE/Game/AudioStream.h"

if [[ ! -f "$HEADER" ]]; then
  echo "SA-MP Mobile submodule is missing. Run: git submodule update --init --recursive" >&2
  exit 1
fi

# Upstream stores Deps/Bass/Bass.h but some translation units include
# <bass.h>. Normalize all occurrences for case-sensitive Linux filesystems.
while IFS= read -r -d '' file; do
  sed -i -e 's|#include <bass.h>|#include <Bass.h>|g' -e 's|#include "bass.h"|#include "Bass.h"|g' "$file"
done < <(grep -RIlZ -e '#include <bass.h>' -e '#include "bass.h"' "$CPP")

if grep -RInE '#include ([<"]bass.h[>"])' "$CPP"; then
  echo "Unpatched lowercase BASS include remains." >&2
  exit 1
fi
grep -q '#include <Bass.h>' "$HEADER"
echo "Applied Nyx compatibility patch: BASS includes use Bass.h."
