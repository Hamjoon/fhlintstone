// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation
// public String toString()
public class ClassAttributeAnnotation_toString_1_STest {

    @Test
    public void testToString() throws Exception {
        ClassAttributeAnnotation annotation = newFixture();

        String result = annotation.toString();

        // toString() of a value carrying object must always deliver a usable representation
        assertNotNull("toString() must never return null", result);
        // and it has to be deterministic / idempotent for an unmodified instance
        assertEquals("toString() must return a stable representation", result, annotation.toString());
    }

    /**
     * Builds an instance of the class under test (using the constructor with the fewest
     * parameters) and fills every still unset state field with a harmless default value,
     * so that {@code toString()} can be evaluated on a completely initialised object.
     */
    private static ClassAttributeAnnotation newFixture() throws Exception {
        ClassAttributeAnnotation annotation = instantiate();
        initialiseState(annotation);
        return annotation;
    }

    private static ClassAttributeAnnotation instantiate() {
        Constructor<?>[] constructors = ClassAttributeAnnotation.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()));

        RuntimeException lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }
            try {
                return (ClassAttributeAnnotation) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException e) {
                lastFailure = new RuntimeException(
                        "Unable to create a ClassAttributeAnnotation instance", e);
            }
        }
        throw lastFailure != null ? lastFailure
                : new RuntimeException("No constructor available for ClassAttributeAnnotation");
    }

    private static void initialiseState(Object target) {
        for (Class<?> type = target.getClass();
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue;
                    }
                    Class<?> fieldType = field.getType();
                    if (fieldType == String.class) {
                        field.set(target, "");
                    } else if (Set.class.isAssignableFrom(fieldType)) {
                        field.set(target, new LinkedHashSet<Object>());
                    } else if (Collection.class.isAssignableFrom(fieldType)) {
                        field.set(target, new ArrayList<Object>());
                    } else if (Map.class.isAssignableFrom(fieldType)) {
                        field.set(target, new HashMap<String, Object>());
                    } else if (fieldType.isArray()) {
                        field.set(target, Array.newInstance(fieldType.getComponentType(), 0));
                    }
                } catch (IllegalAccessException ignored) {
                    // field is not writable - keep the value produced by the constructor
                }
            }
        }
    }

    private static Object sampleValue(Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return "";
            }
            if (type == List.class || type == Collection.class) {
                return new ArrayList<Object>();
            }
            if (type == Set.class) {
                return new LinkedHashSet<Object>();
            }
            if (type == Map.class) {
                return new HashMap<String, Object>();
            }
            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }
            if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                return (constants != null && constants.length > 0) ? constants[0] : null;
            }
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return ' ';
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
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
