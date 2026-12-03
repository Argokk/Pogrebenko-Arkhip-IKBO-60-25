import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class VirtualMachine {
    private static final int FIRST_ADDRESS = 0;
    private static final int NO_LEFTOVER_BYTES = 0;
    private final int[] registers = new int[1 << Instruction.REGISTER_BITS];
    private final int[] memory = new int[1 << Instruction.ADDRESS_BITS];

    public void run(byte[] machineCode) {
        int step = Instruction.BYTES_PER_COMMAND;
        if (machineCode.length % step != NO_LEFTOVER_BYTES) {
            throw new IllegalArgumentException("Длина бинарного файла должна быть кратна " + step);
        }
        MachineCodeDecoder decoder = new MachineCodeDecoder();
        for (int position = 0; position < machineCode.length; position += step) {
            execute(decoder.decode(machineCode, position));
        }
    }

    private void execute(Instruction instruction) {
        int fieldB = instruction.getFieldB();
        int fieldC = instruction.getFieldC();
        switch (instruction.getOpcode()) {
            case Instruction.LOAD:
                registers[fieldC] = fieldB;
                break;
            case Instruction.READ:
                registers[fieldB] = memory[fieldC];
                break;
            case Instruction.WRITE:
                writeMemory(registers[fieldB], registers[fieldC]);
                break;
            case Instruction.BSWAP:
                swapBytesToMemory(fieldB, fieldC);
                break;
            default:
                throw new IllegalArgumentException("Неизвестный код команды: " + instruction.getOpcode());
        }
    }

    private void swapBytesToMemory(int sourceRegister, int address) {
        int value = registers[sourceRegister];
        int swappedValue = Integer.reverseBytes(value);
        writeMemory(address, swappedValue);
    }

    private void writeMemory(int address, int value) {
        checkAddress(address);
        memory[address] = value;
    }

    public void writeDump(Path path, int firstAddress, int lastAddress) throws IOException {
        checkAddress(firstAddress);
        checkAddress(lastAddress);
        if (lastAddress < firstAddress) {
            throw new IllegalArgumentException("Начальный адрес больше конечного");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("address,value");
            writer.newLine();
            for (int address = firstAddress; address <= lastAddress; address++) {
                writer.write(address + "," + memory[address]);
                writer.newLine();
            }
        }
    }

    private void checkAddress(int address) {
        if (address < FIRST_ADDRESS || address >= memory.length) {
            throw new IllegalArgumentException("Адрес вне памяти данных: " + address);
        }
    }
}
