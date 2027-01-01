// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR4B_toString_9_SBUTest {

    /** Marker value used whenever the backing property is a {@link String}. */
    private static final String PROPERTY_SAMPLE = "property-of-the-r4b-accessor";

    /** Sentinel telling the caller that no usable argument could be built. */
    private static final Object NO_VALUE = new Object();

    @Test
    public void testToString() throws Exception {
        final Class<?> accessorClass = PropertyAccessorR4B.class;

        // toString() simply forwards to the held property, so we need to know that property.
        final Field propertyField = findPropertyField(accessorClass);
        assertNotNull("PropertyAccessorR4B is expected to hold the property used by toString()", propertyField);
        propertyField.setAccessible(true);

        final Object accessor = instantiate(accessorClass, propertyField);
        assertNotNull("PropertyAccessorR4B could not be instantiated", accessor);

        final Object propertyValue = resolvePropertyValue(accessor, propertyField);
        assertNotNull("The property backing toString() must not be null", propertyValue);

        final String expected = propertyValue.toString();

        // toString() must return exactly the string representation of the property.
        assertThat(accessor.toString(), Matchers.is(expected));
        assertThat(accessor.toString(), Matchers.equalTo(String.valueOf(propertyField.get(accessor))));
    }

    /** Looks for a field named {@code property} (walking up the hierarchy), falling back to the first instance field. */
    private static Field findPropertyField(Class<?> type) {
        Field fallback = null;
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                if ("property".equals(field.getName())) {
                    return field;
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    /** Creates an instance using whichever declared constructor accepts the arguments we can build. */
    private static Object instantiate(Class<?> type, Field propertyField) throws Exception {
        final Object propertyValue = sampleValue(propertyField.getType());

        final Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt((Constructor<?> constructor) -> constructor.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];

            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                final Object argument = argumentFor(parameterTypes[i], propertyField.getType(), propertyValue);
                if (argument == NO_VALUE) {
                    resolvable = false;
                    break;
                }
                arguments[i] = argument;
            }
            if (!resolvable) {
                continue;
            }

            try {
                return constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        return allocateWithoutConstructor(type);
    }

    private static Object argumentFor(Class<?> parameterType, Class<?> propertyType, Object propertyValue) {
        if (propertyValue != null && parameterType.isInstance(propertyValue)) {
            return propertyValue;
        }
        if (parameterType == propertyType) {
            return propertyValue;
        }
        final Object sample = sampleValue(parameterType);
        if (sample != null) {
            return sample;
        }
        if (parameterType == void.class || parameterType == Void.class) {
            return null;
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        return NO_VALUE;
    }

    /** Builds a deterministic, printable value for the given type. */
    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return PROPERTY_SAMPLE;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 1);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 1);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('p');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(1.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(1.0d);
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Makes sure the property is populated so that {@code toString()} can be compared. */
    private static Object resolvePropertyValue(Object accessor, Field propertyField) throws Exception {
        Object value = propertyField.get(accessor);
        if (value == null) {
            final Object replacement = sampleValue(propertyField.getType());
            if (replacement != null) {
                try {
                    propertyField.set(accessor, replacement);
                    value = propertyField.get(accessor);
                } catch (Throwable ignored) {
                    // keep whatever the constructor produced
                }
            }
        }
        return value;
    }

    /** Last resort: allocate an instance without running any constructor. */
    private static Object allocateWithoutConstructor(Class<?> type) throws Exception {
        final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        final Object unsafe = theUnsafe.get(null);
        final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        return allocateInstance.invoke(unsafe, type);
    }
}
