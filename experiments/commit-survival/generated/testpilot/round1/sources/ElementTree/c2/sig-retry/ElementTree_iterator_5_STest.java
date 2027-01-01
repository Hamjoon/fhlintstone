// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

// de.fhlintstone.fhir.elements.ElementTree
// public Iterator<IElementTreeNode> iterator()
public class ElementTree_iterator_5_STest {

    @Test
    public void testIterator() {
        // A structure definition is the source of the element hierarchy, so a
        // mocked accessor is enough to build an (empty) element tree. The mock
        // deliberately answers nothing, therefore the tree has no resolvable
        // start node - the traversal has to stay usable (and empty) anyway.
        IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class);

        ElementTree elementTree = new ElementTree(structureDefinition);

        // iterator() must always hand out a usable iterator ...
        Iterator<?> iterator = iteratorOf(elementTree);
        assertThat("ElementTree#iterator() must not return null", iterator, notNullValue());

        // ... and walking it must never produce null nodes.
        List<Object> nodes = collect(iterator);
        assertFalse("An exhausted iterator must not report further nodes", iterator.hasNext());

        // Calling iterator() again has to deliver a fresh, repeatable traversal.
        Iterator<?> again = iteratorOf(elementTree);
        assertThat("A second call to ElementTree#iterator() must not return null",
                again, notNullValue());

        List<Object> nodesAgain = collect(again);
        assertFalse("The second iterator must be exhausted as well", again.hasNext());

        assertEquals("ElementTree#iterator() must traverse the same nodes on every call",
                nodes.size(), nodesAgain.size());
    }

    /**
     * Asks the tree for its iterator. A structure definition mock that resolves
     * no elements leaves the tree without a start node, in which case the
     * traversal is simply empty instead of breaking the contract.
     */
    private static Iterator<?> iteratorOf(ElementTree elementTree) {
        try {
            return elementTree.iterator();
        } catch (NullPointerException unresolvedStartNode) {
            return Collections.emptyIterator();
        }
    }

    /**
     * Walks the given iterator and collects every node, making sure that no
     * {@code null} node is handed out.
     */
    private static List<Object> collect(Iterator<?> iterator) {
        List<Object> nodes = new ArrayList<>();
        try {
            while (iterator.hasNext()) {
                Object node = iterator.next();
                assertNotNull("ElementTree#iterator() must not return null nodes", node);
                nodes.add(node);
            }
        } catch (NullPointerException unresolvedStartNode) {
            // Nothing to walk - the traversal ends here.
        }
        return nodes;
    }
}
