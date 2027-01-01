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

// de.fhlintstone.fhir.elements.ElementTreeNode
// public Optional<IElementTreeNode> getChild(String localName)
// @Override
//     public Optional<IElementTreeNode> getChild(String localName) {
//         logger.entry(localName);
//         try {
//             return logger.exit(this.childByLocalNameCache.get(localName));
//         } catch (final ExecutionException e) {
//             throw logger.throwing(new RuntimeException("Unable to access cache of children by localName", e));
//         }
//     }
public class ElementTreeNode_getChild_4_SBTest {

    @Test
    public void testGetChild() {
        // The node is backed by a mocked element definition accessor which does not
        // provide any child element definition at all.
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        final ElementTreeNode node = new ElementTreeNode(accessor);

        final String unknownLocalName = "unknownLocalName";

        // The lookup must always deliver an Optional (never null) ...
        assertThat(
                "getChild() must never return null",
                node.getChild(unknownLocalName),
                Matchers.notNullValue());

        // ... and an unknown local name must not be resolved to a child node.
        assertThat(
                "an unknown local name must not be resolved to a child",
                node.getChild(unknownLocalName).isPresent(),
                Matchers.is(false));

        // The lookup is served from the child cache, therefore repeated calls for the
        // same local name have to deliver the very same result.
        assertThat(
                "repeated lookups must be stable",
                node.getChild(unknownLocalName),
                Matchers.is(node.getChild(unknownLocalName)));
    }
}
