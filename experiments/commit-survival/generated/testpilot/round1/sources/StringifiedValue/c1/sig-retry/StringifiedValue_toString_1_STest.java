// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

// de.fhlintstone.accessors.model.StringifiedValue
// public String toString()
public class StringifiedValue_toString_1_STest {

    private static final String PAYLOAD = "stringified-value";

    /** Marker telling the caller that a parameter could not be filled sensibly. */
    private static final Object UNRESOLVABLE = new Object();

    @Test
    public void testToString() throws Exception {
        StringifiedValue stringifiedValue = newInstance(PAYLOAD);
        assertNotNull(stringifiedValue);

        String actual = stringifiedValue.toString();

        // toString() must never return null ...
        assertThat(actual, notNullValue());
        // ... it must render the wrapped value ...
        assertThat(actual, containsString(PAYLOAD));
        // ... and it has to be stable/repeatable for the same instance.
        assertEquals(actual, stringifiedValue.toString());
    }

    /**
     * Builds a {@link StringifiedValue} holding {@code payload} without binding the test to one
     * concrete construction API: any declared constructor (cheapest signature first, arguments
     * synthesised from the parameter types), any static factory method, an enum constant or - as
     * a last resort - an instance allocated without running a constructor followed by injecting
     * the payload into the matching fields.
     */
    private static StringifiedValue newInstance(String payload) throws Exception {
        Class<?> type = StringifiedValue.class;
        List<String> problems = new ArrayList<String>();

        // 1) declared constructors, smallest parameter list first
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length);
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Object[] args = argumentsFor(constructor.getParameterTypes(),
                        constructor.isVarArgs(), payload);
                if (args == null) {
                    problems.add(constructor.toGenericString() + " -> no arguments resolvable");
                    continue;
                }
                return (StringifiedValue) constructor.newInstance(args);
            } catch (Exception e) {
                problems.add(constructor.toGenericString() + " -> " + e);
            }
        }

        // 2) static factory methods returning a StringifiedValue
        for (Method method : type.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (!type.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            try {
                method.setAccessible(true);
                Object[] args = argumentsFor(method.getParameterTypes(), method.isVarArgs(), payload);
                if (args == null) {
                    problems.add(method.toGenericString() + " -> no arguments resolvable");
                    continue;
                }
                Object result = method.invoke(null, args);
                if (result instanceof StringifiedValue) {
                    return (StringifiedValue) result;
                }
                problems.add(method.toGenericString() + " -> returned " + result);
            } catch (Exception e) {
                problems.add(method.toGenericString() + " -> " + e);
            }
        }

        // 3) enum constants (enums always have a private, non-invocable constructor)
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                StringifiedValue instance = (StringifiedValue) constants[0];
                injectPayload(instance, payload);
                return instance;
            }
        }

        // 4) allocate without a constructor and inject the payload into the fields
        StringifiedValue allocated = allocate(type);
        if (allocated != null) {
            injectPayload(allocated, payload);
            return allocated;
        }

        throw new IllegalStateException("Could not create an instance of " + type.getName()
                + "; tried: " + problems);
    }

    /** Synthesises an argument array for the given parameter types or returns {@code null}. */
    private static Object[] argumentsFor(Class<?>[] parameterTypes, boolean varArgs, String payload) {
        Object[] args = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];

            if (varArgs && i == parameterTypes.length - 1) {
                Class<?> componentType = parameterType.getComponentType();
                Object value = valueFor(componentType, payload);
                if (value == UNRESOLVABLE) {
                    return null;
                }
                Object array = Array.newInstance(componentType, 1);
                Array.set(array, 0, value);
                args[i] = array;
                continue;
            }

            Object value = valueFor(parameterType, payload);
            if (value == UNRESOLVABLE) {
                return null;
            }
            args[i] = value;
        }

        return args;
    }

    /** Best effort value for a single parameter type, {@link #UNRESOLVABLE} if impossible. */
    private static Object valueFor(Class<?> parameterType, String payload) {
        if (parameterType == String.class
                || parameterType == Object.class
                || CharSequence.class.isAssignableFrom(parameterType)) {
            return payload;
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class || parameterType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class || parameterType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return Float.valueOf(0f);
        }
        if (parameterType == double.class || parameterType == Double.class) {
            return Double.valueOf(0d);
        }
        if (parameterType == char.class || parameterType == Character.class) {
            return Character.valueOf('v');
        }
        if (parameterType == Class.class) {
            return String.class;
        }
        if (Optional.class.isAssignableFrom(parameterType)) {
            return Optional.empty();
        }
        if (List.class.isAssignableFrom(parameterType)) {
            return Collections.emptyList();
        }
        if (Set.class.isAssignableFrom(parameterType)) {
            return Collections.emptySet();
        }
        if (Map.class.isAssignableFrom(parameterType)) {
            return Collections.emptyMap();
        }
        if (Collection.class.isAssignableFrom(parameterType)) {
            return Collections.emptyList();
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }

        // enclosing instances / simple collaborators with a usable no-arg constructor
        try {
            Constructor<?> nested = parameterType.getDeclaredConstructor();
            nested.setAccessible(true);
            return nested.newInstance();
        } catch (Exception ignored) {
            return UNRESOLVABLE;
        }
    }

    /** Writes the payload into every instance field that can hold it. */
    private static void injectPayload(Object target, String payload) {
        for (Class<?> current = target.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {

            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (!(fieldType == String.class
                        || fieldType == Object.class
                        || CharSequence.class.isAssignableFrom(fieldType))) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, payload);
                } catch (Exception ignored) {
                    // field stays untouched, next candidate follows
                }
            }
        }
    }

    /** Creates an instance bypassing every declared constructor, or returns {@code null}. */
    private static StringifiedValue allocate(Class<?> type) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (StringifiedValue) allocateInstance.invoke(unsafe, type);
        } catch (Throwable ignored) {
            // fall through to the reflection factory based approach
        }

        try {
            Class<?> factoryClass = Class.forName("sun.reflect.ReflectionFactory");
            Method getReflectionFactory = factoryClass.getDeclaredMethod("getReflectionFactory");
            getReflectionFactory.setAccessible(true);
            Object factory = getReflectionFactory.invoke(null);

            Method newConstructorForSerialization = factoryClass.getDeclaredMethod(
                    "newConstructorForSerialization", Class.class, Constructor.class);
            newConstructorForSerialization.setAccessible(true);

            Constructor<?>[] declared = type.getDeclaredConstructors();
            Constructor<?> seed = declared.length > 0 ? declared[0] : null;

            Constructor<?> serializing =
                    (Constructor<?>) newConstructorForSerialization.invoke(factory, type, seed);
            serializing.setAccessible(true);
            return (StringifiedValue) serializing.newInstance(new Object[serializing.getParameterTypes().length]);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
