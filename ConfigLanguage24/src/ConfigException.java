import org.antlr.v4.runtime.Token;

final class ConfigException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    ConfigException(String message) {
        super(message);
    }

    static ConfigException at(Token token, String message) {
        return new ConfigException(location(token.getLine(), token.getCharPositionInLine()) + ". " + message);
    }

    static String location(int line, int column) {
        return "строка " + line + ", столбец " + (column + 1);
    }
}
