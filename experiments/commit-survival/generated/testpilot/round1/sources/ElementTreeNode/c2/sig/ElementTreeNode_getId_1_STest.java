// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String getId()
public class ElementTreeNode_getId_1_STest {

    @Test
    public void testGetId() {
        // Arrange: a tree node backed by a mocked element definition accessor
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getId()).thenReturn("ElementDefinition.id");

        ElementTreeNode node = new ElementTreeNode(accessor);

        // Act
        String id = node.getId();

        // Assert: the node exposes the identifier of its wrapped element definition
        assertNotNull("ElementTreeNode#getId() must not return null for a node with an id", id);
        assertEquals("ElementDefinition.id", id);
    }
}
