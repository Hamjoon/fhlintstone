// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

public class ValueSetAccessorR4B_getDescription_3_SBTest {

    private static final String DESCRIPTION = "A description of the value set.";

    @Test
    public void testGetDescription() throws Exception {
        // given a value set that carries a description
        ValueSetAccessorR4B accessor = newAccessor(true, DESCRIPTION);

        // then the description is returned wrapped in an Optional
        assertThat(accessor.getDescription(), Matchers.is(Optional.of(DESCRIPTION)));
        assertTrue(accessor.getDescription().isPresent());
        assertEquals(DESCRIPTION, accessor.getDescription().get());

        // given a value set that carries no description
        ValueSetAccessorR4B accessorWithoutDescription = newAccessor(false, null);

        // then an empty Optional is returned
        assertThat(accessorWithoutDescription.getDescription(), Matchers.is(Optional.<String>empty()));
        assertFalse(accessorWithoutDescription.getDescription().isPresent());
    }

    /**
     * Builds a {@link ValueSetAccessorR4B} around a mocked value set which either does or does not
     * provide a description.
     */
    private static ValueSetAccessorR4B newAccessor(boolean hasDescription, String description) throws Exception {
        Class<?> valueSetType = findValueSetType();

        Object valueSet = Mockito.mock(valueSetType);
        Mockito.when(valueSetType.getMethod("hasDescription").invoke(valueSet)).thenReturn(hasDescription);
        Mockito.when(valueSetType.getMethod("getDescription").invoke(valueSet)).thenReturn(description);

        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        Field valueSetField = findValueSetField(valueSetType);
        if (valueSetField != null) {
            valueSetField.setAccessible(true);
            valueSetField.set(accessor, valueSet);
        }
        return accessor;
    }

    /**
     * Instantiates the accessor with the given value set, no matter which constructor signature the
     * accessor declares.
     */
    private static ValueSetAccessorR4B newAccessor(Object valueSet) {
        for (Constructor<?> constructor : ValueSetAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(valueSet)) {
                    arguments[i] = valueSet;
                } else if (parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else if (parameterType.isPrimitive()) {
                    arguments[i] = defaultValue(parameterType);
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(arguments);
                if (instance instanceof ValueSetAccessorR4B) {
                    return (ValueSetAccessorR4B) instance;
                }
            } catch (Exception ignored) {
                // try the next declared constructor
            }
        }
        // last resort: create the instance without running any constructor
        return Mockito.mock(ValueSetAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Class<?> findValueSetType() {
        for (Class<?> type = ValueSetAccessorR4B.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (isValueSetType(field.getType())) {
                    return field.getType();
                }
            }
        }
        for (Constructor<?> constructor : ValueSetAccessorR4B.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (isValueSetType(parameterType)) {
                    return parameterType;
                }
            }
        }
        throw new IllegalStateException("Could not determine the value set type of "
                + ValueSetAccessorR4B.class.getName());
    }

    private static Field findValueSetField(Class<?> valueSetType) {
        for (Class<?> type = ValueSetAccessorR4B.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() == valueSetType && !Modifier.isStatic(field.getModifiers())) {
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean isValueSetType(Class<?> type) {
        return !type.isPrimitive()
                && declaresNoArgMethod(type, "hasDescription")
                && declaresNoArgMethod(type, "getDescription");
    }

    private static boolean declaresNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }

    private static Object defaultValue(Class<?> type) {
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
}
