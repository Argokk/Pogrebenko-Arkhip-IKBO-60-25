#!/bin/sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
build_dir=$(mktemp -d)
trap 'rm -rf -- "$build_dir"' EXIT
sh "$project_dir/build.sh" "$build_dir"
classpath="$build_dir/classes:$project_dir/out/antlr-4.13.2-complete.jar"
output="$build_dir/result.xml"
errors="$build_dir/errors.txt"

check_config() {
    input=$1
    shift
    printf '%s' "$input" | java -cp "$classpath" Main > "$output"
    for expected in "$@"; do
        grep -Fq -- "$expected" "$output"
    done
}

check_error() {
    input=$1
    message=$2
    if printf '%s' "$input" | java -cp "$classpath" Main > "$output" 2> "$errors"; then
        printf 'Ожидалась ошибка для: %s\n' "$input" >&2
        exit 1
    else
        test "$?" -eq 1
    fi
    test ! -s "$output"
    grep -Fq -- "$message" "$errors"
}

check_example() {
    example=$1
    expected=$2
    java -cp "$classpath" Main < "$project_dir/examples/$example.cfg" > "$output"
    grep -Fq "<number>$expected</number>" "$output"
}

check_config 'const _Hex1 = #(0x0, 0XfF, 0xA)' \
    '<constant name="_Hex1">' '<number>0</number>' '<number>255</number>' '<number>10</number>'
check_config '" комментарий
#([[<текст> & "цитата"]], [[]]) " в конце' '<string>&lt;текст&gt; &amp; "цитата"</string>' '<string/>'
check_config '#(#(0x1, #(0x2)), #())' '<number>2</number>' '<array/>'
check_config 'const limit = 0xA const result = #({+ limit {- 2 4}}, {- 0 2})' \
    '<constant name="result">' '<number>8</number>' '<number>-2</number>'
check_config 'const symbol = [[Я]] {ord symbol} {ord([[😃]])}' '<number>1071</number>' '<number>128515</number>'

check_error '0x1
#(0x2 0x3)' 'строка 2, столбец 7'
check_error '#(0x1' 'Неожиданный конец ввода'
for invalid in '0xGG' '123' 'const 1name = 0x1' 'constname = 0x1' \
    '[[незакрытая строка' '{+ 1}' '{- 1 2 3}' '{* 1 2}' '{+ 0x1foo 2}'; do
    check_error "$invalid" 'Синтаксическая ошибка'
done
check_error '{+ unknown 1}' 'Неизвестная константа'
check_error 'const n = 0x1 const n = 0x2' 'уже объявлена'
check_error '{+ [[]] 0x1}' 'требуют два числа'
check_error '{- #() 2}' 'требуют два числа'
for argument in '0x1' '[[]]' '[[ab]]'; do
    check_error "{ord $argument}" 'строку из одного символа'
done
if printf '[[\000]]' | java -cp "$classpath" Main > "$output" 2> "$errors"; then
    printf 'Ожидалась ошибка для символа NUL\n' >&2
    exit 1
fi
test ! -s "$output"
grep -Fq 'недопустимый для XML символ' "$errors"

check_example server 8081
check_example game 79
check_example weather 16
printf '%s\n' 'Все проверки Java-конвертера прошли.'
