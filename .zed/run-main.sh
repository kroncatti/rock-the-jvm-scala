#!/usr/bin/env bash
# Usage: run-main.sh <file relative to repo root> [row]
# Finds the runnable object (extends App / has def main) at or above <row>,
# then runs it with: sbt --client "<module>/runMain <package>.<Object>"
set -euo pipefail
file="$1"; row="${2:-1}"
module="${file%%/*}"

pkg="$(grep -E '^[[:space:]]*package[[:space:]]+' "$file" \
        | sed -E 's/^[[:space:]]*package[[:space:]]+([A-Za-z0-9_.]+).*/\1/' \
        | paste -sd. -)"

obj="$(awk -v row="$row" '
  /^[[:space:]]*object[[:space:]]+[A-Za-z0-9_]+/ {
    match($0, /object[[:space:]]+[A-Za-z0-9_]+/)
    name = substr($0, RSTART, RLENGTH); sub(/object[[:space:]]+/, "", name)
    cur = name
    if ($0 ~ /extends[[:space:]]+App/) mains[NR] = name
  }
  /def[[:space:]]+main[[:space:]]*\(/ && cur != "" { mains[NR] = cur }
  END {
    best = ""; first = ""
    for (i = 1; i <= NR; i++) if (i in mains) {
      if (first == "") first = mains[i]
      if (i <= row) best = mains[i]
    }
    print (best != "" ? best : first)
  }' "$file")"

if [[ -z "$obj" ]]; then
  echo "No object extending App or defining main found in $file" >&2
  exit 1
fi

main="${pkg:+$pkg.}$obj"
echo "> $module/runMain $main"
exec sbt --client "$module/runMain $main"
