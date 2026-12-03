import java.util.List;
import java.util.StringJoiner;

public class MachineCodeEncoder {
    private static final int BYTES_PER_COMMAND = Instruction.BYTES_PER_COMMAND;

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
        int fieldCShift = Instruction.OTHER_FIELD_C_SHIFT;
        if (instruction.getOpcode() == Instruction.LOAD) {
            fieldCShift = Instruction.LOAD_FIELD_C_SHIFT;
        }

        long opcode = instruction.getOpcode();
        long fieldB = (long) instruction.getFieldB() << Instruction.OPCODE_BITS;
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
