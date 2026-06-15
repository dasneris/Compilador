package mini;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class VirtualMachine {

    private final int[] stack = new int[1024];
    private int sp = 0;
    private final Map<String, Integer> vars = new HashMap<>();
    private final Scanner in = new Scanner(System.in);

    public void run(List<Instruction> program) {
        int pc = 0;
        while (pc < program.size()) {
            Instruction ins = program.get(pc);
            switch (ins.op) {
                case PUSH:
                    push(ins.intOperand);
                    pc++;
                    break;
                case LOAD:
                    push(vars.getOrDefault(ins.strOperand, 0));
                    pc++;
                    break;
                case STORE:
                    vars.put(ins.strOperand, pop());
                    pc++;
                    break;
                case ADD:
                    binary((a, b) -> a + b);
                    pc++;
                    break;
                case SUB:
                    binary((a, b) -> a - b);
                    pc++;
                    break;
                case MUL:
                    binary((a, b) -> a * b);
                    pc++;
                    break;
                case DIV:
                    binary((a, b) -> a / b);
                    pc++;
                    break;
                case NEG:
                    push(-pop());
                    pc++;
                    break;
                case NOT:
                    push(pop() == 0 ? 1 : 0);
                    pc++;
                    break;
                case LT:
                    binary((a, b) -> a < b ? 1 : 0);
                    pc++;
                    break;
                case GT:
                    binary((a, b) -> a > b ? 1 : 0);
                    pc++;
                    break;
                case EQ:
                    binary((a, b) -> a == b ? 1 : 0);
                    pc++;
                    break;
                case NE:
                    binary((a, b) -> a != b ? 1 : 0);
                    pc++;
                    break;
                case PRINT:
                    System.out.println(pop());
                    pc++;
                    break;
                case READ:
                    vars.put(ins.strOperand, in.nextInt());
                    pc++;
                    break;
                case JMP:
                    pc = ins.intOperand;
                    break;
                case JMPF:
                    pc = pop() == 0 ? ins.intOperand : pc + 1;
                    break;
                case HALT:
                    return;
            }
        }
    }

    private void push(int value) {
        stack[sp++] = value;
    }

    private int pop() {
        return stack[--sp];
    }

    private void binary(IntOp f) {
        int b = pop();
        int a = pop();
        push(f.apply(a, b));
    }

    private interface IntOp {
        int apply(int a, int b);
    }
}