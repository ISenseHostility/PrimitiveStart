#!/usr/bin/env bash
# Builds the mod for every Minecraft target in versions/ and copies the jars to build/release/.
# Gradle needs Java 25 (set JAVA_HOME if it is not the default).
set -euo pipefail
cd "$(dirname "$0")"

targets=()
for file in versions/*.properties; do
    targets+=("$(basename "$file" .properties)")
done

rm -rf build/release
mkdir -p build/release

for target in "${targets[@]}"; do
    echo "=== Building for Minecraft ${target}"
    # Not every target has every loader (no Forge on 26.2), so drop the jars of the previous target first
    rm -rf fabric/build/libs neoforge/build/libs forge/build/libs
    ./gradlew build -Pmc="${target}"
    for loader in fabric neoforge forge; do
        if [ -d "${loader}/build/libs" ]; then
            find "${loader}/build/libs" -name '*.jar' ! -name '*-sources.jar' -exec cp {} build/release/ \;
        fi
    done
done

echo "=== Jars:"
ls -1 build/release
