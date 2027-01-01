// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class ClassAttribute_toString_1_SBUTest {

    private static final String NAME = "birthDate";
    private static final String ELEMENT_ID = "Patient.birthDate";

    @Test
    public void testToString() throws Exception {
        final ClassAttribute attribute = newInstance();
        assertNotNull("ClassAttribute could not be instantiated", attribute);

        // Fill the state that is used by toString() as far as possible.
        setValue(attribute, "name", NAME);
        setValue(attribute, "elementId", ELEMENT_ID);

        final Object nameValue = valueOf(attribute, "name");
        final Object elementValue = valueOf(attribute, "elementId");
        final Object attributeTypeValue = valueOf(attribute, "attributeType");

        final String actual = attribute.toString();
        assertNotNull(actual);

        final String expected = "ClassAttribute [name=" + stringOf(nameValue)
                + ", element=" + stringOf(elementValue)
                + ", attributeType=" + stringOf(attributeTypeValue) + "]";

        assertThat(actual, Matchers.startsWith("ClassAttribute [name="));
        assertThat(actual, Matchers.containsString(", element="));
        assertThat(actual, Matchers.containsString(", attributeType="));
        assertThat(actual, Matchers.endsWith("]"));
        assertEquals(expected, actual);

        // If the fields accept Strings, the values must be rendered unchanged.
        if (NAME.equals(stringOf(nameValue))) {
            assertThat(actual, Matchers.containsString("name=" + NAME));
        }
        if (ELEMENT_ID.equals(stringOf(elementValue))) {
            assertThat(actual, Matchers.containsString("element=" + ELEMENT_ID));
        }
    }

    private static ClassAttribute newInstance() {
        for (final Constructor<?> constructor : ClassAttribute.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                }
                return (ClassAttribute) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next declared constructor
            }
        }
        throw new AssertionError("No usable constructor found for " + ClassAttribute.class.getName());
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        if (type == char.class) {
            return Character.valueOf('\u0000');
        }
        if (type == String.class) {
            return "";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }

    private static void setValue(final Object target, final String fieldName, final Object value) {
        final Field field = findField(target.getClass(), fieldName);
        if (field == null || !field.getType().isInstance(value)) {
            return;
        }
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (RuntimeException | IllegalAccessException ignored) {
            // field cannot be written - keep the current value
        }
    }

    private static Object valueOf(final Object target, final String fieldName) {
        final Field field = findField(target.getClass(), fieldName);
        if (field == null) {
            return null;
        }
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (RuntimeException | IllegalAccessException ignored) {
            return null;
        }
    }

    private static Field findField(final Class<?> type, final String fieldName) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static String stringOf(final Object value) {
        return value == null ? "null" : value.toString();
    }
}
