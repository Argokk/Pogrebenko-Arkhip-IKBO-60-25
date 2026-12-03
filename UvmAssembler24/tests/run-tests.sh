#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

actual=$(sh run.sh tests/variant24.json out/program.bin true)
printf '%s\n' "$actual" | diff -u tests/expected.txt -
printf '%s\n' "$actual"
printf 'PASS: все четыре команды варианта 24 совпали со спецификацией.\n'
