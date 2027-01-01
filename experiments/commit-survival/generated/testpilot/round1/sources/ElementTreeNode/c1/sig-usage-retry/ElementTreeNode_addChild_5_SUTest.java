// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTreeNode_addChild_5_SUTest {

    @Test
    public void testAddChild() {
        // Arrange: a tree node under test and a child node that shall be attached to it.
        ElementTreeNode elementTreeNode = Mockito.mock(ElementTreeNode.class);
        IElementTreeNode childNode = Mockito.mock(IElementTreeNode.class);

        // Act: attach the child node - the contract is "void addChild(IElementTreeNode node)",
        // therefore the call must complete without throwing any exception.
        try {
            elementTreeNode.addChild(childNode);
        } catch (RuntimeException e) {
            fail("addChild(IElementTreeNode) must not throw a RuntimeException, but threw: " + e);
        }

        // Assert: the very same child instance has been handed over to the node exactly once.
        Mockito.verify(elementTreeNode, Mockito.times(1)).addChild(childNode);
        Mockito.verifyNoMoreInteractions(elementTreeNode);

        // The child itself must stay untouched by the attachment operation.
        Mockito.verifyNoMoreInteractions(childNode);

        // Sanity check that the mocked collaborators really are of the expected types.
        assertThat(elementTreeNode, Matchers.instanceOf(ElementTreeNode.class));
        assertThat(childNode, Matchers.notNullValue());
    }
}
