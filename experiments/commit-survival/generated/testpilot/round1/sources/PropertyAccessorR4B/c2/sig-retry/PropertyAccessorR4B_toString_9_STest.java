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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String toString()
public class PropertyAccessorR4B_toString_9_STest {

    @Test
    public void testToString() {
        // Create an instance whose real (non-stubbed) behaviour is used, so that the
        // production implementation of toString() is executed instead of the default
        // Mockito stubbing. This avoids depending on a concrete constructor signature.
        PropertyAccessorR4B accessor =
                Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // A mock created without invoking any constructor leaves every instance field
        // at its default value (null). The production toString() dereferences the
        // wrapped property, so the state has to be supplied before the real method can
        // be executed - otherwise a NullPointerException is thrown instead of a
        // description of the accessor.
        initializeState(accessor);

        String result = accessor.toString();

        // toString() of an accessor must always deliver a usable description of the
        // accessor and therefore must never be null.
        assertThat(result, Matchers.notNullValue());

        // Calling it repeatedly must stay stable (no side effects, no state corruption).
        assertThat(accessor.toString(), Matchers.equalTo(result));
    }

    /**
     * Fills every null instance field of the target (and of its super classes, but not
     * of the generated Mockito sub class) with a usable value, so that the real
     * implementation under test can be executed.
     */
    private static void initializeState(Object target) {
        for (Class<?> type = target.getClass().getSuperclass();
                type != null && type != Object.class;
                type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                fillField(target, field);
            }
        }
    }

    private static void fillField(Object target, Field field) {
        try {
            if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                return;
            }
            field.setAccessible(true);
            if (field.get(target) != null) {
                return;
            }
            field.set(target, createValue(field.getType()));
        } catch (Throwable ignored) {
            // Best effort: a field that cannot be initialised simply keeps its default.
        }
    }

    private static Object createValue(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == String.class) {
            return "";
        }
        if (type.isPrimitive() || type.isArray() || type.isEnum()) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }
}
