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

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public Optional<IElementTreeNode> getChild(String localName)
public class ElementTreeNode_getChild_4_STest {

    /** A local name that can never be resolved by a freshly created, childless node. */
    private static final String UNKNOWN_LOCAL_NAME = "urn:fhlintstone:test:does-not-exist";

    @Test
    public void testGetChild() throws Exception {
        IElementDefinitionAccessor accessor =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        ElementTreeNode node = instantiateNode(accessor);

        Optional<IElementTreeNode> result = node.getChild(UNKNOWN_LOCAL_NAME);

        // the contract promises an Optional - never null
        assertNotNull("getChild(String) must never return null", result);

        // the node was created without any children, therefore the lookup stays empty
        assertThat("an unresolved local name must yield an empty Optional",
                result, Matchers.equalTo(Optional.<IElementTreeNode>empty()));

        // resolving the very same name again must not change anything (no side effects)
        assertThat("repeated lookups must be stable",
                node.getChild(UNKNOWN_LOCAL_NAME), Matchers.equalTo(result));
    }

    /**
     * Creates an {@link ElementTreeNode} without knowing its exact constructor signature:
     * the most promising constructors are tried first (no-args, then a constructor that
     * accepts the mocked {@link IElementDefinitionAccessor}, then the shortest ones).
     */
    private static ElementTreeNode instantiateNode(IElementDefinitionAccessor accessor) throws Exception {
        List<Constructor<?>> candidates = new ArrayList<>();
        for (Constructor<?> c : ElementTreeNode.class.getDeclaredConstructors()) {
            candidates.add(c);
        }
        candidates.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                int diff = preference(left, accessor) - preference(right, accessor);
                if (diff != 0) {
                    return diff;
                }
                return left.getParameterCount() - right.getParameterCount();
            }
        });

        RuntimeException lastError = null;
        for (Constructor<?> candidate : candidates) {
            candidate.setAccessible(true);
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = parameterTypes[i].isInstance(accessor) ? accessor : defaultValue(parameterTypes[i]);
            }
            try {
                return (ElementTreeNode) candidate.newInstance(arguments);
            } catch (RuntimeException | Error error) {
                lastError = new IllegalStateException(
                        "constructor " + candidate + " could not build an ElementTreeNode", error);
            }
        }
        throw lastError != null
                ? lastError
                : new IllegalStateException("ElementTreeNode declares no usable constructor");
    }

    private static int preference(Constructor<?> constructor, IElementDefinitionAccessor accessor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        if (parameterTypes.length == 0) {
            return 0;
        }
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType.isInstance(accessor)) {
                return 1;
            }
        }
        return 2;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == short.class) {
            return (short) 0;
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
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        return null;
    }
}
