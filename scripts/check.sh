#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/classes build/test-classes
main_files=()
test_files=()
while IFS= read -r f; do main_files+=("$f"); done < <(find src/main/java -type f -name '*.java' | sort)
while IFS= read -r f; do test_files+=("$f"); done < <(find src/test/java -type f -name '*.java' | sort)
# JDK tools or the equivalent compiler/module entry point on a Java 21 runtime.
compiler=(javac)
if ! command -v javac >/dev/null 2>&1; then compiler=(java -m jdk.compiler/com.sun.tools.javac.Main); fi
"${compiler[@]}" -source 21 -target 21 -Xlint:all -Werror -d build/classes "${main_files[@]}"
"${compiler[@]}" -source 21 -target 21 -Xlint:all -Werror -cp build/classes -d build/test-classes "${test_files[@]}"
java -Djava.awt.headless=true -cp build/classes:build/test-classes rental.RentalTests
packer=(jar)
if ! command -v jar >/dev/null 2>&1; then packer=(java -m jdk.jartool/sun.tools.jar.Main); fi
"${packer[@]}" --create --file build/car-rental.jar --main-class rental.App -C build/classes .
echo "Built build/car-rental.jar"
