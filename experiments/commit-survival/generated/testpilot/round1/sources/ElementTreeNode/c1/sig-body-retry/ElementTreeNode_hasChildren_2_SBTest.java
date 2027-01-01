// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasChildren()
// @Override
//     public boolean hasChildren() {
//         return !this.childNodes.isEmpty();
//     }
public class ElementTreeNode_hasChildren_2_SBTest {

    @Test
    public void testHasChildren() throws Exception {
        // Build a node instance without relying on the (unknown) public constructor signature.
        ElementTreeNode node = createEmptyNode();

        // A freshly created node owns no child nodes yet.
        assertThat("a fresh node must not report any children", node.hasChildren(), Matchers.is(false));

        // Give the node exactly one child node.
        Collection<Object> childNodes = childNodesOf(node);
        childNodes.add(Mockito.mock(ElementTreeNode.class));

        // As soon as the child collection is not empty the node reports its children.
        assertThat("a node with at least one child must report its children", node.hasChildren(), Matchers.is(true));
    }

    /**
     * Creates a node instance whose real {@code hasChildren()} implementation is executed while its
     * internal child collection starts out empty.
     */
    private static ElementTreeNode createEmptyNode() throws Exception {
        ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);

        Field childNodesField = findField(node.getClass(), "childNodes");
        childNodesField.setAccessible(true);
        assertFalse("'childNodes' must not be static", Modifier.isStatic(childNodesField.getModifiers()));
        if (childNodesField.get(node) == null) {
            childNodesField.set(node, new ArrayList<ElementTreeNode>());
        }
        return node;
    }

    /**
     * Returns the internal child collection of the given node so that a child can be
     * registered without depending on a dedicated (unknown) child registration method.
     */
    @SuppressWarnings("unchecked")
    private static Collection<Object> childNodesOf(ElementTreeNode node) throws Exception {
        Field childNodesField = findField(node.getClass(), "childNodes");
        childNodesField.setAccessible(true);
        assertFalse("'childNodes' must not be static", Modifier.isStatic(childNodesField.getModifiers()));
        Object value = childNodesField.get(node);
        assertNotNull("'childNodes' must be initialised", value);
        assertTrue("'childNodes' must be a collection", value instanceof Collection);
        return (Collection<Object>) value;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No '" + name + "' field found on " + type.getName());
    }
}
// fixed test
