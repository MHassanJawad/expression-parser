package expressivo;

import java.util.Map;
import java.util.Objects;

/**
 * Immutable numeric literal expression.
 */
final class Num implements Expression {

    private final double value;

    /**
     * Create a numeric literal.
     *
     * @param value finite double value
     */
    Num(double value) {
        this.value = value;
        checkRep();
    }

    private void checkRep() {
        assert !Double.isNaN(value) : "value must be a number";
        assert Double.isFinite(value) : "value must be finite";
    }

    double getValue() {
        return value;
    }

    boolean isZero() {
        return value == 0.0;
    }

    boolean isOne() {
        return value == 1.0;
    }

    @Override
    public Expression differentiate(String variable) {
        Objects.requireNonNull(variable, "variable");
        return new Num(0);
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        Objects.requireNonNull(environment, "environment");
        return this;
    }

    @Override
    public String toString() {
        long whole = (long) value;
        if (whole == value) {
            return Long.toString(whole);
        }
        return Double.toString(value);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Num)) {
            return false;
        }
        Num other = (Num) obj;

        long thisWhole = (long) value;
        long otherWhole = (long) other.value;
        if (thisWhole == value && otherWhole == other.value) {
            return thisWhole == otherWhole;
        }

        return Double.compare(value, other.value) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(value);
    }
}
