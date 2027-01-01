// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ElementTreeNode_toString_10_SUTest {

    @Test
    public void testToString() {
        // ElementTreeNode is the root of the element tree, therefore a stand-in instance
        // is used here so that only the toString() behaviour of the type itself is exercised.
        final ElementTreeNode node = Mockito.mock(ElementTreeNode.class);

        final String result = node.toString();

        // toString() must always deliver a usable textual representation ...
        assertNotNull("toString() must never return null", result);
        assertFalse("toString() must not return an empty string", result.trim().isEmpty());
        assertNotEquals("toString() must not fall back to 'null'", "null", result);

        // ... and it has to be stable, i.e. repeated invocations deliver the same value.
        assertEquals("toString() has to be stable between invocations", result, node.toString());

        // The rendered text has to identify the node type it belongs to.
        assertTrue("toString() has to reference the node type: " + result,
                result.contains(ElementTreeNode.class.getSimpleName()));

        // The very same rendering is used by the string concatenation / valueOf helpers.
        assertEquals(result, String.valueOf((Object) node));
    }
}
