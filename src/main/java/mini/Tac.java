package mini;

public class Tac {

    public final String op;
    public final String arg1;
    public final String arg2;
    public final String result;

    public Tac(String op, String arg1, String arg2, String result) {
        this.op = op;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.result = result;
    }

    @Override
    public String toString() {
        switch (op) {
            case "label":
                return result + ":";
            case "goto":
                return "goto " + result;
            case "iffalse":
                return "iffalse " + arg1 + " goto " + result;
            case "assign":
                return result + " = " + arg1;
            case "print":
                return "print " + arg1;
            case "read":
                return "read " + result;
            case "neg":
                return result + " = -" + arg1;
            case "not":
                return result + " = !" + arg1;
            default:
                return result + " = " + arg1 + " " + op + " " + arg2;
        }
    }
}