public class Instruction {
    private final int opcode;
    private final int fieldB;
    private final int fieldC;

    public Instruction(int opcode, int fieldB, int fieldC) {
        this.opcode = opcode;
        this.fieldB = fieldB;
        this.fieldC = fieldC;
    }

    @Override
    public String toString() {
        return "A=" + opcode + ", B=" + fieldB + ", C=" + fieldC;
    }
}
