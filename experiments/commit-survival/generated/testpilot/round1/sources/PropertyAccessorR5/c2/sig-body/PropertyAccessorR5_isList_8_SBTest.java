// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public boolean isList()
// @Override
//     public boolean isList() {
//         return this.property.isList();
//     }
public class PropertyAccessorR5_isList_8_SBTest {

    @Test
    public void testIsList() throws Exception {
        // The accessor simply forwards the call to the wrapped property.
        Field propertyField = findPropertyField();
        assertNotNull("PropertyAccessorR5 has to wrap a property", propertyField);
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();

        PropertyAccessorR5 listAccessor = newAccessor(propertyField, mockProperty(propertyType, true));
        PropertyAccessorR5 scalarAccessor = newAccessor(propertyField, mockProperty(propertyType, false));

        assertThat(listAccessor.isList(), Matchers.is(true));
        assertThat(scalarAccessor.isList(), Matchers.is(false));
    }

    /** Builds a mock of the wrapped property whose {@code isList()} reports the given value. */
    private static Object mockProperty(final Class<?> propertyType, final boolean list) {
        return Mockito.mock(propertyType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                if ("isList".equals(invocation.getMethod().getName())) {
                    return Boolean.valueOf(list);
                }
                return defaultValueOf(invocation.getMethod().getReturnType());
            }
        });
    }

    /** Creates the accessor for the given (mocked) property, whatever its constructor looks like. */
    private static PropertyAccessorR5 newAccessor(Field propertyField, Object property) throws Exception {
        for (Constructor<?> constructor : PropertyAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length && usable; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(property)) {
                    arguments[i] = property;
                } else if (parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else if (parameterType.isPrimitive()) {
                    arguments[i] = defaultValueOf(parameterType);
                } else {
                    usable = false;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                return (PropertyAccessorR5) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }

        // No usable constructor: create the instance without running a constructor and inject the property.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        propertyField.set(accessor, property);
        return accessor;
    }

    /** Locates the field that holds the wrapped property (the one exposing {@code isList()}). */
    private static Field findPropertyField() {
        for (Class<?> type = PropertyAccessorR5.class; type != null && !Object.class.equals(type); type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if ("property".equals(field.getName()) && declaresIsList(field.getType())) {
                    return field;
                }
            }
        }
        for (Class<?> type = PropertyAccessorR5.class; type != null && !Object.class.equals(type); type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (declaresIsList(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean declaresIsList(Class<?> type) {
        try {
            Method method = type.getMethod("isList");
            return boolean.class.equals(method.getReturnType()) || Boolean.class.equals(method.getReturnType());
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Object defaultValueOf(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
