#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
test "$(git -C core rev-parse HEAD)" = 1d3c115bf969f4ef6e17689d93f3c76ee9abb473 || { echo "Unexpected core revision. Review the patch first."; exit 1; }
if ! git -C core apply --check --reverse ../privacy/core.patch 2>/dev/null; then
    git -C core apply --check ../privacy/core.patch
    git -C core apply ../privacy/core.patch
fi
git -C core apply --check --reverse ../privacy/core.patch
python3 privacy/check.py
