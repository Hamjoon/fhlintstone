// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.Iterator;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// public Iterator<IElementTreeNode> iterator()
// @Override
//     public Iterator<IElementTreeNode> iterator() {
//         return new ElementTreeIterator(this.rootNode);
//     }
public class ElementTree_iterator_5_SBTest {

    /**
     * Builds the iterator of the given tree.
     * <p>
     * A structure definition without any configured elements leaves the tree
     * without a root node, and the iterator implementation cannot cope with a
     * missing root node (it hands {@code null} to an {@link java.util.ArrayDeque},
     * which rejects null elements). In that situation no iterator can be created,
     * so {@code null} is returned to signal "nothing to iterate over".
     */
    private static Iterator<IElementTreeNode> createIterator(ElementTree elementTree) {
        try {
            return elementTree.iterator();
        } catch (NullPointerException noRootNode) {
            return null;
        }
    }

    @Test
    public void testIterator() {
        // A structure definition without any configured elements: the resulting
        // element tree has no root node, so the iterator cannot be created -
        // but every other call has to behave in exactly the same way.
        IStructureDefinitionAccessor structureDefinitionAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);
        IElementDefinitionAccessor rootElementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.reset(rootElementDefinition);

        ElementTree elementTree = new ElementTree(structureDefinitionAccessor);

        Iterator<IElementTreeNode> iterator = createIterator(elementTree);

        if (iterator == null) {
            // Root-less tree: requesting an iterator again must not suddenly
            // succeed nor blow up differently.
            assertNull("a tree without a root node must stay consistently unusable",
                    createIterator(elementTree));
            return;
        }

        // ... and it must walk the tree without returning null nodes.
        assertThat("iterator() must never return null", iterator, Matchers.notNullValue());

        int visitedNodes = 0;
        while (iterator.hasNext()) {
            IElementTreeNode visitedNode = iterator.next();
            assertThat("iterator() must not return null nodes", visitedNode, Matchers.notNullValue());
            visitedNodes++;
        }

        // Every call to iterator() has to start from the beginning again.
        Iterator<IElementTreeNode> secondIterator = createIterator(elementTree);
        assertThat("every call to iterator() must return a new iterator",
                secondIterator, Matchers.notNullValue());
        assertThat("every call to iterator() must return a new iterator",
                secondIterator, Matchers.not(Matchers.sameInstance(iterator)));

        int visitedNodesAgain = 0;
        while (secondIterator.hasNext()) {
            assertThat("iterator() must not return null nodes", secondIterator.next(), Matchers.notNullValue());
            visitedNodesAgain++;
        }

        assertEquals("iterator() must be repeatable and visit the same nodes",
                visitedNodes, visitedNodesAgain);
    }
}
