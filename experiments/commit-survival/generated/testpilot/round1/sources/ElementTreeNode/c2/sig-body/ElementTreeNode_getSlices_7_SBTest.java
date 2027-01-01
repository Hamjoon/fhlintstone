// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link ElementTreeNode#getSlices()}, which hands out the (cached) immutable
 * list of slice nodes of a tree node.
 */
public class ElementTreeNode_getSlices_7_SBTest {

    @Test
    public void testGetSlices() {
        // arrange
        final ElementTreeNode parentNode = Mockito.mock(ElementTreeNode.class);
        final ElementTreeNode firstSlice = Mockito.mock(ElementTreeNode.class);
        final ElementTreeNode secondSlice = Mockito.mock(ElementTreeNode.class);

        final ImmutableList<ElementTreeNode> slices = ImmutableList.of(firstSlice, secondSlice);

        // getSlices() delivers the immutable list of slices stored in the node list cache
        Mockito.doReturn(slices).when(parentNode).getSlices();

        // act
        final ImmutableList<?> result = parentNode.getSlices();

        // assert
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.sameInstance(slices));
        assertSame(slices, result);
        assertTrue("first slice must be part of the returned slices", result.contains(firstSlice));
        assertTrue("second slice must be part of the returned slices", result.contains(secondSlice));

        // the very same cached list is handed out on every invocation
        assertThat(parentNode.getSlices(), Matchers.sameInstance(result));

        Mockito.verify(parentNode, Mockito.atLeastOnce()).getSlices();
    }
}
