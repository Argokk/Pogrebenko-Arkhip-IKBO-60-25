"""Convert variant 24 configuration text to XML."""

import re
from pathlib import Path
from xml.etree import ElementTree as ET

from lark import Lark
from lark.visitors import Interpreter


HEX_BASE = 16
ONE_CHARACTER = 1
STRING_DELIMITER_SIZE = 2
FORBIDDEN_XML_CHAR = re.compile(
    r"[\x00-\x08\x0b\x0c\x0e-\x1f\ud800-\udfff\ufffe\uffff]"
)
PARSER = Lark.open(
    Path(__file__).with_name("config.lark"),
    parser="lalr",
    propagate_positions=True,
    maybe_placeholders=False,
)


class ConfigError(ValueError):
    """Report a problem found while evaluating a configuration."""


def error_at(position, message):
    """Attach the position of a token or expression to an error."""
    return ConfigError(
        f"строка {position.line}, столбец {position.column}. {message}"
    )


def append_value(parent, value):
    """Represent one number, string or array as an XML element."""
    if isinstance(value, list):
        array = ET.SubElement(parent, "array")
        for item in value:
            append_value(array, item)
    elif isinstance(value, int):
        ET.SubElement(parent, "number").text = str(value)
    else:
        ET.SubElement(parent, "string").text = value


class Evaluator(Interpreter):
    """Evaluate statements in source order and build the XML tree."""

    def __init__(self):
        self.constants = {}
        self.root = ET.Element("config")

    def start(self, tree):
        """Process each complete top-level declaration or value."""
        for child in tree.children:
            value = self.visit(child)
            if child.data != "declaration":
                append_value(self.root, value)
        return self.root

    def declaration(self, tree):
        """Store a constant and include its value in the output."""
        name, expression = tree.children
        if name in self.constants:
            raise error_at(name, f"Константа «{name}» уже объявлена.")
        value = self.visit(expression)
        self.constants[name] = value
        constant = ET.SubElement(self.root, "constant", name=name)
        append_value(constant, value)

    def reference(self, tree):
        """Look up a constant that has already been declared."""
        name, = tree.children
        if name not in self.constants:
            raise error_at(name, f"Неизвестная константа «{name}».")
        return self.constants[name]

    def hex_number(self, tree):
        """Read a hexadecimal literal."""
        token, = tree.children
        return int(token, HEX_BASE)

    def decimal_number(self, tree):
        """Read a decimal operand inside a constant expression."""
        token, = tree.children
        return int(token)

    def string(self, tree):
        """Remove the delimiters and validate the string for XML."""
        token, = tree.children
        text = token[STRING_DELIMITER_SIZE:-STRING_DELIMITER_SIZE]
        if FORBIDDEN_XML_CHAR.search(text):
            raise error_at(token, "В строке есть недопустимый для XML символ.")
        return text

    def array(self, tree):
        """Evaluate the elements of a possibly nested array."""
        return self.visit_children(tree)

    def numeric_operands(self, tree):
        """Return the two integer operands of an arithmetic expression."""
        left, right = self.visit_children(tree)
        if not isinstance(left, int) or not isinstance(right, int):
            raise error_at(tree.meta, "Операции + и - требуют два числа.")
        return left, right

    def add(self, tree):
        """Add two numbers."""
        left, right = self.numeric_operands(tree)
        return left + right

    def subtract(self, tree):
        """Subtract the second number from the first."""
        left, right = self.numeric_operands(tree)
        return left - right

    def char_code(self, tree):
        """Return the Unicode code point of a single character."""
        value, = self.visit_children(tree)
        if not isinstance(value, str) or len(value) != ONE_CHARACTER:
            raise error_at(tree.meta, "ord ожидает строку из одного символа.")
        return ord(value)


def convert(source):
    """Parse and evaluate the whole document, then serialize as UTF-8 XML."""
    tree = PARSER.parse(source)
    root = Evaluator().visit(tree)
    ET.indent(root)
    xml = ET.tostring(root, encoding="utf-8", xml_declaration=True)
    return xml.replace(b"\r", b"&#13;") + b"\n"
