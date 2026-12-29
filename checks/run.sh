#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
src=app/src/main/java/com/nyxlauncher/app
javac -d "$tmp" "$src/SampQuery.java" "$src/Build69Profile.java" checks/ProfileChecks.java checks/SampQueryChecks.java
java -cp "$tmp" com.nyxlauncher.app.ProfileChecks
java -cp "$tmp" com.nyxlauncher.app.SampQueryChecks
c++ -std=c++14 -Wall -Wextra -Werror -I native checks/profile.cpp -o "$tmp/profile"
"$tmp/profile"
