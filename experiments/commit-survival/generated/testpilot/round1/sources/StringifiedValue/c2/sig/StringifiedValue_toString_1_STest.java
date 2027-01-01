// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StringifiedValue;

import org.junit.Test;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.model.StringifiedValue
// public String toString()
public class StringifiedValue_toString_1_STest {

    /** Token that is handed to every {@link String} parameter while building the object under test. */
    private static final String TOKEN = "fhlintstone";

    @Test
    public void testToString() throws Exception {
        StringifiedValue value = newStringifiedValue();

        String result = value.toString();

        // Contract of java.lang.Object#toString(): never null ...
        assertNotNull("StringifiedValue.toString() must never return null", result);
        // ... and it must deliver a stable, repeatable representation.
        assertThat("StringifiedValue.toString() must return a stable result",
                result, Matchers.is(value.toString()));
    }

    /**
     * Builds a {@link StringifiedValue} through whichever declared constructor accepts the
     * supplied default arguments, so that the test does not depend on one concrete signature.
     */
    private static StringifiedValue newStringifiedValue() throws Exception {
        for (Constructor<?> constructor : StringifiedValue.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = parameterTypes[i] == String.class
                        ? TOKEN
                        : defaultValueOf(parameterTypes[i]);
            }
            try {
                return (StringifiedValue) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // this constructor cannot be satisfied - try the next one
            }
        }
        throw new IllegalStateException("StringifiedValue does not offer an instantiable constructor");
    }

    private static Object defaultValueOf(Class<?> type) {
        if (type == boolean.class) return Boolean.FALSE;
        if (type == byte.class) return Byte.valueOf((byte) 0);
        if (type == short.class) return Short.valueOf((short) 0);
        if (type == char.class) return Character.valueOf('\0');
        if (type == int.class) return Integer.valueOf(0);
        if (type == long.class) return Long.valueOf(0L);
        if (type == float.class) return Float.valueOf(0F);
        if (type == double.class) return Double.valueOf(0D);
        return null;
    }
}
