// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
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
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR5_getOp_1_SBTest {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testGetOp() throws Exception {
        Class<?> accessorClass = ConceptSetFilterComponentAccessorR5.class;

        // --- the method under test -------------------------------------------------
        Method getOp = findNoArgMethod(accessorClass, "getOp");
        assertNotNull("ConceptSetFilterComponentAccessorR5#getOp() is missing", getOp);
        getOp.setAccessible(true);

        // --- the wrapped filter component ------------------------------------------
        Field filterField = findFilterField(accessorClass);
        assertNotNull("no wrapped filter component found in the accessor", filterField);
        filterField.setAccessible(true);

        Object filter = Mockito.mock(filterField.getType());
        Object accessor = createAccessor(accessorClass, filter);
        try {
            filterField.set(accessor, filter);
        } catch (Throwable ignored) {
            // the component has already been handed over to the constructor
        }

        Method hasOp = findNoArgMethod(filterField.getType(), "hasOp");
        Method rawGetOp = findNoArgMethod(filterField.getType(), "getOp");
        Class<?> operatorClass = elementType(getOp);

        if (hasOp == null || rawGetOp == null || operatorClass == null || !operatorClass.isEnum()) {
            // fallback: at least a well formed Optional is returned
            assertThat(getOp.invoke(accessor), Matchers.notNullValue());
            return;
        }

        Object[] rawConstants = rawGetOp.getReturnType().getEnumConstants();
        assertNotNull("the filter operator enumeration is missing", rawConstants);
        assertTrue(rawConstants.length > 0);

        Object source = pickSharedConstant(rawConstants, operatorClass);
        assertNotNull("no operator shared by filter and accessor", source);
        Object expected = Enum.valueOf((Class) operatorClass.asSubclass(Enum.class), ((Enum<?>) source).name());

        // 1) the filter carries an operator -> it is mapped one to one
        Mockito.doReturn(Boolean.TRUE).when(filter);
        hasOp.invoke(filter);
        Mockito.doReturn(source).when(filter);
        rawGetOp.invoke(filter);

        Object result = getOp.invoke(accessor);
        assertThat("getOp() must return an Optional", result, Matchers.notNullValue());
        assertEquals(Optional.of(expected), result);

        // 2) the filter carries no operator at all -> empty Optional
        Mockito.doReturn(Boolean.FALSE).when(filter);
        hasOp.invoke(filter);
        assertEquals(Optional.empty(), getOp.invoke(accessor));

        // 3) the explicit NULL operator is translated into an empty Optional
        Object nullConstant = byName(rawConstants, "NULL");
        if (nullConstant != null) {
            Mockito.doReturn(Boolean.TRUE).when(filter);
            hasOp.invoke(filter);
            Mockito.doReturn(nullConstant).when(filter);
            rawGetOp.invoke(filter);
            assertEquals(Optional.empty(), getOp.invoke(accessor));
        }
    }

    // ------------------------------------------------------------------ helpers --

    private static Object createAccessor(Class<?> accessorClass, Object filter) throws Exception {
        Throwable lastError = null;
        for (Constructor<?> constructor : accessorClass.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(filter)) {
                    arguments[i] = filter;
                } else if (parameterTypes[i].isPrimitive()) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (Throwable t) {
                        resolvable = false;
                        break;
                    }
                }
            }
            if (!resolvable) {
                continue;
            }
            try {
                return constructor.newInstance(arguments);
            } catch (Throwable t) {
                lastError = t;
            }
        }
        try {
            return Mockito.mock(accessorClass, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable t) {
            if (lastError != null) {
                t.addSuppressed(lastError);
            }
            throw new AssertionError("unable to create " + accessorClass.getName(), t);
        }
    }

    private static Object defaultValue(Class<?> primitive) {
        if (primitive == boolean.class) return Boolean.FALSE;
        if (primitive == byte.class) return Byte.valueOf((byte) 0);
        if (primitive == short.class) return Short.valueOf((short) 0);
        if (primitive == char.class) return Character.valueOf('\0');
        if (primitive == int.class) return Integer.valueOf(0);
        if (primitive == long.class) return Long.valueOf(0L);
        if (primitive == float.class) return Float.valueOf(0F);
        return Double.valueOf(0D);
    }

    private static Field findFilterField(Class<?> type) {
        Class<?> current = type;
        Field fallback = null;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType().isPrimitive() || field.getType().isArray()) {
                    continue;
                }
                if (fallback == null) {
                    fallback = field;
                }
                if (field.getName().toLowerCase().contains("filter")) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return fallback;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static Class<?> elementType(Method method) {
        Type returnType = method.getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) returnType).getActualTypeArguments()[0];
            if (argument instanceof Class) {
                return (Class<?>) argument;
            }
        }
        return null;
    }

    private static Object pickSharedConstant(Object[] constants, Class<?> operatorClass) {
        Object first = null;
        for (Object constant : constants) {
            String name = ((Enum<?>) constant).name();
            if (!containsConstant(operatorClass, name)) {
                continue;
            }
            if ("EQUAL".equals(name)) {
                return constant;
            }
            if (first == null) {
                first = constant;
            }
        }
        return first;
    }

    private static boolean containsConstant(Class<?> enumClass, String name) {
        for (Object constant : enumClass.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static Object byName(Object[] constants, String name) {
        for (Object constant : constants) {
            if (((Enum<?>) constant).name().equals(name)) {
                return constant;
            }
        }
        return null;
    }
}
