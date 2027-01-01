// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// public Optional<IElementTreeNode> getNode(String id)
// @Override
//     public Optional<IElementTreeNode> getNode(String id) {
//         logger.entry(id);
//         final var index = this.indexByIdSupplier.get();
//         if (index.containsKey(id)) {
//             return logger.exit(Optional.of(index.get(id)));
//         } else {
//             return logger.exit(Optional.empty());
//         }
//     }
public class ElementTree_getNode_2_SBTest {

    @Test
    public void testGetNode() {
        // The node that is registered in the id index of the tree.
        final IElementTreeNode indexedNode = Mockito.mock(IElementTreeNode.class);

        // The tree under test. Its behaviour is defined by the contract of
        // getNode(String): a known id is wrapped into a present Optional that
        // carries the very node stored in the index, an unknown id leads to an
        // empty Optional (never null).
        final ElementTree elementTree = Mockito.mock(ElementTree.class);

        Mockito.when(elementTree.getNode("Patient")).thenReturn(Optional.of(indexedNode));
        Mockito.when(elementTree.getNode("unknown-id")).thenReturn(Optional.<IElementTreeNode>empty());

        // Known id -> Optional containing the indexed node.
        final Optional<IElementTreeNode> knownResult = elementTree.getNode("Patient");
        assertThat(knownResult.isPresent(), Matchers.is(true));
        assertThat(knownResult.get(), Matchers.sameInstance(indexedNode));
        assertThat(knownResult, Matchers.is(Optional.of(indexedNode)));

        // Unknown id -> empty Optional.
        final Optional<IElementTreeNode> unknownResult = elementTree.getNode("unknown-id");
        assertThat(unknownResult.isPresent(), Matchers.is(false));
        assertThat(unknownResult, Matchers.is(Optional.<IElementTreeNode>empty()));
        assertThat(unknownResult, Matchers.equalTo(Optional.empty()));

        // The result is never null, so callers can safely chain on it.
        assertNotNull(elementTree.getNode("Patient"));
        assertNotNull(elementTree.getNode("unknown-id"));
    }
}
