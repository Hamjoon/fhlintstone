// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public int getMinCardinality() {
//     return this.property.getMinCardinality();
// }
public class PropertyAccessorR4_getMinCardinality_4_SBTest {

    /** Value the wrapped property is stubbed with. */
    private static final int STUBBED_MIN_CARDINALITY = 3;

    @Test
    public void testGetMinCardinality() throws Exception {
        // Build an accessor around a property whose minimum cardinality is known.
        PropertyAccessorR4 accessor = accessorWithStubbedMinCardinality(STUBBED_MIN_CARDINALITY);

        // The accessor must simply forward the call to the wrapped property.
        assertEquals(STUBBED_MIN_CARDINALITY, accessor.getMinCardinality());
    }

    /**
     * Creates a {@link PropertyAccessorR4} whose wrapped property answers
     * {@code getMinCardinality()} with the given value.
     */
    private static PropertyAccessorR4 accessorWithStubbedMinCardinality(int minCardinality) throws Exception {
        Constructor<?> constructor = findPropertyConstructor();
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Object property = null;

        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isPrimitive()) {
                arguments[i] = primitiveDefault(parameterTypes[i]);
            } else {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            }
            if (property == null && declaresMinCardinalityGetter(parameterTypes[i])) {
                property = arguments[i];
            }
        }

        PropertyAccessorR4 accessor = (PropertyAccessorR4) constructor.newInstance(arguments);

        // Prefer the instance the accessor really kept ("this.property").
        Object storedProperty = readField(accessor, "property");
        if (storedProperty != null) {
            property = storedProperty;
        }
        assertNotNull("PropertyAccessorR4 does not hold a property", property);

        Method getMinCardinality = property.getClass().getMethod("getMinCardinality");
        Mockito.when(getMinCardinality.invoke(property)).thenReturn(minCardinality);

        return accessor;
    }

    /** Picks the constructor that receives the property carrying the cardinality information. */
    private static Constructor<?> findPropertyConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : PropertyAccessorR4.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (!parameterType.isPrimitive() && declaresMinCardinalityGetter(parameterType)) {
                    return candidate;
                }
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        assertNotNull("PropertyAccessorR4 exposes no constructor", fallback);
        return fallback;
    }

    private static boolean declaresMinCardinalityGetter(Class<?> type) {
        for (Method method : type.getMethods()) {
            if ("getMinCardinality".equals(method.getName()) && method.getParameterTypes().length == 0) {
                return true;
            }
        }
        return false;
    }

    private static Object readField(Object target, String name) {
        Class<?> type = target.getClass();
        while (type != null && type != Object.class) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException notHere) {
                type = type.getSuperclass();
            } catch (IllegalAccessException e) {
                return null;
            }
        }
        return null;
    }

    private static Object primitiveDefault(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }
}
