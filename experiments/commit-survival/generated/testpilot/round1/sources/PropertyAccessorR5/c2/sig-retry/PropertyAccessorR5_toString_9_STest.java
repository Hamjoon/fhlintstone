// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String toString()
public class PropertyAccessorR5_toString_9_STest {

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR5 accessor = newPropertyAccessor();

        String result = accessor.toString();

        assertThat("PropertyAccessorR5#toString() must not return null",
                result, Matchers.notNullValue());
        assertNotNull("PropertyAccessorR5#toString() must not return null", result);
        assertFalse("PropertyAccessorR5#toString() must not return an empty string",
                result.isEmpty());
    }

    /**
     * Creates a usable {@link PropertyAccessorR5} instance without depending on one
     * special constructor signature: every public constructor is tried (the one with
     * the fewest parameters first) and the first instance whose {@code toString()}
     * delivers a usable value is used. Every still unset field is filled with a
     * sensible placeholder beforehand, so that {@code toString()} never dereferences
     * a {@code null} collaborator (e.g. the wrapped {@code Property}). As a last
     * resort a real-method mock with initialised fields is returned.
     */
    private static PropertyAccessorR5 newPropertyAccessor() throws Exception {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>(
                Arrays.asList(PropertyAccessorR5.class.getConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                PropertyAccessorR5 accessor = (PropertyAccessorR5) constructor
                        .newInstance(argumentsFor(constructor.getParameterTypes()));
                initializeUnsetFields(accessor);
                String value = accessor.toString();
                if (value != null && !value.isEmpty()) {
                    return accessor;
                }
            } catch (Exception | LinkageError ignored) {
                // try the next candidate constructor
            }
        }

        PropertyAccessorR5 fallback =
                Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        initializeUnsetFields(fallback);
        return fallback;
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = valueFor(parameterTypes[i]);
        }
        return arguments;
    }

    /**
     * Fills every instance field of the {@link PropertyAccessorR5} hierarchy that is
     * still {@code null} with a placeholder value, so that {@code toString()} cannot
     * run into a {@code NullPointerException}.
     */
    private static void initializeUnsetFields(final Object target) {
        if (target == null) {
            return;
        }
        for (Class<?> type = PropertyAccessorR5.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                try {
                    if (Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        Object value = valueFor(field.getType());
                        if (value != null) {
                            field.set(target, value);
                        }
                    }
                } catch (Exception | LinkageError ignored) {
                    // leave the field untouched
                }
            }
        }
    }

    private static Object valueFor(final Class<?> type) {
        if (type == String.class || type == CharSequence.class) {
            return "property";
        }
        if (type == Object.class) {
            return new Object();
        }
        if (type == Class.class) {
            return String.class;
        }
        if (type == IAccessorCache.class) {
            return Mockito.mock(IAccessorCache.class);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isInterface()) {
            try {
                return Mockito.mock(type);
            } catch (Exception | LinkageError ignored) {
                return null;
            }
        }
        return instantiate(type);
    }

    /**
     * Creates a real instance of a model type (e.g. {@code org.hl7.fhir.r5.model.Property})
     * through its no-argument constructor, so that the accessor works with a live object
     * instead of {@code null}.
     */
    private static Object instantiate(final Class<?> type) {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception | LinkageError ignored) {
            return null;
        }
    }
}
