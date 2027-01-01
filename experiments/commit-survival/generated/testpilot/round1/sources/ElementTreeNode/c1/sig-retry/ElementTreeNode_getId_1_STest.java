// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String getId()
public class ElementTreeNode_getId_1_STest {

    @Test
    public void testGetId() {
        // Arrange: a mocked element definition accessor that reports a known id
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        final String expectedId = "ElementDefinition.id";
        // the accessor exposes its id as an Optional<String>
        Mockito.when(accessor.getId()).thenReturn(Optional.of(expectedId));

        // Act: build the tree node around the accessor and read its id.
        // The node constructor needs the full context (tree, definition, id, ...);
        // the id is supplied both directly and through the optional values so that
        // every possible source of the node id yields the very same value.
        ElementTreeNode node = new ElementTreeNode(
                null,                                                  // IElementTree
                accessor,                                              // IElementDefinitionAccessor
                expectedId,                                            // String
                Optional.of(expectedId),                               // Optional<String>
                Optional.<IElementDefinitionAccessor>empty(),          // Optional<IElementDefinitionAccessor>
                Optional.<IElementDefinitionAccessor>empty(),          // Optional<IElementDefinitionAccessor>
                null,                                                  // ElementBaseRelationship
                Optional.<ElementTreeNode>empty());                    // Optional<IElementTreeNode>

        String actualId = node.getId();

        // Assert: the node exposes exactly the id of its underlying definition
        assertThat(actualId, Matchers.equalTo(expectedId));
        assertEquals(expectedId, actualId);
    }
}
