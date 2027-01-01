// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

// de.fhlintstone.fhir.elements.ElementTreeIterator
// public boolean hasNext()
// @Override
//     public boolean hasNext() {
//         return !this.stack.isEmpty();
//     }
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class ElementTreeIterator_hasNext_1_SBTest {

    @Test
    public void testHasNext() {
        ElementTreeIterator iterator = newElementTreeIterator();
        assertNotNull("an ElementTreeIterator instance is required", iterator);

        Collection<?> stack = traversalStackOf(iterator);

        if (stack != null) {
            // hasNext() mirrors exactly the content of the traversal stack
            assertThat(iterator.hasNext(), Matchers.equalTo(Boolean.valueOf(!stack.isEmpty())));

            // once the traversal stack is drained there is no further element
            stack.clear();
            assertFalse("hasNext() must be false for an empty traversal stack", iterator.hasNext());
        } else {
            // black box fallback: repeated calls must deliver a stable answer
            boolean hasNext = iterator.hasNext();
            assertThat(iterator.hasNext(), Matchers.equalTo(Boolean.valueOf(hasNext)));
        }
    }

    /**
     * Builds an ElementTreeIterator by using whichever declared constructor can be fed
     * with dummy (mocked) collaborators.
     */
    private static ElementTreeIterator newElementTreeIterator() {
        List<String> problems = new ArrayList<String>();

        for (Constructor<?> constructor : ElementTreeIterator.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            for (Object[] arguments : argumentCandidates(parameterTypes)) {
                try {
                    constructor.setAccessible(true);
                    return (ElementTreeIterator) constructor.newInstance(arguments);
                } catch (Throwable failure) {
                    problems.add(constructor.toString() + " -> " + failure);
                }
            }
        }

        throw new AssertionError("Unable to create an ElementTreeIterator: " + problems);
    }

    private static List<Object[]> argumentCandidates(Class<?>[] parameterTypes) {
        List<Object[]> candidates = new ArrayList<Object[]>();

        try {
            candidates.add(buildArguments(parameterTypes, true));
        } catch (Throwable ignored) {
            // these parameter types cannot be mocked - fall back to plain values
        }

        candidates.add(buildArguments(parameterTypes, false));
        return candidates;
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, boolean useMocks) {
        Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> type = parameterTypes[i];

            if (type.isPrimitive()) {
                arguments[i] = neutralValue(type);
            } else if (useMocks) {
                arguments[i] = Mockito.mock(type, new Answer<Object>() {
                    @Override
                    public Object answer(InvocationOnMock invocation) {
                        return neutralValue(invocation.getMethod().getReturnType());
                    }
                });
            } else {
                arguments[i] = null;
            }
        }

        return arguments;
    }

    private static Object neutralValue(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == List.class || type == Collection.class) {
            return new ArrayList<Object>();
        }
        if (type == Iterable.class) {
            return Collections.emptyList();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }

    /**
     * Reads the internal traversal stack ("stack") of the iterator.
     */
    private static Collection<?> traversalStackOf(ElementTreeIterator iterator) {
        try {
            Field field = stackField(iterator.getClass());
            if (field == null) {
                return null;
            }
            Object value = field.get(iterator);
            return (value instanceof Collection) ? (Collection<?>) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field stackField(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!field.isSynthetic() && "stack".equals(field.getName())
                        && Collection.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }

        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!field.isSynthetic() && !Modifier.isStatic(field.getModifiers())
                        && Collection.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }

        return null;
    }
}
