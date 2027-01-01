// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

public class BaseAccessorR4_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        BaseAccessorR4 target = newBaseAccessorR4();

        Field baseField = findField(BaseAccessorR4.class, "base");
        baseField.setAccessible(true);

        Object base = baseField.get(target);
        if (base == null) {
            base = Mockito.mock(baseField.getType());
            baseField.set(target, base);
        }

        String result = target.toString();

        assertNotNull("toString() must not return null", result);
        assertEquals("toString() must delegate to the wrapped base accessor", base.toString(), result);
    }

    private static BaseAccessorR4 newBaseAccessorR4() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : BaseAccessorR4.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argument(parameterTypes[i]);
        }

        return (BaseAccessorR4) constructor.newInstance(arguments);
    }

    private static Object argument(Class<?> type) {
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
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class) {
            return Double.valueOf(0.0d);
        }
        if (type.isPrimitive() || type.isArray()) {
            return null;
        }
        return Mockito.mock(type);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        throw new NoSuchFieldException(name);
    }
}
