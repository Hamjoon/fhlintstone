package de.fhlintstone.generator.structuredefinition.intermediate;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

/**
 * Tests {@link TypeAttribute#toString()}.
 */
public class TypeAttribute_toString_1_SBUTest {

    private static final String JAVA_NAME = "city";
    private static final String FHIR_NAME = "Patient.address.city";

    @Test
    public void testToString() throws Exception {
        final TypeAttribute attribute = newAttribute();

        final Object definition = readFieldValue(attribute, "definition");
        final String expected = "TypeAttribute [javaName=" + JAVA_NAME
                + ", fhirName=" + FHIR_NAME
                + ", definition=" + definition + "]";

        final String result = attribute.toString();

        assertThat(result, is(notNullValue()));
        assertThat(result, is(expected));
        assertThat(result, startsWith("TypeAttribute [javaName=" + JAVA_NAME + ", fhirName=" + FHIR_NAME + ", definition="));
        assertThat(result, endsWith("]"));
        assertThat(result, containsString("javaName=" + JAVA_NAME));
        assertThat(result, containsString("fhirName=" + FHIR_NAME));
        assertThat(result, containsString("definition="));
    }

    /**
     * Creates a {@link TypeAttribute} whose {@code javaName} and {@code fhirName} hold the
     * values used by this test.
     */
    private static TypeAttribute newAttribute() throws Exception {
        TypeAttribute attribute = instantiate();
        if (attribute == null) {
            attribute = mock(TypeAttribute.class, CALLS_REAL_METHODS);
        }
        setFieldValue(attribute, "javaName", JAVA_NAME);
        setFieldValue(attribute, "fhirName", FHIR_NAME);
        return attribute;
    }

    private static TypeAttribute instantiate() {
        for (final Constructor<?> constructor : TypeAttribute.class.getDeclaredConstructors()) {
            final Object[] arguments = buildArguments(constructor);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (TypeAttribute) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // try the next declared constructor
            }
        }
        return null;
    }

    private static Object[] buildArguments(final Constructor<?> constructor) {
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        int stringCount = 0;
        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> parameterType = parameterTypes[i];
            if (parameterType == String.class) {
                arguments[i] = stringCount++ == 0 ? JAVA_NAME : FHIR_NAME;
            } else if (parameterType.isInterface()) {
                arguments[i] = mock(parameterType);
            } else if (parameterType.isEnum()) {
                final Object[] constants = parameterType.getEnumConstants();
                if (constants == null || constants.length == 0) {
                    return null;
                }
                arguments[i] = constants[0];
            } else if (parameterType == boolean.class) {
                arguments[i] = Boolean.FALSE;
            } else if (parameterType == char.class) {
                arguments[i] = ' ';
            } else if (parameterType == byte.class) {
                arguments[i] = (byte) 0;
            } else if (parameterType == short.class) {
                arguments[i] = (short) 0;
            } else if (parameterType == int.class) {
                arguments[i] = 0;
            } else if (parameterType == long.class) {
                arguments[i] = 0L;
            } else if (parameterType == float.class) {
                arguments[i] = 0.0f;
            } else if (parameterType == double.class) {
                arguments[i] = 0.0d;
            } else {
                return null;
            }
        }
        return arguments;
    }

    private static void setFieldValue(final Object target, final String name, final Object value) {
        try {
            final Field field = TypeAttribute.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException(
                    "Could not set field '" + name + "' of " + TypeAttribute.class.getName(), e);
        }
    }

    private static Object readFieldValue(final Object target, final String name) {
        try {
            final Field field = TypeAttribute.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException(
                    "Could not read field '" + name + "' of " + TypeAttribute.class.getName(), e);
        }
    }
}
