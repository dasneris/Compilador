package mini;

public class Instruction {

    public final OpCode op;
    public final int intOperand;
    public final String strOperand;

    public Instruction(OpCode op) {
        this(op, 0, null);
    }

    public Instruction(OpCode op, int intOperand) {
        this(op, intOperand, null);
    }

    public Instruction(OpCode op, String strOperand) {
        this(op, 0, strOperand);
    }

    public Instruction(OpCode op, int intOperand, String strOperand) {
        this.op = op;
        this.intOperand = intOperand;
        this.strOperand = strOperand;
    }

    @Override
    public String toString() {
        if (strOperand != null) {
            return op + " " + strOperand;
        }
        if (op == OpCode.PUSH || op == OpCode.JMP || op == OpCode.JMPF) {
            return op + " " + intOperand;
        }
        return op.toString();
    }
}