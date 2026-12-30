#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM="$ROOT/vendor/samp-mobile"
HEADER="$UPSTREAM/app/src/main/cpp/SAMPMOBILE/Game/AudioStream.h"

if [[ ! -f "$HEADER" ]]; then
  echo "SA-MP Mobile submodule is missing. Run: git submodule update --init --recursive" >&2
  exit 1
fi

# The pinned upstream revision stores Deps/Bass/Bass.h but AudioStream.h
# includes <bass.h>. Linux filesystems are case-sensitive; normalize the
# include spelling locally without changing or forking the upstream submodule.
if grep -q '#include <bass.h>' "$HEADER"; then
  sed -i 's/#include <bass\.h>/#include <Bass.h>/' "$HEADER"
fi

grep -q '#include <Bass.h>' "$HEADER"
echo "Applied Nyx compatibility patch: AudioStream.h includes Bass.h."
