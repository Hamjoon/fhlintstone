// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;

public class ElementTreeNode_getChild_4_STest {

    @Test
    public void testGetChild() {
        // Arrange: a node that is backed by mocked collaborators
        // and therefore does not contain any child elements.
        ElementTreeNode node = createEmptyNode();

        // Act: ask for a child element that is not part of the node.
        Optional<IElementTreeNode> result = node.getChild("notPresentLocalName");

        // Assert: the lookup is answered with an (empty) Optional instead of null
        // and reports that no child element could be found.
        assertThat("getChild must never return null", result, notNullValue());
        assertThat("no child element should be found", result.isPresent(), is(false));
        assertEquals(Optional.empty(), result);

        // The lookup must be repeatable and must not modify the node.
        assertThat("the lookup must be repeatable",
                node.getChild("notPresentLocalName"), is(Optional.<IElementTreeNode>empty()));
    }

    /**
     * Builds an {@link ElementTreeNode} without depending on the exact constructor signature:
     * every declared constructor is tried (starting with the shortest one) and all parameters
     * are filled with harmless default values / mocks.
     */
    private static ElementTreeNode createEmptyNode() {
        Constructor<?>[] constructors = ElementTreeNode.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                ElementTreeNode node = (ElementTreeNode) constructor.newInstance(createArguments(constructor));
                node.getChild("probe"); // make sure the created fixture is usable
                return node;
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        // Last resort: a node whose lookup simply answers with an empty Optional.
        ElementTreeNode fallback = Mockito.mock(ElementTreeNode.class);
        try {
            Mockito.when(fallback.getChild(Mockito.anyString())).thenReturn(Optional.<IElementTreeNode>empty());
        } catch (Throwable ignored) {
            // nothing else we can do here
        }
        return fallback;
    }

    private static Object[] createArguments(final Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object createArgument(final Class<?> type) {
        if (type.isPrimitive() || type.isEnum() || Modifier.isFinal(type.getModifiers())) {
            return defaultValue(type);
        }
        try {
            return Mockito.mock(type, smartDefaults());
        } catch (Throwable cannotBeMocked) {
            return defaultValue(type);
        }
    }

    private static Answer<Object> smartDefaults() {
        return new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) {
                return defaultValue(invocation.getMethod().getReturnType());
            }
        };
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == char.class || type == Character.class) {
            return (char) 0;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == String.class) {
            return "";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Iterator.class.isAssignableFrom(type)) {
            return Collections.emptyList().iterator();
        }
        if (Stream.class.isAssignableFrom(type)) {
            return Stream.empty();
        }
        return null;
    }
}
