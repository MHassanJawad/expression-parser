package expressivo;

import java.util.Map;

public class Commands {

    public static String differentiate(String expression, String variable) {
        try {
            Expression expr = Expression.parse(expression);
            Expression derivative = expr.differentiate(variable);
            return derivative.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid expression or variable", e);
        }
    }

    public static String simplify(String expression, Map<String,Double> environment) {
        try {
            Expression expr = Expression.parse(expression);
            Expression simplified = expr.simplify(environment);
            return simplified.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid expression", e);
        }
    }
}
