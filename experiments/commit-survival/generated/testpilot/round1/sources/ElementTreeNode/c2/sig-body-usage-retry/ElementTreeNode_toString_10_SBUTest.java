package de.fhlintstone.fhir.elements;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ElementTreeNode_toString_10_SBUTest {

    /**
     * Delivers a sensible default value for primitive parameters.
     */
    private static Object primitiveValue(final Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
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
        return null;
    }

    /**
     * Builds a value for an arbitrary parameter type. Instead of rejecting a constructor because a
     * parameter is neither a {@link IElementDefinitionAccessor} nor a {@link String}, a mock (or a
     * plain default value) is created for it, so that every declared constructor stays usable.
     */
    private static Object createArgument(final Class<?> parameterType,
                                         final int index,
                                         final IElementDefinitionAccessor snapshotElement) {
        if (String.class.equals(parameterType)) {
            return "value" + index;
        }
        if (parameterType.isAssignableFrom(IElementDefinitionAccessor.class)) {
            return snapshotElement;
        }
        if (parameterType.isPrimitive()) {
            return primitiveValue(parameterType);
        }
        if (Boolean.class.equals(parameterType)) {
            return Boolean.FALSE;
        }
        if (Byte.class.equals(parameterType)) {
            return Byte.valueOf((byte) 0);
        }
        if (Short.class.equals(parameterType)) {
            return Short.valueOf((short) 0);
        }
        if (Character.class.equals(parameterType)) {
            return Character.valueOf('\0');
        }
        if (Integer.class.equals(parameterType)) {
            return Integer.valueOf(0);
        }
        if (Long.class.equals(parameterType)) {
            return Long.valueOf(0L);
        }
        if (Float.class.equals(parameterType)) {
            return Float.valueOf(0.0f);
        }
        if (Double.class.equals(parameterType)) {
            return Double.valueOf(0.0d);
        }
        if (Class.class.equals(parameterType)) {
            return Object.class;
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (parameterType.isInterface() || !Modifier.isFinal(parameterType.getModifiers())) {
            try {
                return Mockito.mock(parameterType);
            } catch (final Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * "ElementTreeNode [snapshotElement=" + snapshotElement + ", localName=" + localName
     *         + ", sliceName=" + sliceName + "]"
     */
    private static boolean looksLikeDocumentedFormat(final String value) {
        return value.startsWith("ElementTreeNode [")
                && value.contains("snapshotElement=")
                && value.contains("localName=")
                && value.contains("sliceName=")
                && value.endsWith("]");
    }

    @Test
    public void testToString() throws Exception {
        // The node is built around a snapshot element definition, so use a mock for it.
        final IElementDefinitionAccessor snapshotElement = Mockito.mock(IElementDefinitionAccessor.class);

        // Try the constructors starting with the smallest one, so that the most specific
        // (and therefore simplest) usable constructor wins.
        final List<Constructor<?>> candidates =
                new ArrayList<Constructor<?>>(Arrays.asList(ElementTreeNode.class.getDeclaredConstructors()));
        candidates.sort(new java.util.Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        Constructor<?> usedConstructor = null;
        Object[] usedArguments = null;
        String result = null;

        for (final Constructor<?> candidate : candidates) {
            final Class<?>[] parameterTypes = candidate.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i], i, snapshotElement);
            }

            try {
                candidate.setAccessible(true);
            } catch (final RuntimeException ignored) {
                // stay optimistic, the constructor might still be accessible
            }

            final ElementTreeNode node;
            try {
                node = (ElementTreeNode) candidate.newInstance(arguments);
            } catch (final Throwable ignored) {
                continue;
            }

            if (node == null) {
                continue;
            }

            final String current = node.toString();
            if (current == null) {
                continue;
            }

            if (looksLikeDocumentedFormat(current)) {
                usedConstructor = candidate;
                usedArguments = arguments;
                result = current;
                break;
            }

            if (usedConstructor == null) {
                usedConstructor = candidate;
                usedArguments = arguments;
                result = current;
            }
        }

        assertNotNull("ElementTreeNode does not expose a usable constructor", usedConstructor);
        assertNotNull("ElementTreeNode#toString() returned null", result);
        assertNotNull(usedArguments);

        assertThat(result, Matchers.startsWith("ElementTreeNode ["));
        assertThat(result, Matchers.containsString("snapshotElement="));
        assertThat(result, Matchers.containsString(", localName="));
        assertThat(result, Matchers.containsString(", sliceName="));
        assertThat(result, Matchers.endsWith("]"));
    }
}
