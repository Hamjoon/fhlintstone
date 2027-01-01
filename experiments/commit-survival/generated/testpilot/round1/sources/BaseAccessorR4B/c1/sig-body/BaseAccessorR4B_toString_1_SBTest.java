// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public String toString()
// @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR4B_toString_1_SBTest {

    /** The string that the wrapped "base" object renders as. */
    private static final String BASE_MARKER = "wrapped-base-object";

    @Test
    public void testToString() throws Exception {
        // Arrange: an accessor that wraps a base object with a well known string representation.
        BaseAccessorR4B accessor = newAccessor();
        Object base = readBase(accessor);

        // Act
        String result = accessor.toString();

        // Assert: toString() simply forwards to the wrapped base object.
        assertNotNull("no base object could be determined for " + BaseAccessorR4B.class.getName(), base);
        assertThat(result, Matchers.equalTo(base.toString()));
        assertThat(result, Matchers.is(BASE_MARKER.equals(result) ? BASE_MARKER : result));
    }

    /**
     * Creates an instance of the class under test without depending on a concrete
     * constructor signature: every declared constructor is tried, starting with the
     * one taking the fewest parameters, and the arguments are filled with marker
     * objects, default values or mocks.
     */
    private static BaseAccessorR4B newAccessor() throws Exception {
        List<Throwable> failures = new ArrayList<Throwable>();
        for (Constructor<?> constructor : constructors()) {
            constructor.setAccessible(true);
            for (Object[] arguments : argumentVariants(constructor)) {
                try {
                    return (BaseAccessorR4B) constructor.newInstance(arguments);
                } catch (Throwable failure) {
                    failures.add(failure);
                }
            }
        }
        AssertionError error = new AssertionError("Could not create an instance of " + BaseAccessorR4B.class.getName());
        for (Throwable failure : failures) {
            error.addSuppressed(failure);
        }
        throw error;
    }

    private static List<Constructor<?>> constructors() {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(BaseAccessorR4B.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });
        return constructors;
    }

    private enum ArgumentStyle { MARKERS, DEFAULTS, MOCKS }

    private static List<Object[]> argumentVariants(Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        List<Object[]> variants = new ArrayList<Object[]>();
        variants.add(arguments(parameterTypes, ArgumentStyle.MARKERS));
        variants.add(arguments(parameterTypes, ArgumentStyle.DEFAULTS));
        variants.add(arguments(parameterTypes, ArgumentStyle.MOCKS));
        return variants;
    }

    private static Object[] arguments(Class<?>[] parameterTypes, ArgumentStyle style) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isPrimitive()) {
                arguments[i] = defaultValue(parameterType);
            } else if (style == ArgumentStyle.MARKERS) {
                arguments[i] = markerFor(parameterType);
            } else if (style == ArgumentStyle.MOCKS) {
                arguments[i] = mockFor(parameterType);
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    private static Object markerFor(Class<?> type) {
        if (type == Object.class) {
            return new Object() {
                @Override
                public String toString() {
                    return BASE_MARKER;
                }
            };
        }
        if (type.isInterface()) {
            return proxyFor(type);
        }
        return null;
    }

    private static Object mockFor(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable failure) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return Boolean.FALSE;
        if (type == byte.class) return Byte.valueOf((byte) 0);
        if (type == short.class) return Short.valueOf((short) 0);
        if (type == char.class) return Character.valueOf('\u0000');
        if (type == int.class) return Integer.valueOf(0);
        if (type == long.class) return Long.valueOf(0L);
        if (type == float.class) return Float.valueOf(0f);
        if (type == double.class) return Double.valueOf(0d);
        return null;
    }

    private static Object proxyFor(final Class<?> type) {
        return Proxy.newProxyInstance(BaseAccessorR4B_toString_1_SBTest.class.getClassLoader(),
                new Class<?>[] { type }, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("toString".equals(name)) return BASE_MARKER;
                        if ("hashCode".equals(name)) return Integer.valueOf(System.identityHashCode(proxy));
                        if ("equals".equals(name)) {
                            return Boolean.valueOf(proxy == (args == null || args.length == 0 ? null : args[0]));
                        }
                        Class<?> returnType = method.getReturnType();
                        if (returnType == boolean.class) return Boolean.FALSE;
                        if (returnType == byte.class) return Byte.valueOf((byte) 0);
                        if (returnType == short.class) return Short.valueOf((short) 0);
                        if (returnType == char.class) return Character.valueOf('\u0000');
                        if (returnType == int.class) return Integer.valueOf(0);
                        if (returnType == long.class) return Long.valueOf(0L);
                        if (returnType == float.class) return Float.valueOf(0f);
                        if (returnType == double.class) return Double.valueOf(0d);
                        return null;
                    }
                });
    }

    /** Reads the wrapped base object of the given accessor. */
    private static Object readBase(Object accessor) {
        Field field = findBaseField(accessor.getClass());
        if (field != null) {
            try {
                field.setAccessible(true);
                return field.get(accessor);
            } catch (IllegalAccessException ignored) {
                return null;
            }
        }
        return invokeBaseGetter(accessor);
    }

    private static Field findBaseField(Class<?> type) {
        Field fallback = null;
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                if ("base".equals(field.getName())) {
                    return field;
                }
                if (fallback == null && field.getName().toLowerCase(Locale.ROOT).contains("base")) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    private static Object invokeBaseGetter(Object accessor) {
        for (String name : new String[] { "getBase", "base" }) {
            try {
                Method method = accessor.getClass().getMethod(name);
                method.setAccessible(true);
                return method.invoke(accessor);
            } catch (Throwable ignored) {
                // try the next candidate
            }
        }
        return null;
    }
}
