// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassAttributeAnnotation_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Instantiate the class under test without relying on a concrete constructor:
        // a mock whose default answer delegates to the real implementation lets us
        // exercise the real toString() logic directly.
        final ClassAttributeAnnotation target = Mockito.mock(
                ClassAttributeAnnotation.class, Mockito.CALLS_REAL_METHODS);

        final String result = target.toString();

        // toString() must never return null and must follow the documented layout:
        // "ClassAttributeAnnotation [annotation=<annotation>, parameters=<parameters>]"
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.startsWith("ClassAttributeAnnotation [annotation="));
        assertThat(result, Matchers.containsString(", parameters="));
        assertThat(result, Matchers.endsWith("]"));
        assertThat(result, Matchers.matchesRegex(
                "ClassAttributeAnnotation \\[annotation=.*, parameters=.*]"));

        // Calling toString() repeatedly must stay stable (no state changes, no exceptions).
        assertThat(target.toString(), Matchers.is(result));
    }
}
