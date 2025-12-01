package expressivo;

import java.util.Map;
import java.util.Objects;

/**
 * Immutable addition expression.
 */
final class Add implements Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Create a sum expression.
     *
     * @param left  left operand
     * @param right right operand
     */
    Add(Expression left, Expression right) {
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
        return new Add(left.differentiate(variable), right.differentiate(variable));
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        Objects.requireNonNull(environment, "environment");
        Expression simpleLeft = left.simplify(environment);
        Expression simpleRight = right.simplify(environment);

        if (simpleLeft instanceof Num && simpleRight instanceof Num) {
            double sum = ((Num) simpleLeft).getValue() + ((Num) simpleRight).getValue();
            return new Num(sum);
        }

        if (isZero(simpleLeft)) {
            return simpleRight;
        }
        if (isZero(simpleRight)) {
            return simpleLeft;
        }

        if (simpleLeft.equals(left) && simpleRight.equals(right)) {
            return this;
        }

        return new Add(simpleLeft, simpleRight);
    }

    private static boolean isZero(Expression expression) {
        return expression instanceof Num && ((Num) expression).isZero();
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(left.toString());
        builder.append('+');
        builder.append(right.toString());
        return builder.toString();
    }

    @Override
    public String asFactorString() {
        StringBuilder builder = new StringBuilder();
        builder.append('(');
        builder.append(toString());
        builder.append(')');
        return builder.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Add)) {
            return false;
        }
        Add other = (Add) obj;
        return left.equals(other.left) && right.equals(other.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash("Add", left, right);
    }
}
