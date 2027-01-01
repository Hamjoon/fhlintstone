// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

public class ElementTree_getNode_1_STest {

    @Test
    public void testGetNode() {
        // A structure definition that does not contribute any element definitions,
        // therefore the resulting tree contains no node for the element used below.
        IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class, RETURNS_DEEP_STUBS);

        // An element definition accessor that is not part of the tree built above.
        IElementDefinitionAccessor element = mock(IElementDefinitionAccessor.class);

        ElementTree tree = new ElementTree(structureDefinition);

        try {
            tree.getNode(element);
            fail("Expected an exception, because the element is not part of the tree.");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // Documented behaviour: elements that cannot be resolved within the tree
            // are rejected (the lookup finds no node for them, so the resolution fails).
        }
    }
}
