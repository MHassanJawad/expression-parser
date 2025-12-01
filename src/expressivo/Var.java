package expressivo;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Immutable variable expression.
 */
final class Var implements Expression {

    private static final Pattern NAME_PATTERN = Pattern.compile("[A-Za-z]+");

    private final String name;

    /**
     * Create a variable.
     *
     * @param name non-empty alphabetic name
     */
    Var(String name) {
        this.name = Objects.requireNonNull(name, "name");
        checkRep();
    }

    private void checkRep() {
        assert NAME_PATTERN.matcher(name).matches() : "invalid variable name";
    }

    String getName() {
        return name;
    }

    @Override
    public Expression differentiate(String variable) {
        Objects.requireNonNull(variable, "variable");
        return name.equals(variable) ? new Num(1) : new Num(0);
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        Objects.requireNonNull(environment, "environment");
        Double value = environment.get(name);
        return value == null ? this : new Num(value);
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Var && name.equals(((Var) obj).name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
