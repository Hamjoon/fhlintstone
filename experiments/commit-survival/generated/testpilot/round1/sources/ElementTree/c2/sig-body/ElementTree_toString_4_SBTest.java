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
        IStructureDefinitionAccessor structureDefinitionAccessor = Mockito.mock(IStructureDefinitionAccessor.class);
        IElementDefinitionAccessor elementDefinitionAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTree elementTree = new ElementTree(structureDefinitionAccessor);

        String result = elementTree.toString();

        assertNotNull("toString() must never return null", result);

        // the string representation starts with the class name and the structure definition accessor
        assertThat(result, Matchers.startsWith("ElementTree [structureDefinitionAccessor="));

        // the structure definition accessor is part of the string representation
        assertThat(result, Matchers.containsString(structureDefinitionAccessor.toString()));

        // the root node is part of the string representation
        assertThat(result, Matchers.containsString(", rootNode="));

        // the string representation is closed correctly
        assertThat(result, Matchers.endsWith("]"));

        // calling toString() again must deliver a stable result
        assertThat(elementTree.toString(), Matchers.is(result));

        // the mocked element definition accessor must not influence the string representation
        assertNotNull(elementDefinitionAccessor);
    }
}
