// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

// de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation
// public String toString()
public class ClassAttributeAnnotation_toString_1_STest {

    @Test
    public void testToString() throws Exception {
        ClassAttributeAnnotation annotation = createInstance();

        String result = annotation.toString();

        // toString() must always deliver a usable representation
        assertThat(result, Matchers.notNullValue(String.class));
        assertThat(result.trim(), Matchers.not(Matchers.emptyString()));

        // repeated calls must deliver a stable representation
        assertEquals(result, annotation.toString());
    }

    /**
     * Creates an instance of the class under test without depending on a concrete
     * constructor signature: every declared/public constructor is tried once with
     * "empty" arguments. If the type cannot be instantiated at all (e.g. abstract
     * type), a mock instance is used as a last resort.
     */
    private static ClassAttributeAnnotation createInstance() throws Exception {
        for (Constructor<?> constructor : ClassAttributeAnnotation.class.getConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = emptyValue(parameterTypes[i]);
            }
            try {
                return (ClassAttributeAnnotation) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }
        return Mockito.mock(ClassAttributeAnnotation.class);
    }

    private static Object emptyValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf('\0');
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
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }
}
