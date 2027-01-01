package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isRepeating()
// @Override
//     public boolean isRepeating() {
//         return (this.max > 1) || (this.max == Child.MAX_UNLIMITED);
//     }
public class ClassAttribute_isRepeating_2_SBTest {

    @Test
    public void testIsRepeating() throws Exception {
        // max > 1 -> repeating
        ClassAttribute attribute = createWithMax(2);
        assertTrue("A max greater than one must be repeating.", attribute.isRepeating());

        // max == 1 -> not repeating
        attribute = createWithMax(1);
        assertFalse("A max of exactly one must not be repeating.", attribute.isRepeating());

        // max == Child.MAX_UNLIMITED (0) -> repeating
        attribute = createWithMax(0);
        assertTrue("An unlimited max must be repeating.", attribute.isRepeating());
    }

    /**
     * Creates a ClassAttribute instance and forces its {@code max} field
     * to the supplied value so that {@link ClassAttribute#isRepeating()} can be
     * exercised deterministically.
     */
    private static ClassAttribute createWithMax(int max) throws Exception {
        ClassAttribute instance = constructInstance(max);
        assertNotNull("Could not create a ClassAttribute instance.", instance);

        Field maxField = findField(ClassAttribute.class, "max");
        assertNotNull("ClassAttribute (or a superclass) must declare a 'max' field.", maxField);
        maxField.setAccessible(true);
        setValue(maxField, instance, max);

        return instance;
    }

    /**
     * Builds a ClassAttribute through whichever declared constructor can be
     * satisfied (primitive defaults / empty collections / mocks). If no
     * constructor can be invoked successfully the instance is created without
     * running any constructor at all, which is sufficient for testing a simple
     * accessor such as {@code isRepeating()}.
     */
    private static ClassAttribute constructInstance(int max) throws Exception {
        Constructor<?>[] ctors = ClassAttribute.class.getDeclaredConstructors();
        Arrays.sort(ctors, new Comparator<Constructor<?>>() {
            public int compare(Constructor<?> a, Constructor<?> b) {
                return a.getParameterTypes().length - b.getParameterTypes().length;
            }
        });

        for (Constructor<?> ctor : ctors) {
            Class<?>[] params = ctor.getParameterTypes();
            Object[] args = new Object[params.length];
            for (int i = 0; i < params.length; i++) {
                args[i] = defaultValue(params[i], max);
            }

            try {
                ctor.setAccessible(true);
                Object created = ctor.newInstance(args);
                if (created instanceof ClassAttribute) {
                    return (ClassAttribute) created;
                }
            } catch (Throwable ignore) {
                // try the next constructor
            }
        }

        // Fallback 1: allocate the instance without invoking any constructor.
        ClassAttribute allocated = allocateWithoutConstructor();
        if (allocated != null) {
            return allocated;
        }

        // Fallback 2: a mock that delegates to the real implementation.
        return Mockito.mock(ClassAttribute.class, Mockito.withSettings()
                .defaultAnswer(Mockito.CALLS_REAL_METHODS));
    }

    /**
     * Produces a plausible argument value for the given parameter type.
     */
    private static Object defaultValue(Class<?> p, int max) {
        if (p == boolean.class) {
            return Boolean.FALSE;
        }
        if (p == byte.class) {
            return Byte.valueOf((byte) max);
        }
        if (p == short.class) {
            return Short.valueOf((short) max);
        }
        if (p == char.class) {
            return Character.valueOf((char) 0);
        }
        if (p == int.class) {
            return Integer.valueOf(max);
        }
        if (p == long.class) {
            return Long.valueOf((long) max);
        }
        if (p == float.class) {
            return Float.valueOf(0.0f);
        }
        if (p == double.class) {
            return Double.valueOf(0.0d);
        }
        if (p == String.class) {
            return "";
        }
        if (p == Object.class) {
            return new Object();
        }
        if (p == Class.class) {
            return Object.class;
        }
        if (p.isArray()) {
            return Array.newInstance(p.getComponentType(), 0);
        }
        if (p.isEnum()) {
            Object[] constants = p.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
            return null;
        }
        if (Collection.class.isAssignableFrom(p)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(p)) {
            return new HashMap<Object, Object>();
        }
        if (IMappedType.class.isAssignableFrom(p)) {
            try {
                return Mockito.mock(p);
            } catch (Throwable ignore) {
                return null;
            }
        }
        if (!Modifier.isAbstract(p.getModifiers()) || p.isInterface()) {
            try {
                return Mockito.mock(p);
            } catch (Throwable ignore) {
                return null;
            }
        }
        return null;
    }

    /**
     * Allocates a ClassAttribute without executing any constructor (uses
     * {@code sun.misc.Unsafe} when available). Returns {@code null} if this is
     * not possible in the current JVM.
     */
    private static ClassAttribute allocateWithoutConstructor() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            Object instance = allocateInstance.invoke(unsafe, ClassAttribute.class);
            if (instance instanceof ClassAttribute) {
                return (ClassAttribute) instance;
            }
        } catch (Throwable ignore) {
            // fall through
        }
        return null;
    }

    /**
     * Searches the given field name in the type itself and all of its
     * superclasses.
     */
    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Writes the supplied value into the field, respecting its declared type.
     */
    private static void setValue(Field field, Object target, int value) throws Exception {
        Class<?> type = field.getType();
        if (type == int.class) {
            field.setInt(target, value);
        } else if (type == long.class) {
            field.setLong(target, (long) value);
        } else if (type == short.class) {
            field.setShort(target, (short) value);
        } else if (type == byte.class) {
            field.setByte(target, (byte) value);
        } else if (type == Integer.class) {
            field.set(target, Integer.valueOf(value));
        } else {
            throw new IllegalStateException("Unsupported type for field 'max': " + type);
        }
    }
}
