import java.util.List;
import java.util.StringJoiner;

public class MachineCodeEncoder {
    private static final int BYTES_PER_COMMAND = 5;
    private static final int FIELD_B_SHIFT = 6;
    private static final int LOAD_FIELD_C_SHIFT = 36;
    private static final int OTHER_FIELD_C_SHIFT = 9;

    public byte[] encode(List<Instruction> program) {
        byte[] result = new byte[program.size() * BYTES_PER_COMMAND];
        int position = 0;
        for (Instruction instruction : program) {
            long bits = packFields(instruction);
            for (int byteIndex = 0; byteIndex < BYTES_PER_COMMAND; byteIndex++) {
                result[position] = (byte) bits;
                position++;
                bits >>>= Byte.SIZE;
            }
        }
        return result;
    }

    private long packFields(Instruction instruction) {
        int fieldCShift = OTHER_FIELD_C_SHIFT;
        if (instruction.getOpcode() == Assembler.LOAD) {
            fieldCShift = LOAD_FIELD_C_SHIFT;
        }

        long opcode = instruction.getOpcode();
        long fieldB = (long) instruction.getFieldB() << FIELD_B_SHIFT;
        long fieldC = (long) instruction.getFieldC() << fieldCShift;
        return opcode | fieldB | fieldC;
    }

    public void printBytes(byte[] machineCode) {
        for (int start = 0; start < machineCode.length; start += BYTES_PER_COMMAND) {
            StringJoiner line = new StringJoiner(", ");
            for (int index = start; index < start + BYTES_PER_COMMAND; index++) {
                int value = Byte.toUnsignedInt(machineCode[index]);
                line.add(String.format("0x%02X", value));
            }
            System.out.println(line);
        }
    }
}
