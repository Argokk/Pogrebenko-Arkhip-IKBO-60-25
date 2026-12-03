public class Instruction {
    static final int LOAD = 40;
    static final int READ = 21;
    static final int WRITE = 19;
    static final int BSWAP = 32;

    static final int BYTES_PER_COMMAND = 5;
    static final int OPCODE_BITS = 6;
    static final int REGISTER_BITS = 3;
    static final int ADDRESS_BITS = 23;
    static final int CONSTANT_BITS = 30;
    static final int LOAD_FIELD_C_SHIFT = OPCODE_BITS + CONSTANT_BITS;
    static final int OTHER_FIELD_C_SHIFT = OPCODE_BITS + REGISTER_BITS;

    private final int opcode;
    private final int fieldB;
    private final int fieldC;

    public Instruction(int opcode, int fieldB, int fieldC) {
        this.opcode = opcode;
        this.fieldB = fieldB;
        this.fieldC = fieldC;
    }

    public int getOpcode() {
        return opcode;
    }

    public int getFieldB() {
        return fieldB;
    }

    public int getFieldC() {
        return fieldC;
    }

    @Override
    public String toString() {
        return "A=" + opcode + ", B=" + fieldB + ", C=" + fieldC;
    }
}
