// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String getId()
public class ElementTreeNode_getId_1_STest {

    private static final String EXPECTED_ID = "ElementDefinition.id";

    @Test
    public void testGetId() {
        // Arrange: a tree node backed by a mocked element definition accessor
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        // the accessor exposes the identifier as an Optional<String>
        Mockito.when(accessor.getId()).thenReturn(Optional.of(EXPECTED_ID));

        // Act: build the node using the full constructor signature
        // (IElementTree, IElementDefinitionAccessor, String, Optional<String>,
        //  Optional<IElementDefinitionAccessor>, Optional<IElementDefinitionAccessor>,
        //  ElementBaseRelationship, Optional<IElementTreeNode>)
        ElementTreeNode node = new ElementTreeNode(
                null,                                   // IElementTree (not needed for getId())
                accessor,                               // IElementDefinitionAccessor
                EXPECTED_ID,                            // String id
                Optional.of(EXPECTED_ID),               // Optional<String>
                Optional.<IElementDefinitionAccessor>empty(),
                Optional.<IElementDefinitionAccessor>empty(),
                null,                                   // ElementBaseRelationship (not needed for getId())
                Optional.<ElementTreeNode>empty());     // Optional<IElementTreeNode>

        // Act
        String id = node.getId();

        // Assert: the node exposes the identifier of its wrapped element definition
        assertNotNull("ElementTreeNode#getId() must not return null for a node with an id", id);
        assertEquals(EXPECTED_ID, id);
    }
}
