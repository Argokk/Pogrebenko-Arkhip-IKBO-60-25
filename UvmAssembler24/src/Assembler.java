import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Assembler {
    private static final int LOAD = 40;
    private static final int READ = 21;
    private static final int WRITE = 19;
    private static final int BSWAP = 32;

    private static final int MIN_FIELD_VALUE = 0;
    private static final int REGISTER_BITS = 3;
    private static final int ADDRESS_BITS = 23;
    private static final int CONSTANT_BITS = 30;
    private static final int MAX_REGISTER = (1 << REGISTER_BITS) - 1;
    private static final int MAX_ADDRESS = (1 << ADDRESS_BITS) - 1;
    private static final int MAX_CONSTANT = (1 << CONSTANT_BITS) - 1;
    private static final int EXPECTED_FIELDS = 3;

    public List<Instruction> assemble(String source) {
        List<Map<String, String>> commands = new ProgramJsonReader(source).read();
        List<Instruction> program = new ArrayList<>();

        for (Map<String, String> command : commands) {
            try {
                program.add(translate(command));
            } catch (IllegalArgumentException e) {
                int commandNumber = program.size() + 1;
                throw new IllegalArgumentException("Команда " + commandNumber + ": " + e.getMessage(), e);
            }
        }
        return program;
    }

    private Instruction translate(Map<String, String> command) {
        String operation = command.get("op");
        if (operation == null || command.size() != EXPECTED_FIELDS) {
            throw new IllegalArgumentException("Ожидаются op и два поля с операндами");
        }

        switch (operation) {
            case "\"load\"":
                return new Instruction(LOAD, number(command, "value", MAX_CONSTANT),
                        number(command, "register", MAX_REGISTER));
            case "\"read\"":
                return new Instruction(READ, number(command, "register", MAX_REGISTER),
                        number(command, "address", MAX_ADDRESS));
            case "\"write\"":
                return new Instruction(WRITE, number(command, "addressRegister", MAX_REGISTER),
                        number(command, "sourceRegister", MAX_REGISTER));
            case "\"bswap\"":
                return new Instruction(BSWAP, number(command, "register", MAX_REGISTER),
                        number(command, "address", MAX_ADDRESS));
            default:
                throw new IllegalArgumentException("Неизвестная операция " + operation);
        }
    }

    private int number(Map<String, String> command, String key, int max) {
        String value = command.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Отсутствует поле " + key);
        }
        int result;
        try {
            result = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле " + key + " должно быть целым числом в диапазоне 0.." + max);
        }
        if (result < MIN_FIELD_VALUE || result > max) {
            throw new IllegalArgumentException("Поле " + key + " вне диапазона 0.." + max);
        }
        return result;
    }
}
