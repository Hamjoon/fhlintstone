package de.fhlintstone.fhir.elements;

import java.util.Collections;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;

public class ElementTreeNode_getSlices_7_SBTest {

    @Test
    public void testGetSlices() {
        // A node that carries no slices must hand back an empty (never null) immutable list.
        final ElementTreeNode node = Mockito.mock(ElementTreeNode.class);

        Mockito.doReturn(Collections.emptyList()).when(node).getSlices();

        final List<IElementTreeNode> slices = node.getSlices();

        assertNotNull("getSlices() must never return null", slices);
        assertThat("a node without slices must return an empty list", slices, is(empty()));

        // Calling the accessor repeatedly must deliver the very same cached result.
        final List<IElementTreeNode> slicesAgain = node.getSlices();

        assertNotNull("repeated calls of getSlices() must never return null", slicesAgain);
        assertThat("repeated calls of getSlices() must stay empty", slicesAgain, is(empty()));

        Mockito.verify(node, Mockito.times(2)).getSlices();
    }
}
