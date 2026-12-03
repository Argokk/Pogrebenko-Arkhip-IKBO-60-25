public class MachineCodeDecoder {
    public Instruction decode(byte[] machineCode, int start) {
        long bits = 0;
        for (int index = 0; index < Instruction.BYTES_PER_COMMAND; index++) {
            long value = Byte.toUnsignedInt(machineCode[start + index]);
            bits |= value << (index * Byte.SIZE);
        }

        int opcode = readField(bits, 0, Instruction.OPCODE_BITS);
        if (opcode == Instruction.LOAD) {
            int constant = readField(bits, Instruction.OPCODE_BITS, Instruction.CONSTANT_BITS);
            int register = readField(bits, Instruction.LOAD_FIELD_C_SHIFT, Instruction.REGISTER_BITS);
            return new Instruction(opcode, constant, register);
        }

        int fieldB = readField(bits, Instruction.OPCODE_BITS, Instruction.REGISTER_BITS);
        int fieldCWidth = Instruction.ADDRESS_BITS;
        if (opcode == Instruction.WRITE) {
            fieldCWidth = Instruction.REGISTER_BITS;
        }
        int fieldC = readField(bits, Instruction.OTHER_FIELD_C_SHIFT, fieldCWidth);
        return new Instruction(opcode, fieldB, fieldC);
    }

    private int readField(long bits, int shift, int width) {
        long mask = (1L << width) - 1;
        return (int) ((bits >>> shift) & mask);
    }
}
