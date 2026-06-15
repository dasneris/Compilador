package mini;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BytecodeGenerator {

    private final List<Instruction> program = new ArrayList<>();
    private final Map<String, Integer> labelAddr = new HashMap<>();

    public List<Instruction> generate(List<Tac> tac) {
        // primeira passada: descobre o endereco de cada label
        int addr = 0;
        for (Tac t : tac) {
            if (t.op.equals("label")) {
                labelAddr.put(t.result, addr);
            } else {
                addr += sizeOf(t);
            }
        }

        // segunda passada: emite o bytecode de verdade
        for (Tac t : tac) {
            translate(t);
        }
        program.add(new Instruction(OpCode.HALT));
        return program;
    }

    // todo TAC vira no maximo um bloco de tamanho fixo, calculado aqui
    private int sizeOf(Tac t) {
        switch (t.op) {
            case "assign":
                return loadSize(t.arg1) + 1;
            case "print":
                return loadSize(t.arg1) + 1;
            case "read":
                return 1;
            case "goto":
                return 1;
            case "iffalse":
                return loadSize(t.arg1) + 1;
            case "neg":
            case "not":
                return loadSize(t.arg1) + 1 + 1;
            default:
                return loadSize(t.arg1) + loadSize(t.arg2) + 1 + 1;
        }
    }

    private int loadSize(String operand) {
        return 1;
    }

    private void translate(Tac t) {
        switch (t.op) {
            case "label":
                return;
            case "assign":
                load(t.arg1);
                program.add(new Instruction(OpCode.STORE, t.result));
                return;
            case "print":
                load(t.arg1);
                program.add(new Instruction(OpCode.PRINT));
                return;
            case "read":
                program.add(new Instruction(OpCode.READ, t.result));
                return;
            case "goto":
                program.add(new Instruction(OpCode.JMP, labelAddr.get(t.result)));
                return;
            case "iffalse":
                load(t.arg1);
                program.add(new Instruction(OpCode.JMPF, labelAddr.get(t.result)));
                return;
            case "neg":
                load(t.arg1);
                program.add(new Instruction(OpCode.NEG));
                program.add(new Instruction(OpCode.STORE, t.result));
                return;
            case "not":
                load(t.arg1);
                program.add(new Instruction(OpCode.NOT));
                program.add(new Instruction(OpCode.STORE, t.result));
                return;
            default:
                load(t.arg1);
                load(t.arg2);
                program.add(new Instruction(arithOp(t.op)));
                program.add(new Instruction(OpCode.STORE, t.result));
        }
    }

    private void load(String operand) {
        if (operand.matches("-?\\d+")) {
            program.add(new Instruction(OpCode.PUSH, Integer.parseInt(operand)));
        } else {
            program.add(new Instruction(OpCode.LOAD, operand));
        }
    }

    private OpCode arithOp(String op) {
        switch (op) {
            case "+": return OpCode.ADD;
            case "-": return OpCode.SUB;
            case "*": return OpCode.MUL;
            case "/": return OpCode.DIV;
            case "<": return OpCode.LT;
            case ">": return OpCode.GT;
            case "==": return OpCode.EQ;
            case "!=": return OpCode.NE;
            default:
                throw new RuntimeException("operador desconhecido: " + op);
        }
    }
}