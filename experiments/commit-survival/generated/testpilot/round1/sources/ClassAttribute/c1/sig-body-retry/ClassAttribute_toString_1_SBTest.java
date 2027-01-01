package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public String toString()
// @Override
//     public String toString() {
//         return "ClassAttribute [name=" + this.name + ", element=" + this.elementId + ", attributeType="
//                 + this.attributeType + "]";
//     }
public class ClassAttribute_toString_1_SBTest {

    private static final String NAME = "myName";
    private static final String ATTRIBUTE_TYPE = "myAttributeType";

    @Test
    public void testToString() throws Exception {
        ClassAttribute classAttribute = newClassAttribute();

        // Put the attribute into a well known state.
        setFieldValue(classAttribute, "name", NAME);

        // The declared type of "attributeType" / "elementId" is not necessarily a String,
        // therefore a fitting value is used and the value really stored in the field is
        // used to build the expected result.
        String attributeType = textOf(setFieldValueAdaptive(classAttribute, "attributeType", ATTRIBUTE_TYPE));
        String elementId = textOf(setFieldValueAdaptive(classAttribute, "elementId", null));

        String result = classAttribute.toString();

        assertNotNull("toString() must not return null", result);

        // The result has to follow the documented format.
        assertThat(result, Matchers.startsWith("ClassAttribute [name=" + NAME + ", element="));
        assertThat(result, Matchers.containsString(", element="));
        assertThat(result, Matchers.containsString(", attributeType="));
        assertThat(result, Matchers.endsWith(", attributeType=" + attributeType + "]"));

        assertEquals("ClassAttribute [name=" + NAME + ", element=" + elementId + ", attributeType=" + attributeType
                + "]", result);
    }

    /**
     * Creates an instance of the class under test without depending on one special
     * constructor signature.
     */
    private static ClassAttribute newClassAttribute() throws Exception {
        Exception lastFailure = null;
        for (Constructor<?> constructor : ClassAttribute.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }
            try {
                return (ClassAttribute) constructor.newInstance(arguments);
            } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
                lastFailure = e;
            }
        }
        throw new IllegalStateException("Could not create an instance of " + ClassAttribute.class.getName(),
                lastFailure);
    }

    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type == IMappedType.class) {
            return Mockito.mock(IMappedType.class);
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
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
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        return null;
    }

    private static void setFieldValue(ClassAttribute target, String fieldName, Object value) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);
        if (value == null && field.getType().isPrimitive()) {
            return;
        }
        if (value != null && !isCompatible(field.getType(), value)) {
            return;
        }
        field.set(target, value);
    }

    /**
     * Sets the given field, no matter which type the field really has. The value which is
     * really stored in the field afterwards is returned.
     */
    private static Object setFieldValueAdaptive(ClassAttribute target, String fieldName, Object preferredValue)
            throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);

        Object value = preferredValue;
        if (value != null && !isCompatible(field.getType(), value)) {
            // The preferred value does not fit the field, so a value of the right type is used.
            value = sampleForFieldType(field.getType());
        }
        if (value == null && field.getType().isPrimitive()) {
            value = defaultValue(field.getType());
        }

        try {
            field.set(target, value);
        } catch (IllegalAccessException | IllegalArgumentException e) {
            // Keep the current value of the field.
        }
        return field.get(target);
    }

    private static Object sampleForFieldType(Class<?> type) {
        if (type == String.class) {
            return ATTRIBUTE_TYPE;
        }
        if (type == IMappedType.class) {
            return Mockito.mock(IMappedType.class);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isPrimitive()) {
            return defaultValue(type);
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        return null;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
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
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static boolean isCompatible(Class<?> fieldType, Object value) {
        if (fieldType.isPrimitive()) {
            Class<?> wrapper = wrapperOf(fieldType);
            return wrapper != null && wrapper.isInstance(value);
        }
        return fieldType.isAssignableFrom(value.getClass());
    }

    private static Class<?> wrapperOf(Class<?> primitiveType) {
        if (primitiveType == boolean.class) {
            return Boolean.class;
        }
        if (primitiveType == byte.class) {
            return Byte.class;
        }
        if (primitiveType == short.class) {
            return Short.class;
        }
        if (primitiveType == char.class) {
            return Character.class;
        }
        if (primitiveType == int.class) {
            return Integer.class;
        }
        if (primitiveType == long.class) {
            return Long.class;
        }
        if (primitiveType == float.class) {
            return Float.class;
        }
        if (primitiveType == double.class) {
            return Double.class;
        }
        return null;
    }

    private static String textOf(Object value) {
        return String.valueOf(value);
    }

    private static Field findField(Class<?> type, String fieldName) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
