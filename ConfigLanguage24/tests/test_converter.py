"""Verify the language constructs and command-line behavior."""

import subprocess
import sys
import unittest
from pathlib import Path
from xml.etree import ElementTree as ET


PROJECT_DIR = Path(__file__).resolve().parents[1]
MAIN = PROJECT_DIR / "src" / "main.py"


class ConverterTests(unittest.TestCase):
    """Run the same converter entry point as the shell script."""

    def run_converter(self, source):
        return subprocess.run(
            [sys.executable, str(MAIN)],
            input=source,
            capture_output=True,
            text=True,
            encoding="utf-8",
            check=False,
            cwd=PROJECT_DIR.parent,
        )

    def parse_xml(self, source):
        result = self.run_converter(source)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(result.stderr, "")
        return ET.fromstring(result.stdout)

    def assert_input_error(self, source, message):
        result = self.run_converter(source)
        self.assertEqual(result.returncode, 1)
        self.assertEqual(result.stdout, "")
        self.assertIn(message, result.stderr)
        self.assertNotIn("Traceback", result.stderr)

    def test_hexadecimal_literals_and_name(self):
        root = self.parse_xml("const _Hex1 = #(0x0, 0XfF, 0xA)")
        self.assertEqual(root.tag, "config")
        self.assertEqual(root[0].get("name"), "_Hex1")
        self.assertEqual(
            [item.text for item in root.findall(".//number")],
            ["0", "255", "10"],
        )

    def test_strings_comments_and_escaping(self):
        source = '" comment\n#([[<текст> & "цитата"\nстрока]], [[]]) " end'
        root = self.parse_xml(source)
        first, second = root.findall("array/string")
        self.assertEqual(first.text, '<текст> & "цитата"\nстрока')
        self.assertIsNone(second.text)

    def test_nested_and_empty_arrays(self):
        root = self.parse_xml("#(#(0x1, #(0x2)), #())")
        self.assertEqual(root.findtext("array/array/array/number"), "2")
        nested, empty = root.findall("array/array")
        self.assertEqual(nested.findtext("number"), "1")
        self.assertEqual(list(empty), [])

    def test_nested_arithmetic_and_references(self):
        source = (
            "const limit = 0xA\n"
            "const result = #({+ limit {- 2 4}}, {- 0 2})"
        )
        root = self.parse_xml(source)
        self.assertEqual(
            [item.text for item in root[1].findall("array/number")],
            ["8", "-2"],
        )

    def test_ord_literal_and_reference(self):
        source = "const symbol = [[Я]]\n{ord symbol} {ord([[😃]])}"
        root = self.parse_xml(source)
        self.assertEqual(
            [item.text for item in root.findall("number")],
            [str(ord("Я")), str(ord("😃"))],
        )

    def test_syntax_error_location(self):
        self.assert_input_error("0x1\n#(0x2 0x3)", "строка 2, столбец 7")

    def test_unclosed_array(self):
        self.assert_input_error("#(0x1", "Неожиданный конец ввода")

    def test_invalid_syntax(self):
        invalid_inputs = (
            "0xGG", "123", "const 1name = 0x1", "constname = 0x1",
            "[[незакрытая строка", "{+ 1}", "{- 1 2 3}", "{* 1 2}",
        )
        for source in invalid_inputs:
            with self.subTest(source=source):
                self.assert_input_error(source, "Синтаксическая ошибка")

    def test_unknown_constant(self):
        self.assert_input_error("{+ unknown 1}", "Неизвестная константа")

    def test_duplicate_constant(self):
        source = "const n = 0x1\nconst n = 0x2"
        self.assert_input_error(source, "уже объявлена")

    def test_operand_types(self):
        for source in ("{+ [[]] 0x1}", "{- #() 2}"):
            with self.subTest(source=source):
                self.assert_input_error(source, "требуют два числа")

    def test_ord_requires_one_character(self):
        for argument in ("0x1", "[[]]", "[[ab]]"):
            with self.subTest(argument=argument):
                self.assert_input_error(
                    "{ord " + argument + "}", "строку из одного символа"
                )

    def test_xml_forbidden_character(self):
        self.assert_input_error("[[\x00]]", "недопустимый для XML символ")

    def test_example_configurations(self):
        examples = (
            ("server", "BACKUP_PORT", "8081"),
            ("game", "HEALTH_AFTER_HIT", "79"),
            ("weather", "SAMPLE_COUNT", "16"),
        )
        for example, name, expected in examples:
            with self.subTest(example=example):
                path = PROJECT_DIR / "examples" / f"{example}.cfg"
                root = self.parse_xml(path.read_text(encoding="utf-8"))
                self.assertEqual(
                    root.findtext(f"constant[@name='{name}']/number"),
                    expected,
                )


if __name__ == "__main__":
    unittest.main()
