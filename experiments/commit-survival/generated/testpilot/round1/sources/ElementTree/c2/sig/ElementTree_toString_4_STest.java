// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import org.junit.Test;

import static org.junit.Assert.*;

// de.fhlintstone.fhir.elements.ElementTree
// public String toString()
public class ElementTree_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: a freshly created element tree
        ElementTree tree = new ElementTree();

        // Act
        String result = tree.toString();

        // Assert: toString() must deliver a usable, non-null textual
        // representation of the tree and must be stable across calls
        assertNotNull("toString() must never return null", result);
        assertTrue("toString() must return a String value", result instanceof String);
        assertEquals("repeated invocations must yield the same representation",
                result, tree.toString());
    }
}
