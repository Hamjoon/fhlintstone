// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.List;

// de.fhlintstone.fhir.elements.ElementTreeIterator
// public IElementTreeNode next()
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

public class ElementTreeIterator_next_2_STest {

    @Test
    public void testNext() {
        // build a small mocked element tree: root -> child
        IElementTreeNode child = Mockito.mock(IElementTreeNode.class);
        IElementTreeNode root = Mockito.mock(IElementTreeNode.class);

        List<IElementTreeNode> children = ImmutableList.of(child);
        Mockito.when(root.getChildren()).thenReturn(children);

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        // the tree is not empty, therefore a next element has to be available
        assertTrue("iterator should report a next element", iterator.hasNext());

        IElementTreeNode first = iterator.next();

        // next() must deliver a node of the tree (root or its child)
        assertNotNull("next() must not return null for a non empty tree", first);
        assertThat(first, Matchers.oneOf(root, child));
    }
}
