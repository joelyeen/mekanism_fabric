#!/usr/bin/env bash
# Copies upstream Mekanism assets (src/main/resources/assets/mekanism) and generated data/assets
# (src/datagen/generated/mekanism) into src/main/resources and converts everything.
# (Mekanism: Generators resources live in the separate mekanism_generators_fabric_26_3 project.)
# Usage: tools/sync-resources.sh <upstream checkout>
set -euo pipefail
T="$(cd "$(dirname "$0")" && pwd)"; M="$1"; R="$T/../src/main/resources"
cp -r "$M/src/main/resources/assets/mekanism/." "$R/assets/mekanism/"
rm -f "$R/assets/mekanism/convert_uv.py"
cp -r "$M/src/datagen/generated/mekanism/assets/." "$R/assets/"
cp -r "$M/src/datagen/generated/mekanism/data/." "$R/data/"
mkdir -p "$R/META-INF/services"
cp "$M/src/main/resources/META-INF/services/"* "$R/META-INF/services/"
rm -f "$R/assets/mekanism/lang/ry_UA.json"  # case-insensitive duplicate of ry_ua.json (breaks Windows/macOS checkouts)
python3 -I "$T/convert-data.py" "$R/data"
python3 -I "$T/convert-assets.py" "$R/assets/mekanism"
python3 -I "$T/convert-models.py" "$R/assets/mekanism"
python3 -I "$T/convert-ctm.py" "$R/assets/mekanism"
