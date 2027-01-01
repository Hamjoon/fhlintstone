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

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasChildren()
public class ElementTreeNode_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // A node is backed by an element definition accessor; here we use a mock so that
        // the node under test is completely isolated from any real FHIR model data.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        // The surrounding tree is needed by the node as well - again fully mocked so that
        // no real model data leaks into the unit under test.
        IElementTree tree = Mockito.mock(IElementTree.class);

        // ElementTreeNode only offers the "full" constructor, therefore every required
        // collaborator/value has to be supplied explicitly.
        ElementTreeNode node = new ElementTreeNode(
                tree,                                   // IElementTree
                accessor,                               // IElementDefinitionAccessor
                "test-element",                         // String
                Optional.<String>empty(),               // Optional<String>
                Optional.<IElementDefinitionAccessor>empty(), // Optional<IElementDefinitionAccessor>
                Optional.<IElementDefinitionAccessor>empty(), // Optional<IElementDefinitionAccessor>
                null,                                   // ElementBaseRelationship (not needed here)
                Optional.<ElementTreeNode>empty());      // Optional<IElementTreeNode>

        // A freshly created node has no child nodes attached yet, therefore
        // hasChildren() must report "false" instead of throwing or returning null-ish results.
        assertThat("A newly created ElementTreeNode must not report any children.",
                node.hasChildren(), Matchers.is(false));

        // Sanity check: the query must be repeatable and must not change the state of the node.
        assertThat("Repeatedly asking for children must yield the same result.",
                node.hasChildren(), Matchers.is(false));
    }
}
