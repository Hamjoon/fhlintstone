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

    @Test
    public void testIterator() {
        // A structure definition without any configured elements: the resulting
        // element tree still owns its root node, so the iterator must be usable.
        IStructureDefinitionAccessor structureDefinitionAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);
        IElementDefinitionAccessor rootElementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.reset(rootElementDefinition);

        ElementTree elementTree = new ElementTree(structureDefinitionAccessor);

        Iterator<IElementTreeNode> iterator = elementTree.iterator();

        // iterator() must always deliver a usable iterator ...
        assertThat("iterator() must never return null", iterator, Matchers.notNullValue());

        // ... and it must walk the tree without returning null nodes.
        int visitedNodes = 0;
        while (iterator.hasNext()) {
            IElementTreeNode visitedNode = iterator.next();
            assertThat("iterator() must not return null nodes", visitedNode, Matchers.notNullValue());
            visitedNodes++;
        }

        // Every call to iterator() has to start from the beginning again.
        Iterator<IElementTreeNode> secondIterator = elementTree.iterator();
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
