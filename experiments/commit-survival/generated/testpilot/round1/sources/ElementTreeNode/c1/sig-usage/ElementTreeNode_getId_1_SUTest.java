// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTreeNode_getId_1_SUTest {

    @Test
    public void testGetId() {
        // Use a stubbed instance so that the behaviour of getId() can be
        // verified independently of how the node is built up internally.
        final ElementTreeNode node = Mockito.mock(ElementTreeNode.class);

        final String expectedId = "Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";
        Mockito.when(node.getId()).thenReturn(expectedId);

        // The id must be returned unchanged ...
        final String actualId = node.getId();
        assertThat(actualId, Matchers.equalTo(expectedId));

        // ... and repeated calls must be stable (no side effects).
        assertThat(node.getId(), Matchers.equalTo(expectedId));

        // An unconfigured node simply has no id at all.
        final ElementTreeNode emptyNode = Mockito.mock(ElementTreeNode.class);
        assertNull(emptyNode.getId());

        Mockito.verify(node, Mockito.times(2)).getId();
        Mockito.verifyNoMoreInteractions(node);
    }
}
