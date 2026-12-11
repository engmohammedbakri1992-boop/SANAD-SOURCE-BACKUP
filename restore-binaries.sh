#!/usr/bin/env bash
# Decodes binary-assets/**/*.b64 back to their original paths.
set -euo pipefail
cd "$(dirname "$0")"
find binary-assets -name '*.b64' | while read -r f; do
  target="${f#binary-assets/}"; target="${target%.b64}"
  mkdir -p "$(dirname "$target")"
  base64 -d "$f" > "$target"
  echo "restored $target"
done
chmod +x android-sanad/gradlew 2>/dev/null || true
