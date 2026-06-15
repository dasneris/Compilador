package mini;

import java.util.HashMap;
import java.util.Map;

public class SemanticAnalyzer extends MiniBaseVisitor<String> {

    private final Map<String, String> symbols = new HashMap<>();

    public Map<String, String> getSymbols() {
        return symbols;
    }

    @Override
    public String visitDeclaration(MiniParser.DeclarationContext ctx) {
        String name = ctx.ID().getText();
        if (symbols.containsKey(name)) {
            throw new RuntimeException("variavel ja declarada: " + name);
        }
        String declared = ctx.type().getText();
        symbols.put(name, declared);
        if (ctx.expr() != null) {
            String got = visit(ctx.expr());
            checkSame(declared, got, name);
        }
        return null;
    }

    @Override
    public String visitAssignment(MiniParser.AssignmentContext ctx) {
        String name = ctx.ID().getText();
        String declared = symbols.get(name);
        if (declared == null) {
            throw new RuntimeException("variavel nao declarada: " + name);
        }
        String got = visit(ctx.expr());
        checkSame(declared, got, name);
        return null;
    }

    @Override
    public String visitReadStmt(MiniParser.ReadStmtContext ctx) {
        String name = ctx.ID().getText();
        if (!symbols.containsKey(name)) {
            throw new RuntimeException("variavel nao declarada: " + name);
        }
        return null;
    }

    @Override
    public String visitIfStmt(MiniParser.IfStmtContext ctx) {
        requireBool(visit(ctx.expr()), "if");
        visit(ctx.block(0));
        if (ctx.block().size() > 1) {
            visit(ctx.block(1));
        }
        return null;
    }

    @Override
    public String visitWhileStmt(MiniParser.WhileStmtContext ctx) {
        requireBool(visit(ctx.expr()), "while");
        visit(ctx.block());
        return null;
    }

    @Override
    public String visitParens(MiniParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public String visitNegate(MiniParser.NegateContext ctx) {
        requireInt(visit(ctx.expr()), "-");
        return "int";
    }

    @Override
    public String visitNot(MiniParser.NotContext ctx) {
        requireBool(visit(ctx.expr()), "!");
        return "bool";
    }

    @Override
    public String visitMulDiv(MiniParser.MulDivContext ctx) {
        requireInt(visit(ctx.expr(0)), ctx.op.getText());
        requireInt(visit(ctx.expr(1)), ctx.op.getText());
        return "int";
    }

    @Override
    public String visitAddSub(MiniParser.AddSubContext ctx) {
        requireInt(visit(ctx.expr(0)), ctx.op.getText());
        requireInt(visit(ctx.expr(1)), ctx.op.getText());
        return "int";
    }

    @Override
    public String visitCompare(MiniParser.CompareContext ctx) {
        String left = visit(ctx.expr(0));
        String right = visit(ctx.expr(1));
        checkSame(left, right, ctx.op.getText());
        return "bool";
    }

    @Override
    public String visitIntLit(MiniParser.IntLitContext ctx) {
        return "int";
    }

    @Override
    public String visitBoolLit(MiniParser.BoolLitContext ctx) {
        return "bool";
    }

    @Override
    public String visitVar(MiniParser.VarContext ctx) {
        String name = ctx.ID().getText();
        String t = symbols.get(name);
        if (t == null) {
            throw new RuntimeException("variavel nao declarada: " + name);
        }
        return t;
    }

    private void checkSame(String expected, String got, String where) {
        if (!expected.equals(got)) {
            throw new RuntimeException("tipo incompativel em '" + where + "': esperava " + expected + ", veio " + got);
        }
    }

    private void requireInt(String t, String op) {
        if (!"int".equals(t)) {
            throw new RuntimeException("operador '" + op + "' espera int");
        }
    }

    private void requireBool(String t, String op) {
        if (!"bool".equals(t)) {
            throw new RuntimeException("condicao de '" + op + "' precisa ser bool");
        }
    }
}