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
// public Optional<IElementTreeNode> getSlice(String name)
// @Override
//     public Optional<IElementTreeNode> getSlice(String name) {
//         logger.entry(this.localName);
//         try {
//             return logger.exit(this.sliceByNameCache.get(name));
//         } catch (final ExecutionException e) {
//             throw logger.throwing(new RuntimeException("Unable to access cache of slices by name", e));
//         }
//     }
public class ElementTreeNode_getSlice_8_SBTest {

    /**
     * Verifies that {@link ElementTreeNode#getSlice(String)} delivers the cached
     * slice for the requested name. A freshly created tree node does not contain
     * any slice, therefore the lookup has to deliver an (empty) {@link Optional}
     * instead of {@code null} or an exception.
     */
    @Test
    public void testGetSlice() {
        // a node needs a definition accessor - a stub is sufficient here
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        final ElementTreeNode node = new ElementTreeNode("Patient", accessor);

        // the node was created without any child/slice, so nothing can be found
        final Optional<IElementTreeNode> slice = node.getSlice("unknownSlice");

        // the contract of the method is to never return null but an Optional
        assertThat("getSlice() must always return an Optional", slice, Matchers.notNullValue());

        // ... and to be empty if no slice with the given name exists
        assertThat("A node without slices must not deliver a slice", slice.isPresent(), Matchers.is(false));

        // repeated lookups have to stay stable (cache is hit twice with the same key)
        assertThat("getSlice() has to be repeatable", node.getSlice("unknownSlice"), Matchers.equalTo(slice));
    }
}
