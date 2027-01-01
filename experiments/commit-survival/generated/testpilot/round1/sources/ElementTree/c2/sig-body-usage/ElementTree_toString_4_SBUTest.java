// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTree_toString_4_SBUTest {

    @Test
    public void testToString() {
        // Create an instance without relying on a concrete constructor signature:
        // the mock delegates to the real implementation, so the production
        // toString() logic is executed while all fields keep their default values.
        final ElementTree elementTree =
                Mockito.mock(ElementTree.class, Mockito.CALLS_REAL_METHODS);

        final String result = elementTree.toString();

        assertNotNull("toString() must never return null", result);

        // The rendered representation follows the pattern
        // "ElementTree [structureDefinitionAccessor=..., rootNode=...]"
        assertThat(result, Matchers.startsWith("ElementTree [structureDefinitionAccessor="));
        assertThat(result, Matchers.containsString(", rootNode="));
        assertThat(result, Matchers.endsWith("]"));

        // With no state assigned, both referenced objects are rendered as "null".
        assertEquals("ElementTree [structureDefinitionAccessor=null, rootNode=null]", result);
    }
}
