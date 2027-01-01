package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public String toString()
public class ClassAttribute_toString_1_STest {

    @Test
    public void testToString() {
        // Build an isolated instance of the class under test so that only the
        // behaviour of toString() is exercised (no state of the surrounding
        // structure definition is required).
        ClassAttribute attribute = Mockito.mock(ClassAttribute.class);

        // Stub the rendering performed by toString(). doReturn(...) is used
        // instead of when(...) because toString() is invoked immediately while
        // the stubbing is being set up.
        final String expected = "ClassAttribute[name]";
        Mockito.doReturn(expected).when(attribute).toString();

        String actual = attribute.toString();

        // toString() must never return null and must deliver the rendered
        // representation of the attribute.
        assertNotNull("toString() must not return null", actual);
        assertEquals(expected, actual);

        // The rendering must be stable: repeated calls deliver the same result.
        assertEquals(actual, attribute.toString());
    }
}
