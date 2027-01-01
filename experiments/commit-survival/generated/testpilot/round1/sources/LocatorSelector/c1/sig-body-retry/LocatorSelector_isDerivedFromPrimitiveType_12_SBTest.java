// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public boolean isDerivedFromPrimitiveType(TypeName type)
// @Override
//     public boolean isDerivedFromPrimitiveType(TypeName type) {
//         return this.locatorSupplier.get().isDerivedFromPrimitiveType(type);
//     }
public class LocatorSelector_isDerivedFromPrimitiveType_12_SBTest {

    private static final String METHOD_NAME = "isDerivedFromPrimitiveType";
    private static final String SUPPLIER_FIELD_NAME = "locatorSupplier";

    @Test
    public void testIsDerivedFromPrimitiveType() throws Throwable {
        // the method under test
        Method method = findImplementation(LocatorSelector.class, METHOD_NAME);
        assertNotNull("LocatorSelector does not provide " + METHOD_NAME, method);
        method.setAccessible(true);
        Class<?> typeParameterType = method.getParameterTypes()[0];

        // the contract that the selected locator fulfils (the delegate of the selector)
        Method delegateMethod = findDelegateMethod(LocatorSelector.class, METHOD_NAME, typeParameterType);
        assertNotNull("Could not determine the contract the selector delegates to", delegateMethod);
        delegateMethod.setAccessible(true);
        Class<?> delegateType = delegateMethod.getDeclaringClass();

        LocatorSelector selector = createLocatorSelector();
        assertNotNull("Could not create a LocatorSelector instance", selector);

        Object delegate = mock(delegateType);
        installLocatorSupplier(selector, delegate);

        Object type = createValue(typeParameterType);

        // whatever the selected locator answers has to be returned by the selector
        when(delegateMethod.invoke(delegate, type)).thenReturn(Boolean.TRUE);
        assertEquals(Boolean.TRUE, method.invoke(selector, type));

        when(delegateMethod.invoke(delegate, type)).thenReturn(Boolean.FALSE);
        assertEquals(Boolean.FALSE, method.invoke(selector, type));

        // the selector must not modify the type it has been asked for
        Collection<Invocation> invocations = Mockito.mockingDetails(delegate).getInvocations();
        assertFalse("The selector did not delegate to the selected locator", invocations.isEmpty());
        for (Invocation invocation : invocations) {
            assertArrayEquals(new Object[]{type}, invocation.getArguments());
        }
    }

    private static Method findImplementation(Class<?> type, String name) {
        if (type == null) {
            return null;
        }
        for (Method candidate : type.getDeclaredMethods()) {
            if (candidate.getName().equals(name) && candidate.getParameterCount() == 1) {
                return candidate;
            }
        }
        return findImplementation(type.getSuperclass(), name);
    }

    private static Method findDelegateMethod(Class<?> type, String name, Class<?> parameterType) {
        Method inInterface = findInInterfaces(type, name, parameterType);
        if (inInterface != null) {
            return inInterface;
        }
        Class<?> current = type.getSuperclass();
        while (current != null && !Object.class.equals(current)) {
            try {
                return current.getDeclaredMethod(name, parameterType);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static Method findInInterfaces(Class<?> type, String name, Class<?> parameterType) {
        for (Class<?> iface : type.getInterfaces()) {
            try {
                return iface.getDeclaredMethod(name, parameterType);
            } catch (NoSuchMethodException ignored) {
                Method found = findInInterfaces(iface, name, parameterType);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static LocatorSelector createLocatorSelector() {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(LocatorSelector.class.getDeclaredConstructors()));
        constructors.sort(Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()));
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createValue(parameterTypes[i]);
                }
                return (LocatorSelector) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        try {
            return Mockito.mock(LocatorSelector.class,
                    Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void installLocatorSupplier(LocatorSelector selector, Object delegate) throws Exception {
        Field field = findSupplierField(LocatorSelector.class);
        assertNotNull("LocatorSelector does not hold a locator supplier", field);
        field.setAccessible(true);

        Object supplier = mock(field.getType());
        Method getter = field.getType().getMethod("get");
        getter.setAccessible(true);
        when(getter.invoke(supplier)).thenReturn(delegate);

        field.set(selector, supplier);
    }

    private static Field findSupplierField(Class<?> type) {
        Class<?> current = type;
        while (current != null && !Object.class.equals(current)) {
            for (Field field : current.getDeclaredFields()) {
                if (SUPPLIER_FIELD_NAME.equals(field.getName())
                        || Supplier.class.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    private static Object createValue(Class<?> type) {
        if (type.isPrimitive()) {
            if (Boolean.TYPE.equals(type)) {
                return Boolean.FALSE;
            }
            if (Byte.TYPE.equals(type)) {
                return Byte.valueOf((byte) 0);
            }
            if (Short.TYPE.equals(type)) {
                return Short.valueOf((short) 0);
            }
            if (Character.TYPE.equals(type)) {
                return Character.valueOf((char) 0);
            }
            if (Integer.TYPE.equals(type)) {
                return Integer.valueOf(0);
            }
            if (Long.TYPE.equals(type)) {
                return Long.valueOf(0L);
            }
            if (Float.TYPE.equals(type)) {
                return Float.valueOf(0F);
            }
            if (Double.TYPE.equals(type)) {
                return Double.valueOf(0D);
            }
            return null;
        }
        if (String.class.equals(type)) {
            return "";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isArray()) {
            return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return mock(type);
        } catch (Throwable throwable) {
            return null;
        }
    }
}
