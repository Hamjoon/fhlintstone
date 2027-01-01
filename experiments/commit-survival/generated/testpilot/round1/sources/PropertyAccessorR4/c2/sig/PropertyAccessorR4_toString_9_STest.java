// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String toString()
public class PropertyAccessorR4_toString_9_STest {

    private static final int MAX_COMBINATIONS = 32;

    @Test
    public void testToString() {
        PropertyAccessorR4 accessor = newPropertyAccessor();

        String result = accessor.toString();

        // toString() must always deliver a usable representation ...
        assertThat("toString() must return a value", result, Matchers.notNullValue());
        // ... and it must be stable for the very same instance.
        assertEquals("toString() must return the same value for repeated calls",
                result, accessor.toString());
    }

    /**
     * Creates a PropertyAccessorR4 instance without knowing the exact constructor
     * signature: the shortest constructor is preferred and every parameter is filled
     * with a sensible placeholder value (mocks for interfaces, samples for primitives,
     * strings, enums, ...).
     */
    private static PropertyAccessorR4 newPropertyAccessor() {
        Object instance = createInstance(PropertyAccessorR4.class);
        assertTrue("Created object must be a PropertyAccessorR4",
                instance instanceof PropertyAccessorR4);
        return (PropertyAccessorR4) instance;
    }

    private static Object createInstance(Class<?> type) {
        Object instance = createViaConstructor(type);
        if (instance != null) {
            return instance;
        }
        instance = createViaFactoryMethod(type);
        if (instance != null) {
            return instance;
        }
        instance = createViaStaticField(type);
        if (instance != null) {
            return instance;
        }
        throw new IllegalStateException("Could not create an instance of " + type.getName());
    }

    private static Object createViaConstructor(Class<?> type) {
        List<Constructor<?>> constructors = new ArrayList<>(Arrays.asList(type.getDeclaredConstructors()));
        constructors.sort((first, second) ->
                Integer.compare(first.getParameterCount(), second.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
            } catch (RuntimeException ignored) {
                // continue with the remaining constructors
            }
            for (Object[] arguments : argumentCombinations(constructor.getParameterTypes())) {
                try {
                    return constructor.newInstance(arguments);
                } catch (ReflectiveOperationException | LinkageError error) {
                    // try the next combination
                }
            }
        }
        return null;
    }

    private static Object createViaFactoryMethod(Class<?> type) {
        for (Method method : type.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())
                    || method.getParameterTypes().length != 0
                    || !type.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            try {
                method.setAccessible(true);
                Object value = method.invoke(null);
                if (type.isInstance(value)) {
                    return value;
                }
            } catch (ReflectiveOperationException | LinkageError error) {
                // try the next candidate
            }
        }
        return null;
    }

    private static Object createViaStaticField(Class<?> type) {
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || !type.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                field.setAccessible(true);
                Object value = field.get(null);
                if (type.isInstance(value)) {
                    return value;
                }
            } catch (ReflectiveOperationException | LinkageError error) {
                // try the next candidate
            }
        }
        return null;
    }

    private static List<Object[]> argumentCombinations(Class<?>[] parameterTypes) {
        List<Object[]> combinations = new ArrayList<>();
        collectArguments(parameterTypes, 0, new ArrayList<Object>(), combinations);
        return combinations;
    }

    private static void collectArguments(Class<?>[] parameterTypes, int index,
                                         List<Object> current, List<Object[]> combinations) {
        if (combinations.size() >= MAX_COMBINATIONS) {
            return;
        }
        if (index == parameterTypes.length) {
            combinations.add(current.toArray());
            return;
        }
        for (Object candidate : candidates(parameterTypes[index])) {
            current.add(candidate);
            collectArguments(parameterTypes, index + 1, current, combinations);
            current.remove(current.size() - 1);
        }
    }

    private static List<Object> candidates(Class<?> parameterType) {
        List<Object> candidates = new ArrayList<>();
        if (parameterType == String.class) {
            candidates.add("property");
        } else if (parameterType == boolean.class || parameterType == Boolean.class) {
            candidates.add(Boolean.FALSE);
        } else if (parameterType == int.class || parameterType == Integer.class) {
            candidates.add(Integer.valueOf(0));
        } else if (parameterType == long.class || parameterType == Long.class) {
            candidates.add(Long.valueOf(0L));
        } else if (parameterType == double.class || parameterType == Double.class) {
            candidates.add(Double.valueOf(0.0d));
        } else if (parameterType == float.class || parameterType == Float.class) {
            candidates.add(Float.valueOf(0.0f));
        } else if (parameterType == short.class || parameterType == Short.class) {
            candidates.add(Short.valueOf((short) 0));
        } else if (parameterType == byte.class || parameterType == Byte.class) {
            candidates.add(Byte.valueOf((byte) 0));
        } else if (parameterType == char.class || parameterType == Character.class) {
            candidates.add(Character.valueOf(' '));
        } else if (parameterType == Class.class) {
            candidates.add(Object.class);
        } else if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            if (constants != null && constants.length > 0) {
                candidates.add(constants[0]);
            }
        } else if (parameterType.isInterface()) {
            try {
                candidates.add(Mockito.mock(parameterType));
            } catch (RuntimeException ignored) {
                // fall back to null below
            }
        }
        candidates.add(null);
        return candidates;
    }
}
