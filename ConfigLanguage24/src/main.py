"""Read the configuration from stdin and send XML to stdout."""

import argparse
import sys

from lark.exceptions import UnexpectedInput, UnexpectedToken

from converter import convert


ERROR_STATUS = 1


def syntax_message(error, source):
    """Report the position and show the input near a syntax error."""
    if isinstance(error, UnexpectedToken) and error.token.type == "$END":
        line = source.count("\n") + 1
        column = len(source.rsplit("\n", maxsplit=1)[-1]) + 1
        return (
            f"Синтаксическая ошибка. Строка {line}, столбец {column}. "
            "Неожиданный конец ввода."
        )
    context = error.get_context(source).rstrip()
    position = f"строка {error.line}, столбец {error.column}"
    return f"Синтаксическая ошибка, {position}.\n{context}"


def main():
    """Run the converter and return a process exit code."""
    parser = argparse.ArgumentParser(
        description="Преобразует конфигурацию из stdin в XML на stdout."
    )
    parser.parse_args()
    try:
        source = sys.stdin.buffer.read().decode("utf-8")
        xml = convert(source)
        sys.stdout.buffer.write(xml)
    except UnexpectedInput as error:
        print(syntax_message(error, source), file=sys.stderr)
        return ERROR_STATUS
    except RecursionError:
        print("Ошибка. Слишком большая глубина вложенности.", file=sys.stderr)
        return ERROR_STATUS
    except (ValueError, OSError) as error:
        print(f"Ошибка. {error}", file=sys.stderr)
        return ERROR_STATUS
    return 0


if __name__ == "__main__":
    sys.exit(main())
