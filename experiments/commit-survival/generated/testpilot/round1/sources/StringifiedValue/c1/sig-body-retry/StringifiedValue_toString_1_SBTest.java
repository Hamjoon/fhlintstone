// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class StringifiedValue_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: a value together with its datatype description.
        String datatypeName = "java.lang.String";
        String value = "Hello World";

        Object datatype = createPrimitiveDatatype(datatypeName);
        StringifiedValue stringifiedValue =
                createStringifiedValue(datatype, datatypeName, value, false);

        // Make sure the stored value really is the one we want to print.
        try {
            if (!value.equals(readField(stringifiedValue, "value"))) {
                writeField(stringifiedValue, "value", value);
            }
        } catch (Exception ignored) {
            // keep whatever the constructor produced
        }

        Object storedValue = readField(stringifiedValue, "value");
        Object storedDatatype = readField(stringifiedValue, "datatype");

        // Act
        String result = stringifiedValue.toString();

        // Assert: the representation must contain the class name, the datatype
        // and the value in the documented order.
        String expected = "StringifiedValue [datatype=" + String.valueOf(storedDatatype)
                + ", value=" + String.valueOf(storedValue) + "]";

        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.is(expected));
        assertThat(result, Matchers.containsString("StringifiedValue [datatype="));
        assertThat(result, Matchers.containsString(", value=" + String.valueOf(storedValue) + "]"));
    }

    /**
     * Builds an instance of {@code PrimitiveDatatype} in the most forgiving way possible
     * (enum constant, static field, static factory, constructor or a mock).
     */
    private static Object createPrimitiveDatatype(String name) {
        try {
            Class<?> type = Class.forName("de.fhlintstone.accessors.model.PrimitiveDatatype");

            if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                if (constants != null && constants.length > 0) {
                    return constants[0];
                }
            }

            for (Field field : type.getFields()) {
                try {
                    if (Modifier.isStatic(field.getModifiers()) && type.equals(field.getType())) {
                        field.setAccessible(true);
                        return field.get(null);
                    }
                } catch (Exception ignored) {
                    // try the next candidate
                }
            }

            for (Method method : type.getMethods()) {
                try {
                    if (Modifier.isStatic(method.getModifiers())
                            && method.getParameterCount() == 0
                            && type.equals(method.getReturnType())) {
                        return method.invoke(null);
                    }
                } catch (Exception ignored) {
                    // try the next candidate
                }
            }

            try {
                Constructor<?> empty = type.getDeclaredConstructor();
                empty.setAccessible(true);
                return empty.newInstance();
            } catch (Exception ignored) {
                // no no-arg constructor available
            }

            try {
                Constructor<?> single = type.getDeclaredConstructor(String.class);
                single.setAccessible(true);
                return single.newInstance(name);
            } catch (Exception ignored) {
                // no single-String constructor available
            }

            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Creates a {@code StringifiedValue} using the constructor
     * {@code StringifiedValue(PrimitiveDatatype, String, String, boolean)}.
     */
    private static StringifiedValue createStringifiedValue(Object datatype, String first, String second,
                                                           boolean flag) throws Exception {
        for (Constructor<?> candidate : StringifiedValue.class.getDeclaredConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 4
                    && "PrimitiveDatatype".equals(params[0].getSimpleName())
                    && String.class.equals(params[1])
                    && String.class.equals(params[2])
                    && boolean.class.equals(params[3])) {
                try {
                    candidate.setAccessible(true);
                    return (StringifiedValue) candidate.newInstance(datatype, first, second, flag);
                } catch (Exception ignored) {
                    // try the next constructor
                }
            }
        }
        throw new IllegalStateException("No suitable StringifiedValue constructor found");
    }

    private static Object readField(Object target, String name) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static void writeField(Object target, String name, Object newValue) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, newValue);
                return;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
