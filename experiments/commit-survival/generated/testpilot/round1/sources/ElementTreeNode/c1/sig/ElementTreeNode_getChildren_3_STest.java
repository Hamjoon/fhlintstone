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
// public ImmutableList<IElementTreeNode> getChildren()
public class ElementTreeNode_getChildren_3_STest {

    @Test
    public void testGetChildren() {
        // A node whose element definition carries no sub-elements -> no children.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        ElementTreeNode node = new ElementTreeNode(accessor);

        // Contract: getChildren() must always deliver a usable (never null) list ...
        assertThat("getChildren() must never return null",
                node.getChildren(), Matchers.notNullValue());

        // ... and it must be stable/repeatable for the very same node ...
        assertThat("repeated calls must return the same child list",
                node.getChildren(), Matchers.sameInstance(node.getChildren()));

        // ... a leaf node simply has no children at all.
        assertThat("a freshly created node has no children",
                node.getChildren(), Matchers.empty());

        // The declared return type is an ImmutableList, therefore the delivered
        // collection must not be modifiable by callers.
        @SuppressWarnings("unchecked")
        java.util.List<Object> view = (java.util.List<Object>) (java.util.List<?>) node.getChildren();
        try {
            view.add(new Object());
            fail("getChildren() must return an unmodifiable list");
        } catch (UnsupportedOperationException expected) {
            // expected: the returned child list is immutable
        }

        // The failed modification attempt must not have changed the state.
        assertThat("the child list stays untouched after a rejected modification",
                node.getChildren(), Matchers.empty());
    }
}
