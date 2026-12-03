import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final int EXPECTED_ARGUMENTS = 3;
    private static final int ERROR_EXIT_CODE = 1;

    public static void main(String[] args) {
        if (args.length != EXPECTED_ARGUMENTS) {
            System.err.println("Запуск: sh run.sh <source.json> <output.bin> <true|false>");
            System.exit(ERROR_EXIT_CODE);
            return;
        }

        try {
            Path sourcePath = Path.of(args[0]);
            Path outputPath = Path.of(args[1]);
            boolean testMode = readTestMode(args[2]);
            List<Instruction> program = new Assembler().assemble(Files.readString(sourcePath));
            writeResult(program, outputPath, testMode);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(ERROR_EXIT_CODE);
        }
    }

    private static boolean readTestMode(String value) {
        if (!"true".equals(value) && !"false".equals(value)) {
            throw new IllegalArgumentException("Для режима тестирования укажи true или false");
        }
        return Boolean.parseBoolean(value);
    }

    private static void writeResult(List<Instruction> program, Path outputPath, boolean testMode)
            throws IOException {
        MachineCodeEncoder encoder = new MachineCodeEncoder();
        byte[] machineCode = encoder.encode(program);
        Files.write(outputPath, machineCode);

        System.out.println("Число ассемблированных команд: " + program.size());
        if (testMode) {
            encoder.printBytes(machineCode);
        }
    }
}
