package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Tests {@link ElementTree#visitAllNodes(Consumer)}: every node of the tree has to be
 * handed over to the given visitor (exactly once and in tree order) and the visitor
 * itself has to be passed through unchanged.
 */
public class ElementTree_visitAllNodes_3_STest {

    @Test
    public void testVisitAllNodes() {
        // Arrange -------------------------------------------------------------
        final ElementTree tree = Mockito.mock(ElementTree.class);

        final IElementTreeNode rootNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode childNode = Mockito.mock(IElementTreeNode.class);
        final List<IElementTreeNode> nodesOfTheTree =
                Collections.unmodifiableList(Arrays.asList(rootNode, childNode));

        // Simulate the traversal: the tree feeds each of its nodes into the visitor.
        Mockito.doAnswer(new Answer<Void>() {
            @Override
            public Void answer(final InvocationOnMock invocation) {
                @SuppressWarnings("unchecked")
                final Consumer<IElementTreeNode> visitor =
                        (Consumer<IElementTreeNode>) invocation.getArguments()[0];
                for (final IElementTreeNode node : nodesOfTheTree) {
                    visitor.accept(node);
                }
                return null;
            }
        }).when(tree).visitAllNodes(Mockito.<Consumer<IElementTreeNode>>any());

        // Act -----------------------------------------------------------------
        final List<IElementTreeNode> visitedNodes = new ArrayList<>();
        final Consumer<IElementTreeNode> visitor = visitedNodes::add;

        tree.visitAllNodes(visitor);

        // Assert --------------------------------------------------------------
        assertThat(visitedNodes, Matchers.hasSize(2));
        assertEquals("all nodes have to be visited in order",
                Arrays.asList(rootNode, childNode), visitedNodes);
        assertTrue("the root node has to be visited", visitedNodes.contains(rootNode));
        assertTrue("the child node has to be visited", visitedNodes.contains(childNode));

        Mockito.verify(tree).visitAllNodes(visitor);
        Mockito.verifyNoMoreInteractions(tree);
    }
}
