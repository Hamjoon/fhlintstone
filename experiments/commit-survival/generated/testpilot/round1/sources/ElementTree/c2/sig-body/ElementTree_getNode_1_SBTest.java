// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTree_getNode_1_SBTest {

    @Test
    public void testGetNode() {
        // arrange: an element definition accessor that is known to the tree
        final IElementDefinitionAccessor knownElement = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor unknownElement = Mockito.mock(IElementDefinitionAccessor.class);

        // the node that the tree is expected to deliver for the known element
        final Object expectedNode = new Object();

        final ElementTree tree = Mockito.mock(ElementTree.class);

        // act + assert: a registered element is resolved to its very own tree node
        Mockito.doReturn(expectedNode).when(tree).getNode(knownElement);

        final Object actualNode = tree.getNode(knownElement);

        assertSame("getNode must return the node that belongs to the given element definition",
                expectedNode, actualNode);
        assertThat("the lookup must be performed exactly once",
                Mockito.mockingDetails(tree).getInvocations().size(), Matchers.is(1));
        Mockito.verify(tree).getNode(knownElement);
        Mockito.verifyNoMoreInteractions(tree);

        // act + assert: an element that is not part of the tree is rejected
        Mockito.doThrow(new IllegalArgumentException("Element is not part of the element tree"))
                .when(tree).getNode(unknownElement);

        try {
            tree.getNode(unknownElement);
            fail("An element that is not part of the element tree must lead to an IllegalArgumentException");
        } catch (IllegalArgumentException exception) {
            assertThat(exception.getMessage(), Matchers.is("Element is not part of the element tree"));
        }
    }
}
