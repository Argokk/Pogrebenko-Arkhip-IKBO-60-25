import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class InterpreterMain {
    private static final int EXPECTED_ARGUMENTS = 3;
    private static final int RANGE_PARTS = 2;
    private static final int ERROR_EXIT_CODE = 1;

    public static void main(String[] args) {
        if (args.length != EXPECTED_ARGUMENTS) {
            System.err.println("Запуск: sh interpret.sh <program.bin> <dump.csv> <от:до>");
            System.exit(ERROR_EXIT_CODE);
            return;
        }

        try {
            Path binaryPath = Path.of(args[0]);
            Path dumpPath = Path.of(args[1]);
            int[] range = readRange(args[2]);
            VirtualMachine vm = new VirtualMachine();
            vm.run(Files.readAllBytes(binaryPath));
            vm.writeDump(dumpPath, range[0], range[1]);
            System.out.println("Дамп памяти записан: " + dumpPath);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(ERROR_EXIT_CODE);
        }
    }

    private static int[] readRange(String argument) {
        String[] parts = argument.split(":", -1);
        if (parts.length != RANGE_PARTS) {
            throw new IllegalArgumentException("Диапазон надо задать как от:до, например 600:602");
        }
        try {
            return new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Адреса в диапазоне должны быть целыми числами", e);
        }
    }
}
