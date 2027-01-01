// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTreeNode_getSlice_8_SBTest {

    /**
     * Verifies that {@link ElementTreeNode#getSlice(String)} delivers the cached
     * slice for the requested name. A freshly created tree node does not contain
     * any slice, therefore the lookup has to deliver an (empty) {@link Optional}
     * instead of {@code null} or an exception.
     */
    @Test
    public void testGetSlice() {
        // a node needs a definition accessor and a tree - stubs are sufficient here
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementTree tree = Mockito.mock(IElementTree.class);

        // the only available constructor of ElementTreeNode
        final ElementTreeNode node = new ElementTreeNode(
                tree,
                accessor,
                "Patient",
                Optional.<String> empty(),
                Optional.<IElementDefinitionAccessor> empty(),
                Optional.<IElementDefinitionAccessor> empty(),
                baseRelationship(),
                Optional.<IElementTreeNode> empty());

        // the node was created without any child/slice, so nothing can be found
        final Optional<IElementTreeNode> slice = node.getSlice("unknownSlice");

        // the contract of the method is to never return null but an Optional
        assertThat("getSlice() must always return an Optional", slice, Matchers.notNullValue());

        // ... and to be empty if no slice with the given name exists
        assertThat("A node without slices must not deliver a slice", slice.isPresent(), Matchers.is(false));

        // repeated lookups have to stay stable (cache is hit twice with the same key)
        assertThat("getSlice() has to be repeatable", node.getSlice("unknownSlice"), Matchers.equalTo(slice));
    }

    /**
     * Delivers a usable value for the relationship parameter of the
     * {@link ElementTreeNode} constructor, no matter whether
     * {@code ElementBaseRelationship} is an enum or a (mockable) type.
     */
    private static ElementBaseRelationship baseRelationship() {
        final ElementBaseRelationship[] constants = ElementBaseRelationship.class.getEnumConstants();
        if (constants != null && constants.length > 0) {
            return constants[0];
        }
        try {
            return Mockito.mock(ElementBaseRelationship.class);
        } catch (final Throwable failure) {
            return null;
        }
    }
}
