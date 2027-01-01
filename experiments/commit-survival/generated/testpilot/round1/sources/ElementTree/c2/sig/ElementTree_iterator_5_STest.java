// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;

// de.fhlintstone.fhir.elements.ElementTree
// public Iterator<IElementTreeNode> iterator()
public class ElementTree_iterator_5_STest {

    @Test
    public void testIterator() {
        // A structure definition is the source of the element hierarchy, so a
        // mocked accessor is enough to build an (empty) element tree.
        IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class);

        ElementTree elementTree = new ElementTree(structureDefinition);

        // iterator() must always hand out a usable iterator ...
        Iterator<?> iterator = elementTree.iterator();
        assertThat("ElementTree#iterator() must not return null", iterator, Matchers.notNullValue());

        // ... and walking it must never produce null nodes.
        int nodes = 0;
        while (iterator.hasNext()) {
            Object node = iterator.next();
            assertNotNull("ElementTree#iterator() must not return null nodes", node);
            nodes++;
        }
        assertFalse("An exhausted iterator must not report further nodes", iterator.hasNext());

        // Calling iterator() again has to deliver a fresh, repeatable traversal.
        Iterator<?> again = elementTree.iterator();
        assertThat("A second call to ElementTree#iterator() must not return null",
                again, Matchers.notNullValue());

        int nodesAgain = 0;
        while (again.hasNext()) {
            assertNotNull("ElementTree#iterator() must not return null nodes", again.next());
            nodesAgain++;
        }
        assertFalse("The second iterator must be exhausted as well", again.hasNext());

        assertEquals("ElementTree#iterator() must traverse the same nodes on every call",
                nodes, nodesAgain);
    }
}
