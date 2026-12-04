import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.antlr.v4.runtime.Token;

final class Evaluator extends ConfigLanguageBaseVisitor<Object> {
    private static final int PREFIX_LENGTH = 2;
    private static final int DELIMITER_LENGTH = 2;
    private static final int HEX_BASE = 16;
    private static final int FIRST_OPERAND = 0;
    private static final int SECOND_OPERAND = 1;
    private static final int SINGLE_CHARACTER = 1;
    private static final Pattern FORBIDDEN_XML_CHARACTER =
            Pattern.compile("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\uD800-\\uDFFF\\uFFFE\\uFFFF]");

    private final Map<String, Object> constants = new HashMap<>();

    @Override
    public Object visitDeclaration(ConfigLanguageParser.DeclarationContext context) {
        Token name = context.name().getStart();
        if (constants.containsKey(name.getText())) {
            throw ConfigException.at(name, "Константа «" + name.getText() + "» уже объявлена.");
        }
        Object value = visit(context.value());
        constants.put(name.getText(), value);
        return value;
    }

    @Override
    public Object visitReference(ConfigLanguageParser.ReferenceContext context) {
        Token name = context.name().getStart();
        Object value = constants.get(name.getText());
        if (value == null) {
            throw ConfigException.at(name, "Неизвестная константа «" + name.getText() + "».");
        }
        return value;
    }

    @Override
    public BigInteger visitHexNumber(ConfigLanguageParser.HexNumberContext context) {
        return new BigInteger(context.getText().substring(PREFIX_LENGTH), HEX_BASE);
    }

    @Override
    public BigInteger visitDecimalNumber(ConfigLanguageParser.DecimalNumberContext context) {
        return new BigInteger(context.getText());
    }

    @Override
    public String visitText(ConfigLanguageParser.TextContext context) {
        String token = context.getText();
        String value = token.substring(DELIMITER_LENGTH, token.length() - DELIMITER_LENGTH);
        if (FORBIDDEN_XML_CHARACTER.matcher(value).find()) {
            throw ConfigException.at(context.getStart(), "В строке есть недопустимый для XML символ.");
        }
        return value;
    }

    @Override
    public List<Object> visitArray(ConfigLanguageParser.ArrayContext context) {
        List<Object> values = new ArrayList<>();
        for (var item : context.value()) {
            values.add(visit(item));
        }
        return values;
    }

    @Override
    public BigInteger visitAddition(ConfigLanguageParser.AdditionContext context) {
        BigInteger left = number(visit(context.operand(FIRST_OPERAND)), context.getStart());
        BigInteger right = number(visit(context.operand(SECOND_OPERAND)), context.getStart());
        return left.add(right);
    }

    @Override
    public BigInteger visitSubtraction(ConfigLanguageParser.SubtractionContext context) {
        BigInteger left = number(visit(context.operand(FIRST_OPERAND)), context.getStart());
        BigInteger right = number(visit(context.operand(SECOND_OPERAND)), context.getStart());
        return left.subtract(right);
    }

    @Override
    public BigInteger visitCharacterCode(ConfigLanguageParser.CharacterCodeContext context) {
        Object value = visit(context.operand());
        if (!(value instanceof String text) || text.codePointCount(0, text.length()) != SINGLE_CHARACTER) {
            throw ConfigException.at(context.getStart(), "ord ожидает строку из одного символа.");
        }
        return BigInteger.valueOf(text.codePointAt(0));
    }

    private BigInteger number(Object value, Token position) {
        if (value instanceof BigInteger number) {
            return number;
        }
        throw ConfigException.at(position, "Операции + и - требуют два числа.");
    }
}
