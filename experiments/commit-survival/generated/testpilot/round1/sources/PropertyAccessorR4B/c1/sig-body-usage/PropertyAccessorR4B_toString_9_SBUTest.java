// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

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

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR4B fixture = newFixture();
        assertNotNull("PropertyAccessorR4B could not be instantiated", fixture);

        Field propertyField = findField(PropertyAccessorR4B.class, "property");
        assertNotNull("PropertyAccessorR4B declares no field named 'property'", propertyField);
        propertyField.setAccessible(true);

        Object property = propertyField.get(fixture);
        if (property == null) {
            property = valueOf(propertyField.getType());
            propertyField.set(fixture, property);
        }

        String result = fixture.toString();

        assertThat("toString() must not return null", result, Matchers.notNullValue());
        assertThat("toString() must delegate to property.toString()", result,
                Matchers.equalTo(String.valueOf(property)));
    }

    private static PropertyAccessorR4B newFixture() {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            if (chosen == null || candidate.getParameterCount() < chosen.getParameterCount()) {
                chosen = candidate;
            }
        }

        if (chosen != null) {
            try {
                chosen.setAccessible(true);
                Class<?>[] parameterTypes = chosen.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = argumentValue(parameterTypes[i]);
                }
                return (PropertyAccessorR4B) chosen.newInstance(arguments);
            } catch (Throwable ignored) {
                // fall back to allocating the instance without running any constructor
            }
        }

        return allocateWithoutConstructor();
    }

    private static PropertyAccessorR4B allocateWithoutConstructor() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (PropertyAccessorR4B) allocateInstance.invoke(unsafe, PropertyAccessorR4B.class);
        } catch (Throwable t) {
            throw new IllegalStateException("Unable to instantiate PropertyAccessorR4B", t);
        }
    }

    private static Object argumentValue(Class<?> type) {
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
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        Object mock = mockOrNull(type);
        return mock != null ? mock : null;
    }

    private static Object valueOf(Class<?> type) {
        Object mock = mockOrNull(type);
        if (mock != null) {
            return mock;
        }
        if (type == String.class) {
            return "property";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable t) {
            throw new IllegalStateException("Unable to create a value of type " + type, t);
        }
    }

    private static Object mockOrNull(Class<?> type) {
        if (type.isPrimitive() || type.isArray() || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
