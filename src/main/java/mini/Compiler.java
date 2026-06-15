package mini;

import java.util.List;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

public class Compiler {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("uso: java mini.Compiler <arquivo.mini> [--tokens] [--tac] [--bytecode]");
            return;
        }

        CharStream input = CharStreams.fromFileName(args[0]);
        MiniLexer lexer = new MiniLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        if (hasFlag(args, "--tokens")) {
            tokens.fill();
            for (Token tk : tokens.getTokens()) {
                if (tk.getType() != Token.EOF) {
                    System.out.println(MiniLexer.VOCABULARY.getDisplayName(tk.getType()) + " '" + tk.getText() + "'");
                }
            }
        }

        MiniParser parser = new MiniParser(tokens);
        MiniParser.ProgramContext tree = parser.program();
        if (parser.getNumberOfSyntaxErrors() > 0) {
            System.err.println("erro sintatico, compilacao abortada");
            return;
        }

        SemanticAnalyzer semantic = new SemanticAnalyzer();
        try {
            semantic.visit(tree);
        } catch (RuntimeException e) {
            System.err.println("erro semantico: " + e.getMessage());
            return;
        }

        List<Tac> ir = new IrGenerator().generate(tree);
        if (hasFlag(args, "--tac")) {
            System.out.println("--- TAC ---");
            for (Tac t : ir) {
                System.out.println(t);
            }
        }

        List<Instruction> bytecode = new BytecodeGenerator().generate(ir);
        if (hasFlag(args, "--bytecode")) {
            System.out.println("--- BYTECODE ---");
            int addr = 0;
            for (Instruction ins : bytecode) {
                System.out.println(addr++ + ": " + ins);
            }
        }

        if (!hasFlag(args, "--tokens") && !hasFlag(args, "--tac") && !hasFlag(args, "--bytecode")) {
            new VirtualMachine().run(bytecode);
        }
    }

    private static boolean hasFlag(String[] args, String flag) {
        for (String a : args) {
            if (a.equals(flag)) {
                return true;
            }
        }
        return false;
    }
}