// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getTypeCode()
// @Override
//     public String getTypeCode() {
//         return this.property.getTypeCode();
//     }
public class PropertyAccessorR4B_getTypeCode_2_SBTest {

    /** The type code the wrapped property is supposed to hand out. */
    private static final String EXPECTED_TYPE_CODE = "Patient";

    @Test
    public void testGetTypeCode() throws Throwable {
        // getTypeCode() simply delegates to the wrapped property, therefore the
        // property held by the accessor has to be replaced by a controllable stub.
        Field propertyField = findField(PropertyAccessorR4B.class, "property");
        assertNotNull("PropertyAccessorR4B is expected to provide a 'property' field", propertyField);
        propertyField.setAccessible(true);

        final Class<?> propertyType = propertyField.getType();
        Object property = newPropertyStub(propertyType);

        PropertyAccessorR4B accessor = newAccessor(property, propertyType);
        assertNotNull("Unable to create a PropertyAccessorR4B instance", accessor);

        // make sure the accessor really works on the stubbed property
        propertyField.set(accessor, property);

        String typeCode = accessor.getTypeCode();

        assertThat(typeCode, Matchers.equalTo(EXPECTED_TYPE_CODE));
        assertEquals(EXPECTED_TYPE_CODE, accessor.getTypeCode());
    }

    /**
     * Creates a stub of the property type whose {@code getTypeCode()} returns
     * {@link #EXPECTED_TYPE_CODE}; every other call falls back to Mockito defaults.
     */
    private static Object newPropertyStub(final Class<?> propertyType) {
        return Mockito.mock(propertyType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method invoked = invocation.getMethod();
                if ("getTypeCode".equals(invoked.getName()) && invoked.getParameterTypes().length == 0) {
                    return EXPECTED_TYPE_CODE;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    /**
     * Tries to build the accessor through one of its constructors, falling back to a
     * mock that executes the real implementation when no constructor can be used.
     */
    private static PropertyAccessorR4B newAccessor(Object property, Class<?> propertyType) {
        for (Constructor<?> constructor : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argumentFor(parameterTypes[i], property, propertyType);
            }
            try {
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        try {
            return Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object argumentFor(Class<?> type, Object property, Class<?> propertyType) {
        if (propertyType.isAssignableFrom(type) || type.isInstance(property)) {
            return property;
        }
        if (IAccessorCache.class.isAssignableFrom(type) || Accessor.class.isAssignableFrom(type)) {
            return Mockito.mock(type);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next element of the hierarchy
            }
        }
        return null;
    }
}
