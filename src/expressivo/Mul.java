package expressivo;

import java.util.Map;
import java.util.Objects;

/**
 * Immutable multiplication expression.
 */
final class Mul implements Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Create a product expression.
     *
     * @param left  left operand
     * @param right right operand
     */
    Mul(Expression left, Expression right) {
        this.left = Objects.requireNonNull(left, "left");
        this.right = Objects.requireNonNull(right, "right");
        checkRep();
    }

    private void checkRep() {
        assert left != null;
        assert right != null;
    }

    @Override
    public Expression differentiate(String variable) {
        Objects.requireNonNull(variable, "variable");
        Expression leftDiff = left.differentiate(variable);
        Expression rightDiff = right.differentiate(variable);

        Expression firstTerm = new Mul(leftDiff, right);
        Expression secondTerm = new Mul(left, rightDiff);
        return new Add(firstTerm, secondTerm);
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        Objects.requireNonNull(environment, "environment");
        Expression simpleLeft = left.simplify(environment);
        Expression simpleRight = right.simplify(environment);

        if (isZero(simpleLeft) || isZero(simpleRight)) {
            return new Num(0);
        }

        if (simpleLeft instanceof Num && simpleRight instanceof Num) {
            double product = ((Num) simpleLeft).getValue() * ((Num) simpleRight).getValue();
            return new Num(product);
        }

        if (isOne(simpleLeft)) {
            return simpleRight;
        }
        if (isOne(simpleRight)) {
            return simpleLeft;
        }

        if (simpleLeft.equals(left) && simpleRight.equals(right)) {
            return this;
        }

        return new Mul(simpleLeft, simpleRight);
    }

    private static boolean isZero(Expression expression) {
        return expression instanceof Num && ((Num) expression).isZero();
    }

    private static boolean isOne(Expression expression) {
        return expression instanceof Num && ((Num) expression).isOne();
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(left.asFactorString());
        builder.append('*');
        builder.append(right.asFactorString());
        return builder.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Mul)) {
            return false;
        }
        Mul other = (Mul) obj;
        return left.equals(other.left) && right.equals(other.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash("Mul", left, right);
    }
}
