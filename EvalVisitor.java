import java.util.HashMap;
import java.util.Map;

public class EvalVisitor extends CalcBaseVisitor<Double> {
    Map<String, Double> memory = new HashMap<>();
    boolean useDegrees = true; // activar/desactivar grados

    @Override
    public Double visitAssign(CalcParser.AssignContext ctx) {
        String id = ctx.ID().getText();
        double value = visit(ctx.expr());
        memory.put(id, value);
        return value; // NO imprimimos aquí
    }

    @Override
    public Double visitPrintExpr(CalcParser.PrintExprContext ctx) {
        Double value = visit(ctx.expr());
        System.out.println(value.intValue() == value ? value.intValue() : value); 
        return 0.0;
    }

    @Override
    public Double visitInt(CalcParser.IntContext ctx) {
        return Double.valueOf(ctx.INT().getText());
    }

    @Override
    public Double visitId(CalcParser.IdContext ctx) {
        String id = ctx.ID().getText();
        if (memory.containsKey(id)) return memory.get(id);
        return 0.0;
    }

    @Override
    public Double visitParens(CalcParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Double visitMulDiv(CalcParser.MulDivContext ctx) {
        double left = visit(ctx.expr(0));
        double right = visit(ctx.expr(1));
        if (ctx.op.getText().equals("*")) return left * right;
        return left / right;
    }

    @Override
    public Double visitAddSub(CalcParser.AddSubContext ctx) {
        double left = visit(ctx.expr(0));
        double right = visit(ctx.expr(1));
        if (ctx.op.getText().equals("+")) return left + right;
        return left - right;
    }

    @Override
    public Double visitFunction(CalcParser.FunctionContext ctx) {
        String func = ctx.func.getText();
        double arg = visit(ctx.expr());

        if (useDegrees) {
            // pasar a radianes si está activado
            arg = Math.toRadians(arg);
        }

        switch (func) {
            case "sin": return Math.sin(arg);
            case "cos": return Math.cos(arg);
            case "tan": return Math.tan(arg);
            case "sqrt": return Math.sqrt(arg);
            case "ln": return Math.log(arg);
            case "log": return Math.log10(arg);
            default: throw new RuntimeException("Función no soportada: " + func);
        }
    }

    @Override
    public Double visitFactorial(CalcParser.FactorialContext ctx) {
        int n = visit(ctx.expr()).intValue();
        return (double) factorial(n);
    }

    private long factorial(int n) {
        if (n < 0) throw new RuntimeException("Factorial de número negativo no está definido");
        long result = 1;
        for (int i = 2; i <= n; i++) result *= i;
        return result;
    }
}
