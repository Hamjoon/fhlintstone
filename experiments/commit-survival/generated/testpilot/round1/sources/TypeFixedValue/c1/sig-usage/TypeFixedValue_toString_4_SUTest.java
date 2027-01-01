// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public String toString()
public class TypeFixedValue_toString_4_SUTest {

    @Test
    public void testToString() throws Exception {
        final TypeFixedValue fixedValue = newTypeFixedValue();

        final String rendered = fixedValue.toString();

        // toString() of a value holder must always deliver a usable textual representation ...
        assertThat("toString() must not return null", rendered, Matchers.notNullValue());
        // ... and it has to be deterministic, i.e. repeated invocations render the very same text.
        assertEquals("toString() must be stable across invocations", rendered, fixedValue.toString());
    }

    /**
     * Builds a {@link TypeFixedValue} instance without depending on a concrete constructor signature:
     * enums are taken from their constants, abstract types/interfaces are mocked and every other
     * declaration is instantiated through its first constructible constructor using neutral arguments.
     */
    private static TypeFixedValue newTypeFixedValue() throws Exception {
        if (TypeFixedValue.class.isEnum()) {
            return TypeFixedValue.class.getEnumConstants()[0];
        }
        if (TypeFixedValue.class.isInterface() || Modifier.isAbstract(TypeFixedValue.class.getModifiers())) {
            return Mockito.mock(TypeFixedValue.class);
        }

        for (final Constructor<?> constructor : TypeFixedValue.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = defaultValueOf(parameterTypes[i]);
            }
            try {
                constructor.setAccessible(true);
                return (TypeFixedValue) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException | RuntimeException ignored) {
                // this candidate cannot be built - try the next declared constructor
            }
        }
        throw new IllegalStateException("TypeFixedValue offers no constructible instance");
    }

    private static Object defaultValueOf(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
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
        return Double.valueOf(0d);
    }
}
