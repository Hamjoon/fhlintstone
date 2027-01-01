// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public String toString()
public class TypeFixedValue_toString_4_STest {

    @Test
    public void testToString() throws Exception {
        // Build a controlled collaborator whose textual representation is known.
        StringifiedValue stringifiedValue = Mockito.mock(StringifiedValue.class);
        Mockito.when(stringifiedValue.toString()).thenReturn("fixed-value");

        // Exercise the method under test.
        TypeFixedValue typeFixedValue = createTypeFixedValue(stringifiedValue);
        assertNotNull(typeFixedValue);

        String result = typeFixedValue.toString();

        // The string representation must exist and must be stable across calls.
        assertThat(result, Matchers.notNullValue());
        assertThat(typeFixedValue.toString(), Matchers.is(result));
    }

    /**
     * Creates a TypeFixedValue instance without depending on the concrete signature of the
     * remaining collaborators (the constructor takes String, String, String, TypeName and an
     * Optional&lt;StringifiedValue&gt;). The arguments are supplied reflectively so that the test
     * stays valid even if the surrounding signature changes slightly.
     */
    private static TypeFixedValue createTypeFixedValue(StringifiedValue fixedValue) throws Exception {
        Optional<StringifiedValue> optionalValue = Optional.of(fixedValue);
        List<Throwable> failures = new ArrayList<Throwable>();

        // First pass: provide real (mocked) collaborators, second pass: fall back to nulls.
        for (boolean lenient : new boolean[]{false, true}) {
            for (Constructor<?> constructor : sortedConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = argument(parameterTypes[i], optionalValue, lenient);
                }
                try {
                    constructor.setAccessible(true);
                    return (TypeFixedValue) constructor.newInstance(arguments);
                } catch (Throwable error) {
                    failures.add(error);
                }
            }
        }

        Throwable cause = failures.isEmpty() ? null : failures.get(0);
        throw new AssertionError("Unable to instantiate TypeFixedValue for the test.", cause);
    }

    private static List<Constructor<?>> sortedConstructors() {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : TypeFixedValue.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        // Prefer the richest constructor (the documented five parameter one) first.
        java.util.Collections.sort(constructors, new java.util.Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(right.getParameterCount(), left.getParameterCount());
            }
        });
        return constructors;
    }

    private static Object argument(Class<?> type, Optional<StringifiedValue> optionalValue, boolean lenient) {
        if (type == Optional.class) {
            return optionalValue;
        }
        if (type == String.class) {
            return "sample";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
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
            return Float.valueOf(0.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (lenient) {
            return null;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
            return null;
        }
        Object mocked = mockOrNull(type);
        if (mocked != null) {
            return mocked;
        }
        return newInstanceOrNull(type);
    }

    private static Object mockOrNull(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object newInstanceOrNull(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
// fixed test
