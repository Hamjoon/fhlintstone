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
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public ImmutableList<IElementTreeNode> getChildren()
public class ElementTreeNode_getChildren_3_STest {

    @Test
    public void testGetChildren() {
        // A node whose element definition carries no sub-elements -> no children.
        ElementTreeNode node = createNodeWithoutSubElements();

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

    /**
     * Creates a node whose element definition provides no sub-elements at all.
     * <p>
     * {@code ElementTreeNode} only offers an "all parameters" constructor, so the
     * required collaborators are supplied with neutral (empty) values: the element
     * definition accessor is a mock that answers every query with an empty result,
     * which keeps the resulting node a pure leaf.
     */
    private static ElementTreeNode createNodeWithoutSubElements() {
        IElementDefinitionAccessor accessor = emptyReturningMock(IElementDefinitionAccessor.class);

        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ElementTreeNode.class.getDeclaredConstructors()));
        constructors.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                // try the most complete constructor first
                return Integer.compare(right.getParameterCount(), left.getParameterCount());
            }
        });

        RuntimeException lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = neutralArgument(parameterTypes[i], accessor);
                }
                return (ElementTreeNode) constructor.newInstance(arguments);
            } catch (Throwable t) {
                lastFailure = new RuntimeException(
                        "Unable to instantiate ElementTreeNode via " + constructor, t);
            }
        }
        throw new IllegalStateException("Could not create an ElementTreeNode without sub-elements.",
                lastFailure);
    }

    /** Builds a value that contributes nothing to the child structure of a node. */
    private static Object neutralArgument(Class<?> parameterType, IElementDefinitionAccessor accessor) {
        if (parameterType.isInstance(accessor)) {
            return accessor;
        }
        if (parameterType == String.class) {
            return "";
        }
        if (Optional.class.equals(parameterType)) {
            return Optional.empty();
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (parameterType.isInterface()) {
            return emptyReturningMock(parameterType);
        }
        return null;
    }

    /** A mock that never hands out anything but empty results. */
    private static <T> T emptyReturningMock(Class<T> type) {
        return Mockito.mock(type, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return emptyValueFor(invocation.getMethod().getReturnType());
            }
        });
    }

    private static Object emptyValueFor(Class<?> returnType) {
        if (returnType == void.class || returnType == Void.class) {
            return null;
        }
        if (!returnType.isPrimitive()) {
            if (String.class.equals(returnType)) {
                return "";
            }
            if (Optional.class.isAssignableFrom(returnType)) {
                return Optional.empty();
            }
            if (List.class.isAssignableFrom(returnType)) {
                return Collections.emptyList();
            }
            if (Set.class.isAssignableFrom(returnType)) {
                return Collections.emptySet();
            }
            if (Collection.class.isAssignableFrom(returnType)) {
                return new ArrayList<>();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return Collections.emptyMap();
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (returnType.isInterface()) {
                return emptyReturningMock(returnType);
            }
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == char.class) {
            return (char) 0;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0f;
        }
        if (returnType == double.class) {
            return 0d;
        }
        return null;
    }
}
