// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute
// public String toString()
public class TypeAttribute_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: a type attribute carrying a name and a mapped type.
        IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getName()).thenReturn("Address");

        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn("street");

        TypeAttribute attribute = new TypeAttribute("street", mappedType);

        // Act
        String result = attribute.toString();

        // Assert: the textual representation is available, describes the attribute
        // and stays stable for repeated calls.
        assertNotNull("toString() must never return null", result);
        assertFalse("toString() must not be empty", result.trim().isEmpty());
        assertThat(result, Matchers.containsString("street"));
        assertEquals("toString() has to deliver the same result on every call",
                result, attribute.toString());
    }
}
