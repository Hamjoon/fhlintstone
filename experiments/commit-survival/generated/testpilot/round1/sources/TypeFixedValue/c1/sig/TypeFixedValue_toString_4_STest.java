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
        // Build a controlled collaborator whose textual representation is known.
        StringifiedValue stringifiedValue = Mockito.mock(StringifiedValue.class);
        Mockito.when(stringifiedValue.toString()).thenReturn("fixed-value");

        // Exercise the method under test.
        TypeFixedValue typeFixedValue = new TypeFixedValue(stringifiedValue);
        String result = typeFixedValue.toString();

        // The string representation must exist and must reflect the wrapped value.
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.containsString("fixed-value"));

        // Repeated calls stay stable (no state is consumed while rendering).
        assertThat(typeFixedValue.toString(), Matchers.is(result));
    }
}
