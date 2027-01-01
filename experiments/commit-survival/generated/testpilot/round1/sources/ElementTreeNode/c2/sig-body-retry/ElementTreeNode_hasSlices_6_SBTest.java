// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name,
// qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasSlices()
// @Override
//     public boolean hasSlices() {
//         return !this.sliceNodes.isEmpty();
//     }
public class ElementTreeNode_hasSlices_6_SBTest {

    @Test
    public void testHasSlices() throws Exception {
        // A freshly created node has no slice nodes at all, therefore hasSlices() must be false.
        ElementTreeNode elementTreeNode = createNodeWithoutSlices();

        assertNotNull("An ElementTreeNode instance is required for this test.", elementTreeNode);

        // No slice nodes have been added, therefore hasSlices() must report false.
        assertFalse("A newly created ElementTreeNode must not report any slices.",
                elementTreeNode.hasSlices());

        // The very same result is expected on a repeated call (no state is changed).
        assertThat(elementTreeNode.hasSlices(), Matchers.is(false));
    }

    /**
     * Creates an ElementTreeNode whose collection of slice nodes is empty.
     *
     * <p>The constructor of {@code ElementTreeNode} takes many arguments
     * (an element tree, a definition accessor, a name, optional ids/accessors,
     * a base relationship and an optional parent). Instead of hard coding those
     * (possibly package private / nested) types, the widest declared constructor is
     * resolved reflectively and every parameter is filled with a neutral value:
     * {@link Optional#empty()} for optionals, an empty string for strings and a mock
     * for everything else. Should that fail, a mock with real method behaviour is used
     * together with an explicitly initialised (empty) slice node collection.</p>
     */
    private static ElementTreeNode createNodeWithoutSlices() throws Exception {
        try {
            return constructViaConstructor();
        } catch (Exception | AssertionError problem) {
            return constructViaMock();
        }
    }

    private static ElementTreeNode constructViaConstructor() throws Exception {
        Constructor<?> target = null;
        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            if (target == null || candidate.getParameterCount() > target.getParameterCount()) {
                target = candidate;
            }
        }
        assertNotNull("ElementTreeNode must declare at least one constructor.", target);
        target.setAccessible(true);

        Class<?>[] parameterTypes = target.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = neutralValueFor(parameterTypes[i]);
        }

        Object instance = target.newInstance(arguments);
        assertTrue("The created object must be an ElementTreeNode.", instance instanceof ElementTreeNode);
        return (ElementTreeNode) instance;
    }

    private static Object neutralValueFor(Class<?> type) {
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == String.class) {
            return "";
        }
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == char.class) {
                return Character.valueOf('\0');
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class) {
                return Float.valueOf(0f);
            }
            if (type == double.class) {
                return Double.valueOf(0d);
            }
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable notMockable) {
            return null;
        }
    }

    private static ElementTreeNode constructViaMock() throws Exception {
        ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
        initialiseSliceNodes(node);
        return node;
    }

    private static void initialiseSliceNodes(ElementTreeNode node) throws Exception {
        Class<?> current = node.getClass();
        while (current != null && current != Object.class) {
            try {
                Field sliceNodes = current.getDeclaredField("sliceNodes");
                sliceNodes.setAccessible(true);
                sliceNodes.set(node, new ArrayList<ElementTreeNode>());
                return;
            } catch (NoSuchFieldException alreadyChecked) {
                current = current.getSuperclass();
            }
        }
        fail("ElementTreeNode is expected to keep its slice nodes in a 'sliceNodes' field.");
    }
}
