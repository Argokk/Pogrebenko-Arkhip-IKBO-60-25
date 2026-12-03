#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

test_dir=$(mktemp -d)
binary="$test_dir/test.bin"
normal_binary="$test_dir/normal.bin"
copy_binary="$test_dir/copy.bin"
swap_binary="$test_dir/bswap.bin"
vector_binary="$test_dir/vector.bin"
dump="$test_dir/dump.csv"

cleanup() {
    rm -f "$binary" "$normal_binary" "$copy_binary" "$swap_binary" "$vector_binary" "$dump"
    rmdir "$test_dir"
}
trap cleanup EXIT

actual=$(sh run.sh tests/variant24.json "$binary" true)
printf '%s\n' "$actual" | diff -u tests/expected.txt -

expected_bytes=$(tail -n +2 tests/expected.txt | sed 's/0x//g' | tr -d ',[:space:]' | tr '[:upper:]' '[:lower:]')
actual_bytes=$(od -An -v -tx1 "$binary" | tr -d '[:space:]')
test "$actual_bytes" = "$expected_bytes"

normal_output=$(java -cp out Main tests/variant24.json "$normal_binary" false)
test "$normal_output" = "$(head -n 1 tests/expected.txt)"
test "$(od -An -v -tx1 "$normal_binary" | tr -d '[:space:]')" = "$expected_bytes"

printf '%s\n' "$actual"
printf 'PASS: вывод и содержимое двоичного файла совпали со спецификацией.\n'

java -cp out Main tests/copy-array.json "$copy_binary" false
sh interpret.sh "$copy_binary" "$dump" 599:603
diff -u tests/copy-expected.csv "$dump"
printf 'PASS: массив скопирован, дамп совпал с ожидаемым.\n'

java -cp out Main tests/bswap.json "$swap_binary" false
sh interpret.sh "$swap_binary" "$dump" 700:703
diff -u tests/bswap-expected.csv "$dump"
printf 'PASS: bswap переставил байты и записал результат в память.\n'

for example in basic edges patterns; do
    java -cp out Main "examples/stage5/$example.json" "$vector_binary" false
    java -cp out InterpreterMain "$vector_binary" "$dump" 800:804
    diff -u "tests/stage5/$example.csv" "$dump"
    printf 'PASS: вектор %s обработан в исходных ячейках.\n' "$example"
done
