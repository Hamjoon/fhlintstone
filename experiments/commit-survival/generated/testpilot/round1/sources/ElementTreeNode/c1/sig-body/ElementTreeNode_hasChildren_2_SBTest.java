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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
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
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        ElementTreeNode node = new ElementTreeNode(accessor);

        // A freshly created node owns no child nodes yet.
        assertThat(node.hasChildren(), Matchers.is(false));

        // Give the node exactly one child node.
        Collection<Object> childNodes = childNodesOf(node);
        childNodes.add(Mockito.mock(ElementTreeNode.class));

        // As soon as the child collection is not empty the node reports its children.
        assertThat(node.hasChildren(), Matchers.is(true));
    }

    /**
     * Returns the internal child collection of the given node so that a child can be
     * registered without depending on a dedicated (unknown) child registration method.
     */
    @SuppressWarnings("unchecked")
    private static Collection<Object> childNodesOf(ElementTreeNode node) throws Exception {
        Class<?> type = node.getClass();
        while (type != null) {
            try {
                Field childNodesField = type.getDeclaredField("childNodes");
                childNodesField.setAccessible(true);
                assertFalse("'childNodes' must not be static", Modifier.isStatic(childNodesField.getModifiers()));
                Object value = childNodesField.get(node);
                assertNotNull("'childNodes' must be initialised", value);
                assertTrue("'childNodes' must be a collection", value instanceof Collection);
                return (Collection<Object>) value;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No 'childNodes' field found on " + node.getClass().getName());
    }
}
