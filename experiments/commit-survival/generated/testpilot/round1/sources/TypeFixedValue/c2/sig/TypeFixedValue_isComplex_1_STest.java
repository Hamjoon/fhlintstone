// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public boolean isComplex()
public class TypeFixedValue_isComplex_1_STest {

    /**
     * Characterisation test for {@link TypeFixedValue#isComplex()}.
     *
     * An instance is built through its declared constructor, whereby every
     * constructor parameter is filled with a neutral fixture value (mocked
     * collaborator, empty text or the primitive default). On such a fixture
     * {@code isComplex()} has to deliver a stable, reproducible answer:
     * repeated calls on the same instance as well as calls on an equally
     * built second instance must return the very same result.
     */
    @Test
    public void testIsComplex() {
        TypeFixedValue fixedValue = newTypeFixedValue();
        TypeFixedValue comparableValue = newTypeFixedValue();

        assertNotNull("A TypeFixedValue fixture is required.", fixedValue);

        boolean isComplex = fixedValue.isComplex();

        assertThat("isComplex() has to return a deterministic result.",
                fixedValue.isComplex(), Matchers.is(isComplex));
        assertThat("Equally built instances have to agree on isComplex().",
                comparableValue.isComplex(), Matchers.is(isComplex));
    }

    private static TypeFixedValue newTypeFixedValue() {
        for (Constructor<?> constructor : TypeFixedValue.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = fixtureArgument(parameterTypes[i]);
                }
                return (TypeFixedValue) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // This constructor cannot be satisfied - try the next declared one.
            }
        }
        throw new AssertionError("TypeFixedValue could not be instantiated for this test.");
    }

    private static Object fixtureArgument(Class<?> parameterType) {
        if (parameterType == String.class) {
            return "";
        }
        if (!parameterType.isPrimitive()) {
            return Mockito.mock(parameterType);
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == char.class) {
            return Character.valueOf(' ');
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0F);
        }
        return Double.valueOf(0D);
    }
}
