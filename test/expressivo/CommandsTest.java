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
 * Tests for the static methods of Commands.
 */
public class CommandsTest {

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void differentiateDelegatesToExpressionDerivative() {
        String result = Commands.differentiate("x*x", "x");
        assertEquals("1*x+x*1", result);
    }

    @Test
    public void simplifyFullyEvaluatesExpression() {
        Map<String, Double> environment = Collections.singletonMap("x", 2.0);
        String result = Commands.simplify("x*x", environment);
        assertEquals("4", result);
    }

    @Test
    public void simplifyPartiallySubstitutes() {
        Map<String, Double> environment = new HashMap<>();
        environment.put("x", 3.0);
        String result = Commands.simplify("x*y", environment);
        assertEquals("3*y", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void differentiateRejectsInvalidExpression() {
        Commands.differentiate("3xy", "x");
    }
}
