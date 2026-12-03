#!/bin/sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if [ -x "$project_dir/.venv/bin/python" ]; then
    python="$project_dir/.venv/bin/python"
else
    python=python3
fi

if ! "$python" -c 'import lark' 2>/dev/null; then
    printf '%s\n' 'Нужен Lark. Команды установки указаны в README.md.' >&2
    exit 1
fi

exec "$python" "$project_dir/src/main.py" "$@"
