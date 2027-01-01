// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ElementTreeNode_getId_1_SBTest {

    @Test
    public void testGetId() {
        // Prepare a mocked element definition accessor which supplies the identifier
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Optional<String> suppliedId = Optional.of("element-id-4711");
        Mockito.when(accessor.getId()).thenReturn(suppliedId);

        // Create the tree node under test - all required collaborators are provided
        IElementTree tree = Mockito.mock(IElementTree.class);
        ElementBaseRelationship relationship = Mockito.mock(ElementBaseRelationship.class);

        ElementTreeNode node = new ElementTreeNode(
                tree,
                accessor,
                "element-id-4711",
                suppliedId,
                Optional.<IElementDefinitionAccessor>empty(),
                Optional.<IElementDefinitionAccessor>empty(),
                relationship,
                Optional.<ElementTreeNode>empty());

        // The id must be delivered by the internal id supplier
        String firstId = node.getId();
        assertThat(firstId, Matchers.notNullValue());
        assertThat(firstId, Matchers.equalTo("element-id-4711"));

        // The supplier must deliver a stable identifier on repeated calls
        String secondId = node.getId();
        assertThat(secondId, Matchers.equalTo(firstId));
    }
}
