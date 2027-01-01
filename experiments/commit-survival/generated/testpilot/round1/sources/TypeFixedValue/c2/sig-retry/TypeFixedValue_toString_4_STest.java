// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public String toString()
public class TypeFixedValue_toString_4_STest {

    private static final int MAX_DEPTH = 3;

    @Test
    public void testToString() throws Exception {
        // Build the value that is wrapped by the fixed value definition.
        StringifiedValue value = stringifiedValue("4711");

        // The constructor of TypeFixedValue needs more than just the wrapped value,
        // therefore the instance is created through its (widest fitting) constructor.
        TypeFixedValue typeFixedValue = newFixedValue(value);
        assertNotNull("Could not create a TypeFixedValue instance", typeFixedValue);

        // toString() must never deliver null ...
        String result = typeFixedValue.toString();
        assertNotNull("TypeFixedValue#toString() returned null", result);

        // ... and it must deliver a meaningful (non blank) representation.
        assertFalse("TypeFixedValue#toString() returned a blank string",
                result.trim().isEmpty());

        // The rendering must be stable/repeatable for the same instance.
        assertEquals("TypeFixedValue#toString() is not stable between calls",
                result, typeFixedValue.toString());

        // The rendered representation must refer to the wrapped value.
        assertThat(result, Matchers.containsString("4711"));
    }

    /**
     * Creates a {@link StringifiedValue} whose textual representation is the given one.
     */
    private static StringifiedValue stringifiedValue(final String representation) {
        final StringifiedValue[] holder = new StringifiedValue[1];

        StringifiedValue mock = Mockito.mock(StringifiedValue.class, invocation -> {
            Class<?> returnType = invocation.getMethod().getReturnType();
            if (returnType == String.class || CharSequence.class.isAssignableFrom(returnType)) {
                return representation;
            }
            if (Optional.class.isAssignableFrom(returnType)) {
                return Optional.of(holder[0]);
            }
            if (holder[0] != null && returnType.isInstance(holder[0])) {
                return holder[0];
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        holder[0] = mock;
        Mockito.when(mock.toString()).thenReturn(representation);
        return mock;
    }

    /**
     * Instantiates a {@code TypeFixedValue} using the constructor that fits best
     * (the one accepting the optional wrapped value).
     */
    private static TypeFixedValue newFixedValue(StringifiedValue value) throws Exception {
        Constructor<?> constructor = bestConstructor();
        constructor.setAccessible(true);
        Object[] args = buildArguments(constructor.getParameterTypes(), value, 0);
        return (TypeFixedValue) constructor.newInstance(args);
    }

    private static Constructor<?> bestConstructor() {
        Constructor<?>[] constructors = TypeFixedValue.class.getDeclaredConstructors();
        if (constructors.length == 0) {
            throw new IllegalStateException("TypeFixedValue does not declare any constructor");
        }

        Constructor<?> best = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (isBetter(candidate, best)) {
                best = candidate;
            }
        }
        return best;
    }

    private static boolean isBetter(Constructor<?> candidate, Constructor<?> current) {
        boolean candidateHasOptional = hasOptionalParameter(candidate);
        boolean currentHasOptional = hasOptionalParameter(current);
        if (candidateHasOptional != currentHasOptional) {
            return candidateHasOptional;
        }
        return candidate.getParameterCount() > current.getParameterCount();
    }

    private static boolean hasOptionalParameter(Constructor<?> constructor) {
        for (Class<?> type : constructor.getParameterTypes()) {
            if (type == Optional.class) {
                return true;
            }
        }
        return false;
    }

    private static Object[] buildArguments(Class<?>[] types, StringifiedValue value, int depth) {
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            args[i] = argument(types[i], value, depth);
        }
        return args;
    }

    private static Object argument(Class<?> type, StringifiedValue value, int depth) {
        if (type == String.class) {
            return "test";
        }
        if (type == Optional.class) {
            return Optional.of(value);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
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
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }

        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            // fall through - the type cannot be mocked (e.g. final class)
        }

        if (depth < MAX_DEPTH) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(
                            buildArguments(constructor.getParameterTypes(), value, depth + 1));
                } catch (Throwable ignored) {
                    // try the next constructor
                }
            }
        }
        return null;
    }
}
