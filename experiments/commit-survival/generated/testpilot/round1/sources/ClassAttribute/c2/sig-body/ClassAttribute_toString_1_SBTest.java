package de.fhlintstone.generator.structuredefinition.code;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ClassAttribute_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        ClassAttribute attribute = createAttribute();

        Field nameField = findField("name");
        Field elementField = findField("elementId");
        Field attributeTypeField = findField("attributeType");

        assignSampleValue(nameField, attribute, "userId");
        assignSampleValue(elementField, attribute, "element-1");
        assignSampleValue(attributeTypeField, attribute, "String");

        String actual = attribute.toString();
        assertNotNull("toString() must never return null", actual);

        if (nameField == null || elementField == null || attributeTypeField == null) {
            // Fall back to checking the general shape of the representation.
            assertTrue("Unexpected representation: " + actual, actual.startsWith("ClassAttribute [name="));
            assertTrue("Unexpected representation: " + actual, actual.endsWith("]"));
            return;
        }

        String expected = "ClassAttribute [name=" + currentValue(nameField, attribute)
                + ", element=" + currentValue(elementField, attribute)
                + ", attributeType=" + currentValue(attributeTypeField, attribute) + "]";

        assertEquals(expected, actual);
    }

    /**
     * Creates an instance of {@link ClassAttribute} by using the first constructor that can be
     * satisfied with sample values (this keeps the test independent of the concrete signature).
     */
    private static ClassAttribute createAttribute() throws Exception {
        List<Constructor<?>> constructors = Arrays.asList(ClassAttribute.class.getDeclaredConstructors());
        constructors.sort((left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }
            try {
                return (ClassAttribute) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }
        throw new AssertionError("No usable constructor found for ClassAttribute");
    }

    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return "sample";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == int.class || type == Integer.class) {
            return 1;
        }
        if (type == long.class || type == Long.class) {
            return 1L;
        }
        if (type == double.class || type == Double.class) {
            return 1.0d;
        }
        if (type == float.class || type == Float.class) {
            return 1.0f;
        }
        if (type == short.class || type == Short.class) {
            return (short) 1;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 1;
        }
        if (type == char.class || type == Character.class) {
            return 'x';
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
        }
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception exception) {
            return null;
        }
    }

    private static Field findField(String name) {
        Class<?> type = ClassAttribute.class;
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException exception) {
                type = type.getSuperclass();
            } catch (RuntimeException exception) {
                return null;
            }
        }
        return null;
    }

    private static void assignSampleValue(Field field, Object target, String preferred) throws Exception {
        if (field == null) {
            return;
        }
        Class<?> type = field.getType();
        Object value;
        if (type == String.class || type == CharSequence.class || type == Object.class) {
            value = preferred;
        } else if (type == int.class || type == Integer.class) {
            value = 42;
        } else if (type == long.class || type == Long.class) {
            value = 42L;
        } else if (type == boolean.class || type == Boolean.class) {
            value = Boolean.TRUE;
        } else if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants.length == 0) {
                return;
            }
            value = constants[0];
        } else {
            return;
        }
        field.set(target, value);
    }

    private static Object currentValue(Field field, Object target) throws Exception {
        return field == null ? null : field.get(target);
    }
}
