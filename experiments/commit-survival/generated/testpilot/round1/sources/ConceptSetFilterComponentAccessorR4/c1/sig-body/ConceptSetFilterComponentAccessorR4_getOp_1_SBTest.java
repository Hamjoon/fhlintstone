// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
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

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR4_getOp_1_SBTest {

    private static final String NULL_OPERATOR = "NULL";

    @Test
    public void testGetOp() throws Exception {
        // Build the accessor without depending on its concrete constructor signature.
        ConceptSetFilterComponentAccessorR4 accessor = newAccessorInstance();

        // Replace the wrapped filter component by a stub.
        Field filterField = findField("filter");
        assertNotNull("the accessor has to keep a reference to the wrapped filter component", filterField);
        filterField.setAccessible(true);

        Class<?> filterType = filterField.getType();
        Object filter = Mockito.mock(filterType);
        filterField.set(accessor, filter);

        Method hasOpMethod = filterType.getMethod("hasOp");
        hasOpMethod.setAccessible(true);
        Method getOpMethod = filterType.getMethod("getOp");
        getOpMethod.setAccessible(true);

        // 1) the filter component carries no operator at all -> Optional.empty()
        Mockito.when(hasOpMethod.invoke(filter)).thenReturn(false);
        assertFalse("without an operator no FilterOperator may be returned", accessor.getOp().isPresent());

        Object[] operators = getOpMethod.getReturnType().getEnumConstants();
        assertNotNull("the operator of the filter component must be an enum", operators);

        // 2) every operator but NULL is translated into the matching FilterOperator
        Mockito.when(hasOpMethod.invoke(filter)).thenReturn(true);
        for (Object operator : operators) {
            if (isNullOperator(operator)) {
                continue;
            }
            Mockito.when(getOpMethod.invoke(filter)).thenReturn(operator);

            Optional<?> result = accessor.getOp();
            assertTrue("a supported operator must be returned", result.isPresent());
            assertEquals(((Enum<?>) operator).name(), ((Enum<?>) result.get()).name());
        }

        // 3) the NULL operator is translated into Optional.empty()
        for (Object operator : operators) {
            if (!isNullOperator(operator)) {
                continue;
            }
            Mockito.when(getOpMethod.invoke(filter)).thenReturn(operator);
            assertFalse("the NULL operator must result in an empty Optional", accessor.getOp().isPresent());
        }
    }

    private static boolean isNullOperator(Object operator) {
        return operator instanceof Enum && NULL_OPERATOR.equals(((Enum<?>) operator).name());
    }

    private static ConceptSetFilterComponentAccessorR4 newAccessorInstance() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ConceptSetFilterComponentAccessorR4.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull("the accessor must be instantiable", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = dummyArgument(parameterTypes[i]);
        }
        return (ConceptSetFilterComponentAccessorR4) constructor.newInstance(arguments);
    }

    private static Object dummyArgument(Class<?> type) {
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
            return Character.valueOf('\0');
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
        if (type.isPrimitive()) {
            return null;
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            return Mockito.mock(type);
        }
        return null;
    }

    private static Field findField(String name) {
        Class<?> type = ConceptSetFilterComponentAccessorR4.class;
        while (type != null && type != Object.class) {
            try {
                return type.getDeclaredField(name);
            } catch (NoSuchFieldException ex) {
                type = type.getSuperclass();
            }
        }
        return null;
    }
}
