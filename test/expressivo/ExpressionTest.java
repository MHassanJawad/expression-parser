/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for the Expression abstract data type.
 */
public class ExpressionTest {

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void toStringPreservesStructure() {
        Expression expression = Expression.parse("x*(y+z)");
        assertEquals("x*(y+z)", expression.toString());
    }

    @Test
    public void equalsAndHashCodeStructural() {
        Expression first = Expression.parse("x + 1");
        Expression second = Expression.parse("x+1.000");
        Expression different = Expression.parse("1+x");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }

    @Test
    public void differentiateProductRule() {
        Expression expression = Expression.parse("x*x");
        Expression derivative = expression.differentiate("x");
        assertEquals(Expression.parse("1*x+x*1"), derivative);
    }

    @Test
    public void simplifySubstitutesAndEvaluates() {
        Expression expression = Expression.parse("x*y + 2");
        Map<String, Double> environment = new HashMap<>();
        environment.put("x", 3.0);
        Expression simplified = expression.simplify(environment);
        assertEquals("3*y+2", simplified.toString());
    }

    @Test
    public void simplifyAllVariablesCollapsesToNumber() {
        Expression expression = Expression.parse("x*x");
        Map<String, Double> environment = Collections.singletonMap("x", 2.0);
        Expression simplified = expression.simplify(environment);
        assertEquals(Expression.parse("4"), simplified);
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsInvalidToken() {
        Expression.parse("2 . 3");
    }
}
