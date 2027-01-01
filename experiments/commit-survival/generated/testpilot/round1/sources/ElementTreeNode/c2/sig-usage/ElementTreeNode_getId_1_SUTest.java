// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        // given a mocked element definition accessor that reports a known id
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        final String expectedId = "ElementTreeNode-1";
        Mockito.when(accessor.getId()).thenReturn(expectedId);

        // when the tree node is created from that accessor
        final ElementTreeNode node = new ElementTreeNode(accessor);

        // then the node exposes the id of its underlying definition
        assertThat(node.getId(), Matchers.equalTo(expectedId));
        assertEquals(expectedId, node.getId());

        // and the id was taken from the wrapped definition
        Mockito.verify(accessor, Mockito.atLeastOnce()).getId();
    }
}
