grammar ConfigLanguage;

document: statement* EOF;
statement: declaration | value;
declaration: CONST name '=' value;

value
    : HEX_NUMBER  # HexNumber
    | STRING      # Text
    | array       # ArrayValue
    | expression  # ComputedValue
    ;

array: '#(' (value (',' value)*)? ')';

expression
    : '{' '+' operand operand '}'                # Addition
    | '{' '-' operand operand '}'                # Subtraction
    | '{' ORD (operand | '(' operand ')') '}'    # CharacterCode
    ;

operand
    : value           # LiteralOperand
    | DECIMAL_NUMBER  # DecimalNumber
    | name            # Reference
    ;

name: NAME | CONST | ORD;

CONST: 'const';
ORD: 'ord';
NAME: [a-zA-Z_] [a-zA-Z_0-9]*;
HEX_NUMBER: '0' [xX] [0-9a-fA-F]+;
DECIMAL_NUMBER: [0-9]+;
INVALID_NUMBER: [0-9] [a-zA-Z_0-9]*;
STRING: '[[' .*? ']]';
COMMENT: '"' ~[\r\n]* -> skip;
SPACE: [ \t\r\n\f]+ -> skip;
