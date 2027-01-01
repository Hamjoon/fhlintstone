// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Comparator;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute
// public String toString()
// @Override
//     public String toString() {
//         return "TypeAttribute [javaName=" + this.javaName + ", fhirName=" + this.fhirName + ", definition="
//                 + this.definition + "]";
//     }
public class TypeAttribute_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        TypeAttribute attribute = createTypeAttribute();
        assertNotNull("A TypeAttribute instance could not be created.", attribute);

        String result = attribute.toString();

        assertNotNull("toString() must never return null.", result);

        // The rendered value has to follow the contract of the implementation:
        // "TypeAttribute [javaName=<javaName>, fhirName=<fhirName>, definition=<definition>]"
        assertThat(result, Matchers.startsWith("TypeAttribute [javaName="));
        assertThat(result, Matchers.containsString(", fhirName="));
        assertThat(result, Matchers.containsString(", definition="));
        assertThat(result, Matchers.endsWith("]"));

        // Everything between the opening bracket and the closing bracket is rendered.
        String body = result.substring("TypeAttribute [".length(), result.length() - 1);
        assertThat(body, Matchers.containsString("javaName="));
        assertTrue("Unexpected rendering: " + result, body.indexOf(", fhirName=") > body.indexOf("javaName="));
        assertTrue("Unexpected rendering: " + result, body.indexOf(", definition=") > body.indexOf(", fhirName="));
    }

    /**
     * Creates a TypeAttribute instance by using the constructor with the fewest parameters
     * that can be satisfied, so that toString() can be exercised on a real object.
     */
    private static TypeAttribute createTypeAttribute() throws Exception {
        Constructor<?>[] constructors = TypeAttribute.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }
            try {
                return (TypeAttribute) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // this constructor cannot be used - try the next one
            }
        }
        throw new IllegalStateException("Unable to instantiate " + TypeAttribute.class.getName());
    }

    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return "javaName";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('a');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            return type.getEnumConstants()[0];
        }
        return Mockito.mock(type);
    }
}
