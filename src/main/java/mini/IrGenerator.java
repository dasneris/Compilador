package mini;

import java.util.ArrayList;
import java.util.List;

public class IrGenerator extends MiniBaseVisitor<String> {

    private final List<Tac> code = new ArrayList<>();
    private int tempCount = 0;
    private int labelCount = 0;

    public List<Tac> generate(MiniParser.ProgramContext ctx) {
        visit(ctx);
        return code;
    }

    private String newTemp() {
        return "t" + (tempCount++);
    }

    private String newLabel() {
        return "L" + (labelCount++);
    }

    private void emit(String op, String a1, String a2, String res) {
        code.add(new Tac(op, a1, a2, res));
    }

    @Override
    public String visitDeclaration(MiniParser.DeclarationContext ctx) {
        if (ctx.expr() != null) {
            String value = visit(ctx.expr());
            emit("assign", value, null, ctx.ID().getText());
        }
        return null;
    }

    @Override
    public String visitAssignment(MiniParser.AssignmentContext ctx) {
        String value = visit(ctx.expr());
        emit("assign", value, null, ctx.ID().getText());
        return null;
    }

    @Override
    public String visitPrintStmt(MiniParser.PrintStmtContext ctx) {
        String value = visit(ctx.expr());
        emit("print", value, null, null);
        return null;
    }

    @Override
    public String visitReadStmt(MiniParser.ReadStmtContext ctx) {
        emit("read", null, null, ctx.ID().getText());
        return null;
    }

    @Override
    public String visitIfStmt(MiniParser.IfStmtContext ctx) {
        String cond = visit(ctx.expr());
        String elseLabel = newLabel();
        emit("iffalse", cond, null, elseLabel);
        visit(ctx.block(0));
        if (ctx.block().size() > 1) {
            String endLabel = newLabel();
            emit("goto", null, null, endLabel);
            emit("label", null, null, elseLabel);
            visit(ctx.block(1));
            emit("label", null, null, endLabel);
        } else {
            emit("label", null, null, elseLabel);
        }
        return null;
    }

    @Override
    public String visitWhileStmt(MiniParser.WhileStmtContext ctx) {
        String startLabel = newLabel();
        String endLabel = newLabel();
        emit("label", null, null, startLabel);
        String cond = visit(ctx.expr());
        emit("iffalse", cond, null, endLabel);
        visit(ctx.block());
        emit("goto", null, null, startLabel);
        emit("label", null, null, endLabel);
        return null;
    }

    @Override
    public String visitParens(MiniParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public String visitNegate(MiniParser.NegateContext ctx) {
        String v = visit(ctx.expr());
        String t = newTemp();
        emit("neg", v, null, t);
        return t;
    }

    @Override
    public String visitNot(MiniParser.NotContext ctx) {
        String v = visit(ctx.expr());
        String t = newTemp();
        emit("not", v, null, t);
        return t;
    }

    @Override
    public String visitMulDiv(MiniParser.MulDivContext ctx) {
        return binary(ctx.op.getText(), ctx.expr(0), ctx.expr(1));
    }

    @Override
    public String visitAddSub(MiniParser.AddSubContext ctx) {
        return binary(ctx.op.getText(), ctx.expr(0), ctx.expr(1));
    }

    @Override
    public String visitCompare(MiniParser.CompareContext ctx) {
        return binary(ctx.op.getText(), ctx.expr(0), ctx.expr(1));
    }

    private String binary(String op, MiniParser.ExprContext a, MiniParser.ExprContext b) {
        String left = visit(a);
        String right = visit(b);
        String t = newTemp();
        emit(op, left, right, t);
        return t;
    }

    @Override
    public String visitIntLit(MiniParser.IntLitContext ctx) {
        return ctx.getText();
    }

    @Override
    public String visitBoolLit(MiniParser.BoolLitContext ctx) {
        return ctx.getText().equals("true") ? "1" : "0";
    }

    @Override
    public String visitVar(MiniParser.VarContext ctx) {
        return ctx.ID().getText();
    }
}