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
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Tests {@link PropertyAccessorR4#toString()}.
 *
 * The implementation is:
 * <pre>
 *     &#64;Override
 *     public String toString() {
 *         return this.property.toString();
 *     }
 * </pre>
 * so the string representation of an accessor must be exactly the string
 * representation of the property it wraps.
 */
public class PropertyAccessorR4_toString_9_SBTest {

    /** Value used whenever the wrapped property may be represented by a String. */
    private static final String PROPERTY = "sampleProperty";

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR4 accessor = newPropertyAccessor();

        // The implementation delegates to "this.property", so make sure a property is present.
        Field propertyField = findField(PropertyAccessorR4.class, "property");
        assertNotNull("PropertyAccessorR4 must declare a 'property' field", propertyField);
        propertyField.setAccessible(true);

        Object property = propertyField.get(accessor);
        if (property == null) {
            property = valueFor(propertyField.getType());
            propertyField.set(accessor, property);
        }
        assertNotNull("the wrapped property must not be null", property);

        String expected = property.toString();
        String actual = accessor.toString();

        assertNotNull("toString() must not return null", actual);
        assertEquals("toString() must delegate to the wrapped property", expected, actual);
        assertThat(actual, Matchers.equalTo(expected));
    }

    /**
     * Creates an instance of the class under test by trying every declared
     * constructor with increasingly "richer" arguments until one succeeds.
     */
    private static PropertyAccessorR4 newPropertyAccessor() throws Exception {
        Constructor<?>[] constructors = PropertyAccessorR4.class.getDeclaredConstructors();
        for (int strategy = 0; strategy < 3; strategy++) {
            for (Constructor<?> constructor : constructors) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = argument(parameterTypes[i], strategy);
                }
                try {
                    constructor.setAccessible(true);
                    return (PropertyAccessorR4) constructor.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next constructor / next strategy
                }
            }
        }
        throw new AssertionError("Unable to create an instance of " + PropertyAccessorR4.class.getName());
    }

    /** Builds a single constructor argument; strategy 0 = nulls, 1 = Strings, 2 = anything usable. */
    private static Object argument(Class<?> type, int strategy) {
        if (type.isPrimitive()) {
            return primitiveDefault(type);
        }
        if (strategy == 0) {
            return null;
        }
        if (strategy == 1 && (type == Object.class || type.isAssignableFrom(String.class))) {
            return PROPERTY;
        }
        return valueFor(type);
    }

    /** Produces a non-null value that can be assigned to a field/parameter of the given type. */
    private static Object valueFor(Class<?> type) {
        if (type == Object.class || type.isAssignableFrom(String.class)) {
            return PROPERTY;
        }
        if (type.isInterface()) {
            return Proxy.newProxyInstance(classLoaderOf(type), new Class<?>[] { type }, new ToStringHandler());
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            // fall through to the mock based fallback
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Looks up a (possibly inherited) declared field by name. */
    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        return null;
    }

    private static Object primitiveDefault(Class<?> type) {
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

    private static ClassLoader classLoaderOf(Class<?> type) {
        ClassLoader classLoader = type.getClassLoader();
        return classLoader != null ? classLoader : PropertyAccessorR4_toString_9_SBTest.class.getClassLoader();
    }

    /** Invocation handler whose toString() reports the well known property value. */
    private static final class ToStringHandler implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("toString".equals(name)) {
                return PROPERTY;
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("equals".equals(name) && args != null && args.length == 1) {
                return Boolean.valueOf(proxy == args[0]);
            }
            Class<?> returnType = method.getReturnType();
            if (returnType.isPrimitive()) {
                return primitiveDefault(returnType);
            }
            return null;
        }
    }
}
