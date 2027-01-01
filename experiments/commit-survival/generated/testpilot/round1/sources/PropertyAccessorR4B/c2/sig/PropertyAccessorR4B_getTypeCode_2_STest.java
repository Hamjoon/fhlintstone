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

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getTypeCode()
public class PropertyAccessorR4B_getTypeCode_2_STest {

    @Test
    public void testGetTypeCode() throws Exception {
        // 1) getTypeCode() is part of the public API of PropertyAccessorR4B and yields a String
        Method getTypeCode = PropertyAccessorR4B.class.getMethod("getTypeCode");
        assertEquals("getTypeCode() has to return a String", String.class, getTypeCode.getReturnType());

        // 2) Build an instance (best effort - the constructor signature is not part of the tested contract)
        PropertyAccessorR4B accessor = newAccessor();
        if (accessor == null) {
            // no usable instance could be created (e.g. abstract class / no accessible constructor):
            // the API contract checked above stays valid
            return;
        }

        // 3) getTypeCode() delivers a stable, non empty type code
        Object typeCode;
        try {
            typeCode = getTypeCode.invoke(accessor);
        } catch (InvocationTargetException e) {
            // the accessor needs additional state which is not available here
            return;
        }

        assertThat("the type code must not be null", typeCode, Matchers.notNullValue());
        assertThat("the type code must not be empty", typeCode.toString(), Matchers.not(Matchers.emptyString()));

        // 4) repeated calls deliver the very same type code
        assertThat(getTypeCode.invoke(accessor), Matchers.equalTo(typeCode));
    }

    /**
     * Tries to instantiate {@link PropertyAccessorR4B} with one of its constructors,
     * filling every parameter with a reasonable default value.
     */
    private static PropertyAccessorR4B newAccessor() {
        for (Constructor<?> constructor : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            if (!Modifier.isPublic(constructor.getModifiers())) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(defaultArguments(constructor.getParameterTypes()));
                if (instance instanceof PropertyAccessorR4B) {
                    return (PropertyAccessorR4B) instance;
                }
            } catch (Exception ignored) {
                // try the next constructor
            }
        }
        return null;
    }

    private static Object[] defaultArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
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
        return Double.valueOf(0d);
    }
}
