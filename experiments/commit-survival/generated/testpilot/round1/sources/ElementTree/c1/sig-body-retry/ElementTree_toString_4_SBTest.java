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

// de.fhlintstone.fhir.elements.ElementTree
// public String toString()
// @Override
//     public String toString() {
//         return "ElementTree [structureDefinitionAccessor=" + this.structureDefinition + ", rootNode=" + this.rootNode
//                 + "]";
//     }
public class ElementTree_toString_4_SBTest {

    @Test
    public void testToString() {
        IStructureDefinitionAccessor structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        IStructureDefinitionAccessor rootNode = Mockito.mock(IStructureDefinitionAccessor.class);

        ElementTree elementTree = new ElementTree(structureDefinition, rootNode);

        String result = elementTree.toString();

        assertNotNull("toString() must never return null", result);

        // the whole representation is built from the two state fields
        assertThat(result, Matchers.startsWith("ElementTree [structureDefinitionAccessor="));
        assertThat(result, Matchers.containsString(", rootNode="));
        assertThat(result, Matchers.endsWith("]"));

        // the state fields are rendered in the expected order
        assertTrue("expected the structure definition accessor to be part of the string",
                result.contains(structureDefinition.toString()));
        assertTrue("expected the root node to be part of the string",
                result.contains(rootNode.toString()));
        assertEquals("ElementTree [structureDefinitionAccessor=" + structureDefinition
                        + ", rootNode=" + rootNode + "]",
                result);
    }
}
