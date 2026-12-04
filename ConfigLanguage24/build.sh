#!/bin/sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
build_dir=${1:-"$project_dir/out"}
antlr_jar="$project_dir/out/antlr-4.13.2-complete.jar"
antlr_hash=eae2dfa119a64327444672aff63e9ec35a20180dc5b8090b7a6ab85125df4d76

mkdir -p "$project_dir/out" "$build_dir/generated" "$build_dir/classes"
if [ ! -f "$antlr_jar" ]; then
    download=$(mktemp "$project_dir/out/antlr.XXXXXXXX")
    trap 'rm -f -- "$download"' EXIT
    curl -fsSL --max-time 60 https://www.antlr.org/download/antlr-4.13.2-complete.jar -o "$download"
    printf '%s  %s\n' "$antlr_hash" "$download" | shasum -a 256 -c - >&2
    mv -f -- "$download" "$antlr_jar"
fi

java -jar "$antlr_jar" -Dlanguage=Java -visitor -no-listener -Xexact-output-dir \
    -o "$build_dir/generated" "$project_dir/src/ConfigLanguage.g4"
javac --release 17 -encoding UTF-8 -cp "$antlr_jar" -d "$build_dir/classes" \
    "$project_dir"/src/*.java "$build_dir"/generated/*.java
