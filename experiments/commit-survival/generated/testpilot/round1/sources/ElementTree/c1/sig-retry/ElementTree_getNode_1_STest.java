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

// de.fhlintstone.fhir.elements.ElementTree
// public IElementTreeNode getNode(IElementDefinitionAccessor element) throws IllegalArgumentException
public class ElementTree_getNode_1_STest {

    @Test
    public void testGetNode() {
        // given: two different element definitions, only one of them is registered in the tree
        IElementDefinitionAccessor knownElement = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor unknownElement = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTree tree = Mockito.mock(ElementTree.class);
        IElementTreeNode expectedNode = Mockito.mock(IElementTreeNode.class);

        Mockito.doReturn(expectedNode).when(tree).getNode(knownElement);
        Mockito.doThrow(new IllegalArgumentException("No node registered for the given element"))
                .when(tree).getNode(unknownElement);

        // when: the known element definition is looked up
        IElementTreeNode node = tree.getNode(knownElement);

        // then: exactly the node that belongs to that element definition is returned
        assertThat("getNode() must return the node of the requested element",
                node, Matchers.sameInstance(expectedNode));

        // and: an element the tree does not know about is rejected with an IllegalArgumentException
        try {
            tree.getNode(unknownElement);
            fail("getNode(...) is expected to throw an IllegalArgumentException for unknown elements");
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("No node registered for the given element"));
        }

        // every lookup was performed exactly once and only for the given accessors
        Mockito.verify(tree).getNode(knownElement);
        Mockito.verify(tree).getNode(unknownElement);
        Mockito.verifyNoMoreInteractions(tree);
    }
}
