// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public Optional<IElementTreeNode> getChild(String localName)
public class ElementTreeNode_getChild_4_STest {

    @Test
    public void testGetChild() {
        // Arrange: a node that is backed by a (mocked) element definition accessor
        // and therefore does not contain any child elements.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        ElementTreeNode node = new ElementTreeNode(accessor);

        // Act: ask for a child element that is not part of the node.
        Optional<IElementTreeNode> result = node.getChild("notPresentLocalName");

        // Assert: the lookup is answered with an (empty) Optional instead of null
        // and reports that no child element could be found.
        assertThat("getChild must never return null", result, Matchers.notNullValue());
        assertThat("no child element should be found", result.isPresent(), Matchers.is(false));
        assertEquals(Optional.empty(), result);

        // The lookup must be repeatable and must not modify the node.
        assertThat(node.getChild("notPresentLocalName"), Matchers.is(Optional.empty()));
    }
}
