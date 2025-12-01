package expressivo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * An immutable expression datatype for polynomials with +, *, numbers, and
 * variables.
 *
 * <p>
 * Type definition (informal):
 * <ul>
 * <li>Number(value) where {@code value} is a finite double parsed from the
 * concrete syntax</li>
 * <li>Variable(name) where {@code name} is a nonempty sequence of letters</li>
 * <li>Sum(left, right) where {@code left} and {@code right} are
 * Expressions</li>
 * <li>Product(left, right) where {@code left} and {@code right} are
 * Expressions</li>
 * </ul>
 *
 * <p>
 * Rep invariant:
 * <ul>
 * <li>Numbers are finite doubles (never NaN or infinity)</li>
 * <li>Variable names match {@code [A-Za-z]+}</li>
 * <li>Sum/Product children are non-null Expressions</li>
 * </ul>
 *
 * <p>
 * Abstraction function:
 * <ul>
 * <li>Number represents the literal numeric value</li>
 * <li>Variable represents the symbolic occurrence of its name</li>
 * <li>Sum represents the arithmetic sum of its children</li>
 * <li>Product represents the arithmetic product of its children</li>
 * </ul>
 *
 * <p>
 * Safety from rep exposure is provided by immutability: all fields are private,
 * final,
 * and never shared with clients after construction. No mutators are provided.
 */
public interface Expression {

    /**
     * Produce the symbolic derivative with respect to {@code variable}.
     *
     * @param variable differentiation variable, must match {@code [A-Za-z]+}
     * @return new expression equal to {@code d/d(variable) this}
     */
    Expression differentiate(String variable);

    /**
     * Substitute numeric values from {@code environment} for variables and evaluate
     * where possible.
     *
     * @param environment map from variable name to value, not mutated by this
     *                    method
     * @return simplified expression reflecting the substitutions and collapsed
     *         numeric subexpressions
     */
    Expression simplify(Map<String, Double> environment);

    /**
     * String representation with the same mathematical meaning as this expression.
     *
     * @return textual form of this expression
     */
    @Override
    String toString();

    /**
     * Structural equality.
     *
     * @param obj other object
     * @return true iff {@code obj} is an {@link Expression} with identical
     *         structure and values
     */
    @Override
    boolean equals(Object obj);

    /**
     * Hash code consistent with {@link #equals(Object)}.
     *
     * @return hash code
     */
    @Override
    int hashCode();

    /**
     * Internal helper for {@link expressivo.Mul} to obtain a factor string without
     * using {@code instanceof}.
     * Clients should not rely on this method; it is exposed only to support
     * polymorphic printing.
     *
     * @return string form suitable for use as a multiplicative factor
     */
    default String asFactorString() {
        return toString();
    }

    // ===========================
    // ========= Parser ==========
    // ===========================

    /**
     * Parse an expression according to PS3 grammar.
     *
     * @param input textual expression that uses +, *, numbers, variables, and
     *              parentheses
     * @return Expression representing the parsed abstract syntax tree
     * @throws IllegalArgumentException if the input cannot be parsed
     */
    static Expression parse(String input) {
        return new Parser(input).parse();
    }

    /**
     * Recursive-descent parser over the PS3 expression grammar.
     */
    final class Parser {

        private final List<String> tokens;
        private int index = 0;

        Parser(String input) {
            tokens = tokenize(input);
        }

        Expression parse() {
            Expression e = parseAdd();
            if (index != tokens.size()) {
                error("unexpected extra tokens");
            }
            return e;
        }

        // grammar:
        // add = mul ( "+" mul )*
        // mul = atom ( "*" atom )*
        // atom = number | variable | "(" add ")"

        Expression parseAdd() {
            Expression left = parseMul();

            while (peek("+")) {
                consume("+");
                Expression right = parseMul();
                left = new Add(left, right);
            }
            return left;
        }

        Expression parseMul() {
            Expression left = parseAtom();

            while (peek("*")) {
                consume("*");
                Expression right = parseAtom();
                left = new Mul(left, right);
            }
            return left;
        }

        Expression parseAtom() {
            if (peek("(")) {
                consume("(");
                Expression e = parseAdd();
                expect(")");
                return e;
            }
            String t = peekToken();
            if (t == null) {
                error("unexpected end");
            }

            if (t.matches("[0-9]*\\.?[0-9]+")) {
                consume(t);
                return new Num(Double.parseDouble(t));
            }

            if (t.matches("[A-Za-z]+")) {
                consume(t);
                return new Var(t);
            }

            error("invalid token: " + t);
            throw new IllegalStateException("unreachable");
        }

        // ======================
        // Token utilities
        // ======================

        void consume(String s) {
            if (!peek(s)) {
                error("expected '" + s + "'");
            }
            index++;
        }

        void expect(String s) {
            if (!peek(s)) {
                error("expected '" + s + "'");
            }
            index++;
        }

        boolean peek(String s) {
            return s.equals(peekToken());
        }

        String peekToken() {
            if (index >= tokens.size()) {
                return null;
            }
            return tokens.get(index);
        }

        void error(String msg) {
            throw new IllegalArgumentException("ParseError: " + msg);
        }

        static List<String> tokenize(String input) {
            List<String> ts = new ArrayList<>();
            Matcher m = Pattern.compile(
                    "\\s*([A-Za-z]+|[0-9]*\\.?[0-9]+|\\+|\\*|\\(|\\))\\s*")
                    .matcher(input);

            int pos = 0;
            while (m.find()) {
                if (m.start() != pos) {
                    throw new IllegalArgumentException("ParseError: bad token near: " + input.substring(pos));
                }

                ts.add(m.group(1));
                pos = m.end();
            }

            if (pos != input.length()) {
                throw new IllegalArgumentException("ParseError: invalid characters");
            }

            return ts;
        }
    }
}
