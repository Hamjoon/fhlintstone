// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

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
            } catch (ReflectiveOperationException | RuntimeException e) {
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
                    // Build a value that really matches the declared field type
                    // (e.g. an empty ImmutableMap instead of a plain HashMap) so that
                    // even final fields can safely be filled.
                    Object value = emptyValueFor(field.getType());
                    if (value == null || !field.getType().isInstance(value)) {
                        continue;
                    }
                    field.set(target, value);
                } catch (IllegalAccessException | RuntimeException ignored) {
                    // field is not writable - keep the value produced by the constructor
                }
            }
        }
    }

    private static Object sampleValue(Class<?> type) {
        return emptyValueFor(type);
    }

    /**
     * Creates a harmless, empty value for the given type. Works for primitives, arrays,
     * enums, wrappers, interfaces (List/Set/Map/...) and concrete collection classes such
     * as Guava's immutable collections (via their factory methods or builders).
     */
    private static Object emptyValueFor(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type.isPrimitive()) {
            return primitiveDefault(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type == String.class) {
            return "";
        }
        if (type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == Double.class) {
            return Double.valueOf(0d);
        }

        if (type.isInterface()) {
            if (SortedSet.class.isAssignableFrom(type)) {
                return new TreeSet<Object>();
            }
            if (Set.class.isAssignableFrom(type)) {
                return new LinkedHashSet<Object>();
            }
            if (SortedMap.class.isAssignableFrom(type)) {
                return new TreeMap<String, Object>();
            }
            if (Map.class.isAssignableFrom(type)) {
                return new HashMap<String, Object>();
            }
            if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
                return new ArrayList<Object>();
            }
            return null;
        }

        // concrete class: try a (possibly private) no-arg constructor
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();
            if (type.isInstance(instance)) {
                return instance;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // fall through to the factory / builder based strategies
        }

        Object fromFactory = invokeStaticFactory(type);
        if (fromFactory != null) {
            return fromFactory;
        }

        return invokeBuilder(type);
    }

    private static Object invokeStaticFactory(Class<?> type) {
        List<Method> candidates = new ArrayList<Method>();
        collectZeroArgStaticMethods(type, candidates);
        Collections.sort(candidates, new Comparator<Method>() {
            @Override
            public int compare(Method left, Method right) {
                return Integer.compare(factoryScore(left.getName()), factoryScore(right.getName()));
            }
        });

        for (Method method : candidates) {
            try {
                method.setAccessible(true);
                Object result = method.invoke(null);
                if (result != null && type.isInstance(result)) {
                    return result;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static void collectZeroArgStaticMethods(Class<?> type, List<Method> target) {
        for (Method method : type.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && method.getParameterCount() == 0
                    && type.isAssignableFrom(method.getReturnType())) {
                target.add(method);
            }
        }
        Class<?> superclass = type.getSuperclass();
        if (superclass != null && superclass != Object.class) {
            collectZeroArgStaticMethods(superclass, target);
        }
    }

    private static int factoryScore(String name) {
        if (name == null) {
            return 100;
        }
        String lower = name.toLowerCase();
        if (lower.equals("of") || lower.startsWith("of")) {
            return 0;
        }
        if (lower.startsWith("empty")) {
            return 1;
        }
        if (lower.startsWith("new")) {
            return 2;
        }
        if (lower.startsWith("create") || lower.startsWith("build") || lower.startsWith("get")) {
            return 3;
        }
        return 4;
    }

    private static Object invokeBuilder(Class<?> type) {
        try {
            Method builderMethod = null;
            for (Method method : type.getDeclaredMethods()) {
                if (Modifier.isStatic(method.getModifiers())
                        && method.getParameterCount() == 0
                        && method.getName().toLowerCase().contains("builder")) {
                    builderMethod = method;
                    break;
                }
            }
            if (builderMethod == null) {
                return null;
            }
            builderMethod.setAccessible(true);
            Object builder = builderMethod.invoke(null);
            if (builder == null) {
                return null;
            }
            Method build = builder.getClass().getMethod("build");
            Object result = build.invoke(builder);
            if (result != null && type.isInstance(result)) {
                return result;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // no builder support for this type
        }
        return null;
    }

    private static Object primitiveDefault(Class<?> type) {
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
