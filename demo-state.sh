#!/bin/sh
# Replaces the two active Java files with the selected lecture snapshot.
set -eu
cd "$(dirname "$0")"

case "${1:-}" in
    original)        code=original; tests=starter ;;
    partial)         code=partial;  tests=starter ;;
    partial-failing) code=partial;  tests=full ;;
    fixed)           code=fixed;    tests=full ;;
    *)
        echo "Usage: sh demo-state.sh {original|partial|partial-failing|fixed}" >&2
        exit 2
        ;;
esac

mkdir -p src/main/java/com/woutwerkman/debuggingworkshop src/test/java/com/woutwerkman/debuggingworkshop
cp "demo-states/$code.java.txt" src/main/java/com/woutwerkman/debuggingworkshop/BookingStore.java
cp "demo-states/$tests-test.java.txt" src/test/java/com/woutwerkman/debuggingworkshop/BookingStoreTest.java
echo "Loaded $1. Active Java files were replaced."
