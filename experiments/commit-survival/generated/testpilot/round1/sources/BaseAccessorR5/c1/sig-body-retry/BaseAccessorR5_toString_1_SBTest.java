// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.model.BaseAccessorR5
// public String toString()
// @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR5_toString_1_SBTest {

    private static final String MOCKED_BASE_ACCESSOR = "mocked-base-accessor";

    @Test
    public void testToString() throws Exception {
        // The wrapped accessor is stored in the field "base"; determine its type
        // so that a mock of exactly that type can be handed to the constructor.
        Class<?> baseType = findBaseType();
        assertNotNull("Could not determine the type of the wrapped base accessor.", baseType);

        // Build a mock for the wrapped "base" accessor and give it a
        // well-known textual representation.
        Object base = Mockito.mock(baseType);
        Mockito.when(base.toString()).thenReturn(MOCKED_BASE_ACCESSOR);

        // The accessor under test delegates its toString() to the base accessor.
        BaseAccessorR5 accessor = newAccessor(base, baseType);
        assertNotNull(accessor);

        String result = accessor.toString();

        // It must be exactly the representation of the base accessor.
        assertNotNull(result);
        assertEquals(MOCKED_BASE_ACCESSOR, result);
        assertThat(result, Matchers.is(base.toString()));
        assertThat(result, Matchers.equalTo(MOCKED_BASE_ACCESSOR));
    }

    /**
     * Looks up the declared type of the field that holds the wrapped accessor.
     */
    private static Class<?> findBaseType() {
        for (Class<?> type = BaseAccessorR5.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if ("base".equals(field.getName())) {
                    return field.getType();
                }
            }
        }
        return null;
    }

    /**
     * Creates the accessor under test, filling every constructor parameter with a
     * mock and using the prepared mock for the wrapped base accessor.
     */
    private static BaseAccessorR5 newAccessor(Object base, Class<?> baseType) throws Exception {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : BaseAccessorR5.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }

        Constructor<?> selected = null;
        int baseParameter = -1;

        // Prefer a constructor that takes the base accessor type directly.
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i] == baseType) {
                    selected = constructor;
                    baseParameter = i;
                    break;
                }
            }
            if (selected != null) {
                break;
            }
        }

        if (selected == null) {
            // Fall back to the constructor with the most parameters.
            for (Constructor<?> constructor : constructors) {
                if (selected == null
                        || constructor.getParameterTypes().length > selected.getParameterTypes().length) {
                    selected = constructor;
                }
            }
            Class<?>[] parameterTypes = selected.getParameterTypes();
            for (int i = parameterTypes.length - 1; i >= 0; i--) {
                if (matches(parameterTypes[i], baseType)) {
                    baseParameter = i;
                    break;
                }
            }
            if (baseParameter < 0) {
                baseParameter = parameterTypes.length - 1;
            }
        }

        selected.setAccessible(true);
        Class<?>[] parameterTypes = selected.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = (i == baseParameter) ? base : Mockito.mock(parameterTypes[i]);
        }

        return (BaseAccessorR5) selected.newInstance(arguments);
    }

    private static boolean matches(Class<?> parameterType, Class<?> baseType) {
        return parameterType == baseType
                || parameterType.isAssignableFrom(baseType)
                || baseType.isAssignableFrom(parameterType);
    }
}
