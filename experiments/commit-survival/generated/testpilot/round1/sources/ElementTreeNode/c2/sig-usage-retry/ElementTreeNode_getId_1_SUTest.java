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

import java.util.Optional;

public class ElementTreeNode_getId_1_SUTest {

    @Test
    public void testGetId() {
        // given a mocked element definition accessor that reports a known id
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        final String expectedId = "ElementTreeNode-1";
        // the accessor exposes the id as an Optional<String>
        Mockito.when(accessor.getId()).thenReturn(Optional.of(expectedId));

        // when the tree node is created from that accessor
        // (the node needs its tree, its definition, the id and the remaining context information)
        final ElementTreeNode node = new ElementTreeNode(
                tree,
                accessor,
                expectedId,
                Optional.of(expectedId),
                Optional.<IElementDefinitionAccessor>empty(),
                Optional.<IElementDefinitionAccessor>empty(),
                null,
                Optional.<IElementTreeNode>empty());

        // then the node exposes the id of its underlying definition
        final Object actualId = node.getId();
        final String actualText = (actualId instanceof Optional)
                ? ((Optional<?>) actualId).map(String::valueOf).orElse(null)
                : String.valueOf(actualId);

        assertThat(actualText, Matchers.equalTo(expectedId));
        assertEquals(expectedId, actualText);
    }
}
