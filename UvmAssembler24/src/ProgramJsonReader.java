import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProgramJsonReader {
    private static final Pattern NAME = Pattern.compile("\"[a-zA-Z]+\"");
    private static final Pattern INTEGER = Pattern.compile("-?(0|[1-9][0-9]*)");
    private static final String JSON_WHITESPACE = " \t\r\n";

    private final String source;
    private int position;

    public ProgramJsonReader(String source) {
        this.source = source;
    }

    public List<Map<String, String>> read() {
        List<Map<String, String>> commands = new ArrayList<>();
        expect('[');
        if (!take(']')) {
            do {
                commands.add(readCommand());
            } while (take(','));
            expect(']');
        }
        skipWhitespace();
        if (position != source.length()) {
            throw error("Лишний текст после массива");
        }
        return commands;
    }

    private Map<String, String> readCommand() {
        Map<String, String> fields = new HashMap<>();
        expect('{');
        if (!take('}')) {
            do {
                String name = token(NAME, "Ожидается имя поля в кавычках");
                String key = name.substring(1, name.length() - 1);
                expect(':');
                String value = readValue();
                if (fields.putIfAbsent(key, value) != null) {
                    throw error("Повторяется поле " + key);
                }
            } while (take(','));
            expect('}');
        }
        return fields;
    }

    private String readValue() {
        skipWhitespace();
        if (position < source.length() && source.charAt(position) == '"') {
            return token(NAME, "Ожидается имя операции в кавычках");
        }
        return token(INTEGER, "Ожидается целое число");
    }

    private String token(Pattern pattern, String message) {
        skipWhitespace();
        Matcher matcher = pattern.matcher(source).region(position, source.length());
        if (!matcher.lookingAt()) {
            throw error(message);
        }
        position = matcher.end();
        return matcher.group();
    }

    private void expect(char symbol) {
        if (!take(symbol)) {
            throw error("Ожидается символ " + symbol);
        }
    }

    private boolean take(char symbol) {
        skipWhitespace();
        if (position < source.length() && source.charAt(position) == symbol) {
            position++;
            return true;
        }
        return false;
    }

    private void skipWhitespace() {
        while (position < source.length() && JSON_WHITESPACE.contains(String.valueOf(source.charAt(position)))) {
            position++;
        }
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException("JSON, символ " + (position + 1) + ": " + message);
    }
}
