package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

/**
 * Test for {@code LocatorSelector#determinePrimitiveType(...)}.
 *
 * The concrete framework type used as parameter is resolved reflectively, therefore the
 * test compiles independently of the (unknown) simple name of that type, while the real
 * implementation of the method under test is still executed.
 */
public class LocatorSelector_determinePrimitiveType_16_STest {

    @Test
    public void testDeterminePrimitiveType() throws Exception {
        // Create the selector without invoking its (dependency requiring) constructor,
        // but make sure the real implementation of the method under test is executed.
        LocatorSelector locatorSelector =
                Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        // The real implementation may rely on injected collaborators - hand it mocks,
        // so the real code can be executed without running into null pointers.
        injectCollaborators(locatorSelector);

        Method determinePrimitiveType = findMethod("determinePrimitiveType");
        assertNotNull("LocatorSelector must provide a method 'determinePrimitiveType'",
                determinePrimitiveType);
        determinePrimitiveType.setAccessible(true);

        Class<?>[] parameterTypes = determinePrimitiveType.getParameterTypes();
        assertEquals("'determinePrimitiveType' must accept exactly one argument",
                1, parameterTypes.length);

        // A framework type that is handed over to the selector.
        Object frameworkType = createArgument(parameterTypes[0]);

        Object result = determinePrimitiveType.invoke(locatorSelector, frameworkType);

        // determinePrimitiveType always answers with an Optional: either the resolved
        // primitive type or an empty result if the given type is no primitive type.
        assertThat("'determinePrimitiveType' must never return null",
                result, Matchers.notNullValue());
        assertThat("'determinePrimitiveType' must return an Optional",
                result, Matchers.instanceOf(Optional.class));
    }

    /**
     * Searches the method (also in the super classes) with the given name, preferring a
     * method with exactly one parameter.
     */
    private static Method findMethod(String name) {
        Method fallback = null;
        for (Class<?> current = LocatorSelector.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (!method.getName().equals(name) || method.isSynthetic()) {
                    continue;
                }
                if (method.getParameterCount() == 1) {
                    return method;
                }
                if (fallback == null) {
                    fallback = method;
                }
            }
        }
        return fallback;
    }

    /**
     * Creates a suitable argument for the given parameter type (mock for interfaces and
     * non final classes, default values for primitives, strings and final classes).
     */
    private static Object createArgument(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == String.class) {
            return "";
        }
        if (Modifier.isFinal(type.getModifiers())) {
            try {
                return type.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException ignored) {
                return null;
            }
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Fills all instance fields of the selector with mocks, so the real implementation
     * does not fail because its constructor (and therefore its dependencies) was skipped.
     */
    private static void injectCollaborators(Object target) {
        for (Class<?> current = LocatorSelector.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType == String.class
                        || Modifier.isFinal(fieldType.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, Mockito.mock(fieldType));
                } catch (Throwable ignored) {
                    // Not relevant for the method under test - ignore.
                }
            }
        }
    }
}
