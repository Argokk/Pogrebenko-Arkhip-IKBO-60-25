#!/bin/sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
mkdir -p "$project_dir/out"
build_dir=$(mktemp -d "$project_dir/out/run.XXXXXXXX")
trap 'rm -rf -- "$build_dir"' EXIT
sh "$project_dir/build.sh" "$build_dir"
java -cp "$build_dir/classes:$project_dir/out/antlr-4.13.2-complete.jar" Main "$@"
