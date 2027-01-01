// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Verifies {@link FrameworkTypeLocatorR4#getBaseType()}.
 */
public class FrameworkTypeLocatorR4_getBaseType_6_STest {

    @Test
    public void testGetBaseType() {
        FrameworkTypeLocatorR4 locator = createLocator();

        // exercise the method under test
        Object baseType = locator.getBaseType();

        // the locator always knows the base type of the framework it serves
        assertThat("getBaseType() has to deliver the base type of the framework",
                baseType, Matchers.notNullValue());
    }

    /**
     * Builds a fully wired up instance of the class under test. Collaborators are replaced by
     * Mockito mocks so that the real implementation of {@code getBaseType()} can be executed.
     */
    private static FrameworkTypeLocatorR4 createLocator() {
        for (Constructor<?> constructor : candidates()) {
            Object[] arguments = argumentsFor(constructor);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (FrameworkTypeLocatorR4) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // this combination did not work - try the next candidate
            }
        }
        // last resort: an instance that runs the real implementation without invoking a constructor
        return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * All declared constructors, the most demanding one (most parameters) first.
     */
    private static List<Constructor<?>> candidates() {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(FrameworkTypeLocatorR4.class.getDeclaredConstructors()));
        constructors.sort((left, right) ->
                Integer.compare(right.getParameterCount(), left.getParameterCount()));
        return constructors;
    }

    /**
     * Creates the arguments for the given constructor or returns {@code null} if at least one
     * parameter cannot be provided.
     */
    private static Object[] argumentsFor(Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Object argument = createArgument(parameterTypes[i]);
            if (argument == null) {
                return null;
            }
            arguments[i] = argument;
        }
        return arguments;
    }

    /**
     * Provides a usable value for the given parameter type (mocks for interfaces/classes,
     * default values for primitives, empty values for strings and arrays).
     */
    private static Object createArgument(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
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
        if (type == String.class) {
            return "";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable notMockable) {
            return null;
        }
    }
}
