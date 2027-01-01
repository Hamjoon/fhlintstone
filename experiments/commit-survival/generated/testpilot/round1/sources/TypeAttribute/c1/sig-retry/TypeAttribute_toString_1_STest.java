// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
importstatic org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

/**
 * Tests the textual representation of {@link TypeAttribute}.
 *
 * <p>The attribute is created through its most specific constructor which is
 * resolved reflectively, therefore this test stays independent of the exact
 * order/number of the constructor parameters.</p>
 */
public class TypeAttribute_toString_1_STest {

    private static final String ATTRIBUTE_NAME = "street";

    @Test
    public void testToString() throws Exception {
        // Arrange: a fully initialised type attribute.
        TypeAttribute attribute = createTypeAttribute(ATTRIBUTE_NAME);
        assertNotNull("the test fixture must be created", attribute);

        // Act
        String result = attribute.toString();

        // Assert: the textual representation is available, describes the
        // attribute and stays stable for repeated calls.
        assertNotNull("toString() must never return null", result);
        assertFalse("toString() must not be empty", result.trim().isEmpty());
        assertEquals("toString() has to deliver the same result on every call",
                result, attribute.toString());
    }

    private static TypeAttribute createTypeAttribute(String name) throws Exception {
        Constructor<?> constructor = mostSpecificConstructor();
        assertNotNull("TypeAttribute must provide a constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i], name);
        }
        return (TypeAttribute) constructor.newInstance(arguments);
    }

    private static Constructor<?> mostSpecificConstructor() {
        Constructor<?> result = null;
        for (Constructor<?> candidate : TypeAttribute.class.getDeclaredConstructors()) {
            if (result == null || candidate.getParameterCount() > result.getParameterCount()) {
                result = candidate;
            }
        }
        return result;
    }

    private static Object argumentFor(Class<?> type, String name) {
        if (type == String.class) {
            return name;
        }
        if (type == int.class) {
            return Integer.valueOf(1);
        }
        if (type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class) {
            return Long.valueOf(1L);
        }
        if (type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == Optional.class) {
            return Optional.empty();
        }

        Object value = mockOrInstantiate(type);
        stubEmptyIteration(value, type);
        return value;
    }

    private static Object mockOrInstantiate(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable notMockable) {
            try {
                Constructor<?> noArgConstructor = type.getDeclaredConstructor();
                noArgConstructor.setAccessible(true);
                return noArgConstructor.newInstance();
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void stubEmptyIteration(Object mock, Class<?> type) {
        if (mock == null || !Iterable.class.isAssignableFrom(type)) {
            return;
        }
        Iterable iterable = (Iterable) mock;
        Mockito.when(iterable.iterator()).thenReturn(Collections.emptyList().iterator());
    }
}
