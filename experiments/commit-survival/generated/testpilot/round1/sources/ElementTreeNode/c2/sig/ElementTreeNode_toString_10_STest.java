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

import java.lang.reflect.Constructor;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String toString()
public class ElementTreeNode_toString_10_STest {

    @Test
    public void testToString() throws Exception {
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode node = createNode(accessor);
        assertNotNull("the element tree node under test must exist", node);

        // toString() must never yield a null representation
        String result = node.toString();
        assertThat(result, Matchers.notNullValue());

        // toString() must be stable/deterministic for an unchanged node
        String again = node.toString();
        assertEquals("repeated invocations of toString() must deliver the same value", again, result);

        // the textual representation must describe the node itself
        assertThat(result, Matchers.not(Matchers.is("")));
    }

    /**
     * Builds an {@link ElementTreeNode} bound to the given accessor. The constructor
     * selection is done reflectively so that the test does not depend on which of the
     * available constructors accepts an {@link IElementDefinitionAccessor}.
     */
    private static ElementTreeNode createNode(IElementDefinitionAccessor accessor) throws Exception {
        Constructor<?> noArgConstructor = null;

        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            candidate.setAccessible(true);
            Class<?>[] parameterTypes = candidate.getParameterTypes();

            if (parameterTypes.length == 0) {
                if (noArgConstructor == null) {
                    noArgConstructor = candidate;
                }
                continue;
            }

            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(accessor)) {
                return (ElementTreeNode) candidate.newInstance(accessor);
            }
        }

        if (noArgConstructor != null) {
            return (ElementTreeNode) noArgConstructor.newInstance();
        }

        throw new IllegalStateException(
                "Unable to instantiate " + ElementTreeNode.class.getName() + " for the toString() test");
    }
}
