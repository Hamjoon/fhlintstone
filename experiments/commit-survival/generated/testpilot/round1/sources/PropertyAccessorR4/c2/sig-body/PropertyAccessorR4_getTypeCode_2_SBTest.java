// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
import java.util.Arrays;
import java.util.Comparator;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getTypeCode()
// @Override
//     public String getTypeCode() {
//         return this.property.getTypeCode();
//     }
public class PropertyAccessorR4_getTypeCode_2_SBTest {

    private static final String EXPECTED_TYPE_CODE = "R4_TYPE_CODE";

    @Test
    public void testGetTypeCode() throws Throwable {
        // The accessor simply forwards to the type code of the property it wraps.
        Field propertyField = findPropertyField();
        assertNotNull("PropertyAccessorR4 must hold a property it delegates to", propertyField);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);

        Method getTypeCode = propertyType.getMethod("getTypeCode");
        Mockito.when(getTypeCode.invoke(property)).thenReturn(EXPECTED_TYPE_CODE);

        PropertyAccessorR4 accessor = createAccessor(property, propertyField);
        assertNotNull("Could not create a PropertyAccessorR4 instance", accessor);

        String typeCode = accessor.getTypeCode();

        assertEquals(EXPECTED_TYPE_CODE, typeCode);
        assertThat(typeCode, Matchers.equalTo(EXPECTED_TYPE_CODE));
        assertThat(typeCode, Matchers.is(EXPECTED_TYPE_CODE));
    }

    /**
     * Builds a PropertyAccessorR4 around the given (mocked) property, either through one of its
     * constructors or - as a fallback - without running a constructor and injecting the property.
     */
    private static PropertyAccessorR4 createAccessor(Object property, Field propertyField) throws Exception {
        Constructor<?>[] constructors = PropertyAccessorR4.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(property)) {
                    arguments[i] = property;
                } else if (parameterType.isPrimitive()) {
                    arguments[i] = defaultValue(parameterType);
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterType);
                    } catch (Throwable cannotMock) {
                        usable = false;
                        break;
                    }
                }
            }

            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (PropertyAccessorR4) constructor.newInstance(arguments);
            } catch (Throwable failed) {
                // try the next candidate constructor
            }
        }

        try {
            PropertyAccessorR4 accessor =
                    Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
            propertyField.setAccessible(true);
            propertyField.set(accessor, property);
            return accessor;
        } catch (Throwable failed) {
            throw new AssertionError("Unable to create a PropertyAccessorR4 instance", failed);
        }
    }

    /**
     * Locates the field of PropertyAccessorR4 (or one of its super classes) that holds the
     * delegated property object, i.e. a type offering a no-arg getTypeCode() method.
     */
    private static Field findPropertyField() {
        for (Class<?> current = PropertyAccessorR4.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                Class<?> type = field.getType();
                if (type.isPrimitive() || type.isArray() || type == String.class) {
                    continue;
                }
                if (offersGetTypeCode(type)) {
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean offersGetTypeCode(Class<?> type) {
        for (Method method : type.getMethods()) {
            if ("getTypeCode".equals(method.getName()) && method.getParameterTypes().length == 0) {
                return true;
            }
        }
        return false;
    }

    private static Object defaultValue(Class<?> primitiveType) {
        if (primitiveType == boolean.class) {
            return Boolean.FALSE;
        }
        if (primitiveType == char.class) {
            return Character.valueOf('\u0000');
        }
        if (primitiveType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (primitiveType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (primitiveType == int.class) {
            return Integer.valueOf(0);
        }
        if (primitiveType == long.class) {
            return Long.valueOf(0L);
        }
        if (primitiveType == float.class) {
            return Float.valueOf(0.0f);
        }
        return Double.valueOf(0.0d);
    }
}
