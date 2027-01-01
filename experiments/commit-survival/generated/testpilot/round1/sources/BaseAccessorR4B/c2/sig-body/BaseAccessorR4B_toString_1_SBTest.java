// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public String toString()
// @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR4B_toString_1_SBTest {

    /** Value that the wrapped "base" object reports through its own toString(). */
    private static final String BASE_MARKER = "the-underlying-base";

    @Test
    public void testToString() throws Exception {
        // Arrange: create an instance of the class under test and give it a known "base".
        BaseAccessorR4B accessor = newAccessor();

        Field baseField = findBaseField();
        baseField.setAccessible(true);
        Object base = valueFor(baseField.getType());
        baseField.set(accessor, base);

        // Act
        String result = accessor.toString();

        // Assert: toString() simply delegates to the wrapped base object.
        assertNotNull(result);
        assertThat(result, Matchers.is(String.valueOf(base)));
        assertThat(result, Matchers.is(BASE_MARKER));
    }

    /**
     * Builds an instance of the class under test without depending on a concrete constructor
     * signature: every declared constructor is tried with generated arguments. If the class
     * cannot be instantiated directly (e.g. it is abstract), a partial mock that calls the real
     * methods is used instead.
     */
    private static BaseAccessorR4B newAccessor() {
        Class<?> type = BaseAccessorR4B.class;
        if (!Modifier.isAbstract(type.getModifiers())) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                try {
                    constructor.setAccessible(true);
                    Class<?>[] parameterTypes = constructor.getParameterTypes();
                    Object[] arguments = new Object[parameterTypes.length];
                    for (int i = 0; i < parameterTypes.length; i++) {
                        arguments[i] = argumentFor(parameterTypes[i]);
                    }
                    return (BaseAccessorR4B) constructor.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next candidate constructor
                }
            }
        }
        return Mockito.mock(BaseAccessorR4B.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
    }

    /** Locates the "base" field, also looking into the super classes. */
    private static Field findBaseField() throws NoSuchFieldException {
        for (Class<?> type = BaseAccessorR4B.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField("base");
            } catch (NoSuchFieldException ignored) {
                // continue with the next super class
            }
        }
        throw new NoSuchFieldException("No field 'base' found in " + BaseAccessorR4B.class.getName());
    }

    /** Creates a value of the given type whose toString() returns {@link #BASE_MARKER}. */
    private static Object valueFor(Class<?> type) {
        if (type == Object.class || type == String.class || type.isAssignableFrom(String.class)) {
            return BASE_MARKER;
        }
        try {
            Object mock = Mockito.mock(type);
            Mockito.when(mock.toString()).thenReturn(BASE_MARKER);
            return mock;
        } catch (Throwable ignored) {
            // fall through
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            // fall through
        }
        return null;
    }

    /** Creates a plausibly harmless argument for a constructor parameter. */
    private static Object argumentFor(Class<?> type) {
        if (type == boolean.class) return Boolean.FALSE;
        if (type == byte.class) return Byte.valueOf((byte) 0);
        if (type == short.class) return Short.valueOf((short) 0);
        if (type == char.class) return Character.valueOf('\0');
        if (type == int.class) return Integer.valueOf(0);
        if (type == long.class) return Long.valueOf(0L);
        if (type == float.class) return Float.valueOf(0f);
        if (type == double.class) return Double.valueOf(0d);
        if (type == void.class) return null;
        if (type == Object.class || type == String.class || type.isAssignableFrom(String.class)) {
            return "argument";
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            // fall through
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            // fall through
        }
        return null;
    }
}
