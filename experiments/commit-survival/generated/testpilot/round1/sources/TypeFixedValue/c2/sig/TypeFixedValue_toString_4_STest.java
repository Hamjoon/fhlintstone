// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public String toString()
public class TypeFixedValue_toString_4_STest {

    @Test
    public void testToString() {
        // Build the value that is wrapped by the fixed value definition.
        StringifiedValue value = Mockito.mock(StringifiedValue.class);
        Mockito.when(value.toString()).thenReturn("4711");

        TypeFixedValue typeFixedValue = new TypeFixedValue(value);

        // toString() must never deliver null ...
        String result = typeFixedValue.toString();
        assertNotNull("TypeFixedValue#toString() returned null", result);

        // ... and it must deliver a meaningful (non blank) representation.
        assertFalse("TypeFixedValue#toString() returned a blank string",
                result.trim().isEmpty());

        // The rendering must be stable/repeatable for the same instance.
        assertEquals("TypeFixedValue#toString() is not stable between calls",
                result, typeFixedValue.toString());

        // The rendered representation must refer to the wrapped value.
        assertThat(result, Matchers.containsString("4711"));
    }
}
