// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public Optional<IElementTreeNode> getChild(String localName)
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class ElementTreeNode_getChild_4_SBTest {

    @Test
    public void testGetChild() {
        // The node is backed by a mocked element definition accessor which does not
        // provide any child element definition at all.
        final IElementDefinitionAccessor accessor =
                Mockito.mock(IElementDefinitionAccessor.class, new EmptyResultAnswer());

        // The constructor of the class under test needs a couple of further collaborators
        // (element tree, base relationship, parent node, ...) which are irrelevant for the
        // behaviour under test - they are supplied with harmless dummy values.
        final ElementTreeNode node = createElementTreeNode(accessor);

        final String unknownLocalName = "unknownLocalName";

        // The lookup must always deliver an Optional (never null) ...
        assertThat(
                "getChild() must never return null",
                node.getChild(unknownLocalName),
                Matchers.notNullValue());

        // ... and an unknown local name must not be resolved to a child node.
        assertThat(
                "an unknown local name must not be resolved to a child",
                node.getChild(unknownLocalName).isPresent(),
                Matchers.is(false));

        // The lookup is served from the child cache, therefore repeated calls for the
        // same local name have to deliver the very same result.
        assertThat(
                "repeated lookups must be stable",
                node.getChild(unknownLocalName),
                Matchers.is(node.getChild(unknownLocalName)));
    }

    /**
     * Creates an {@link ElementTreeNode} using the constructor of the class under test.
     *
     * @param accessor the (mocked) element definition accessor the node should be based on
     * @return a newly created node, never {@code null}
     */
    private static ElementTreeNode createElementTreeNode(final IElementDefinitionAccessor accessor) {
        final List<Constructor<?>> constructors = new ArrayList<>();
        for (final Constructor<?> constructor : ElementTreeNode.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        // Try the most specific constructor first.
        constructors.sort((left, right) ->
                Integer.compare(right.getParameterTypes().length, left.getParameterTypes().length));

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                return (ElementTreeNode) constructor.newInstance(
                        argumentsFor(constructor.getParameterTypes(), accessor));
            } catch (final Throwable ignored) {
                // Try the next available constructor.
            }
        }

        throw new AssertionError("Unable to create an ElementTreeNode instance for this test.");
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes,
                                         final IElementDefinitionAccessor accessor) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            arguments[index] = argumentFor(parameterTypes[index], accessor);
        }
        return arguments;
    }

    private static Object argumentFor(final Class<?> parameterType,
                                      final IElementDefinitionAccessor accessor) {
        if (IElementDefinitionAccessor.class.equals(parameterType)) {
            return accessor;
        }
        if (Optional.class.equals(parameterType)) {
            return Optional.empty();
        }
        if (String.class.equals(parameterType)) {
            return "localName";
        }
        if (parameterType.isPrimitive()) {
            return defaultValue(parameterType);
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType, new EmptyResultAnswer());
        }
        if (!Modifier.isAbstract(parameterType.getModifiers())) {
            try {
                final Constructor<?> constructor = parameterType.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (final Throwable ignored) {
                // Fall back to 'null'.
            }
        }
        return null;
    }

    private static Object defaultValue(final Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0.0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0.0d);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        return null;
    }

    /**
     * An answer which never delivers {@code null} for the "simple" types, so that the
     * construction of the node under test cannot run into a {@link NullPointerException}.
     */
    private static final class EmptyResultAnswer implements Answer<Object> {

        @Override
        public Object answer(final InvocationOnMock invocation) {
            final Class<?> returnType = invocation.getMethod().getReturnType();

            if (String.class.equals(returnType)) {
                return "";
            }
            if (Optional.class.equals(returnType)) {
                return Optional.empty();
            }
            if (List.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>();
            }
            if (Set.class.isAssignableFrom(returnType)) {
                return new HashSet<Object>();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return new HashMap<Object, Object>();
            }
            if (returnType.isInterface()) {
                return Mockito.mock(returnType);
            }
            return defaultValue(returnType);
        }
    }
}
