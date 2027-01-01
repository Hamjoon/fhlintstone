// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Constructor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassAttributeAnnotation_toString_1_SUTest {

    @Test
    public void testToString() throws Exception {
        final ClassAttributeAnnotation underTest = createInstance();

        final String actual = underTest.toString();

        // A rendered annotation must always deliver a usable textual representation.
        assertThat(actual, Matchers.notNullValue());
        assertFalse("toString() must not return an empty string", actual.isEmpty());

        // toString() is overridden, therefore it must differ from the
        // inherited java.lang.Object#toString() representation.
        final String objectDefaultRepresentation = underTest.getClass().getName() + "@"
                + Integer.toHexString(System.identityHashCode(underTest));
        assertThat(actual, Matchers.not(Matchers.equalTo(objectDefaultRepresentation)));

        // Rendering must be deterministic, i.e. repeated calls yield the same result.
        assertThat(underTest.toString(), Matchers.equalTo(actual));
        assertThat(underTest.toString(), Matchers.equalTo(actual));
    }

    /**
     * Creates an instance of the system under test without depending on the concrete
     * constructor signature: the constructor with the least parameters is used and every
     * parameter is filled with a neutral default value ({@code null} for references).
     */
    private static ClassAttributeAnnotation createInstance() throws Exception {
        Constructor<?> constructor = null;
        for (final Constructor<?> candidate : ClassAttributeAnnotation.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return (ClassAttributeAnnotation) constructor.newInstance(arguments);
    }

    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf('\u0000');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0.0f);
        }
        return Double.valueOf(0.0d);
    }
}
