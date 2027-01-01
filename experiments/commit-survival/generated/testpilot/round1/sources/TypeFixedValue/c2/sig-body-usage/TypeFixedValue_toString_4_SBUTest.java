// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TypeFixedValue_toString_4_SBUTest {

    @Test
    public void testToString() {
        // A TypeFixedValue that carries a single (present) value renders as
        // "TypeFixedValue [elementID=<elementId>, value=<value>]".
        final TypeFixedValue fixedValue = new TypeFixedValue("element-1", "Hello World");

        assertThat(fixedValue.toString(),
                Matchers.is("TypeFixedValue [elementID=element-1, value=Hello World]"));

        // sanity checks on the individual parts of the rendered string
        assertThat(fixedValue.toString(), Matchers.containsString("TypeFixedValue [elementID="));
        assertThat(fixedValue.toString(), Matchers.containsString("element-1"));
        assertThat(fixedValue.toString(), Matchers.containsString("value=Hello World"));
        assertThat(fixedValue.toString(), Matchers.endsWith("]"));
    }
}
