// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class TypeAttribute_toString_1_SUTest {

    @Test
    public void testToString() {
        // A partially mocked instance lets us exercise the real toString() implementation
        // without depending on a concrete construction path of the intermediate model type.
        final TypeAttribute attribute = Mockito.mock(TypeAttribute.class, Mockito.CALLS_REAL_METHODS);

        final String result = attribute.toString();

        // toString() of a value carrying intermediate type information must always deliver
        // a usable, non-empty textual representation ...
        assertNotNull("TypeAttribute#toString() must not return null", result);
        assertFalse("TypeAttribute#toString() must not return an empty string", result.trim().isEmpty());

        // ... and the representation has to be stable, i.e. repeated calls deliver the
        // very same description of the attribute.
        final String repeatedResult = attribute.toString();
        assertEquals("TypeAttribute#toString() must be deterministic", result, repeatedResult);
    }
}
