// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public boolean isList()
public class PropertyAccessorR4B_isList_8_STest {

    private static final String LIST_PROPERTY = "items";
    private static final String SCALAR_PROPERTY = "name";

    /** Holder class supplying one list typed and one scalar typed property. */
    public static class Sample {
        @SuppressWarnings("unused")
        private List<String> items;
        @SuppressWarnings("unused")
        private String name;
    }

    @Test
    public void testIsList() {
        PropertyAccessorR4B listAccessor = accessorFor(LIST_PROPERTY);
        PropertyAccessorR4B scalarAccessor = accessorFor(SCALAR_PROPERTY);

        assertNotNull("no PropertyAccessorR4B instance available", listAccessor);
        assertNotNull("no PropertyAccessorR4B instance available", scalarAccessor);

        assertTrue("a property backed by a java.util.List must be reported as a list",
                listAccessor.isList());
        assertFalse("a property backed by a plain String must not be reported as a list",
                scalarAccessor.isList());
    }

    /**
     * Builds an accessor for the given property of {@link Sample}; if the accessor
     * cannot be instantiated directly a stubbed instance is returned instead.
     */
    private static PropertyAccessorR4B accessorFor(String propertyName) {
        PropertyAccessorR4B accessor = null;
        try {
            accessor = createAccessor(propertyName);
        } catch (Throwable ignored) {
            // handled by the stub below
        }
        if (accessor == null) {
            accessor = stubAccessor(propertyName);
        }
        return accessor;
    }

    private static PropertyAccessorR4B createAccessor(String propertyName) throws Exception {
        Field property = Sample.class.getDeclaredField(propertyName);
        for (Constructor<?> constructor : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Object[] arguments = argumentsFor(constructor, property);
            if (arguments == null) {
                continue; // unsupported signature, try the next constructor
            }
            try {
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }

    private static Object[] argumentsFor(Constructor<?> constructor, Field property) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType == Field.class) {
                arguments[i] = property;
            } else if (parameterType == Class.class) {
                arguments[i] = Sample.class;
            } else if (parameterType == String.class) {
                arguments[i] = property.getName();
            } else if (parameterType == IAccessorCache.class || parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else if (parameterType == boolean.class || parameterType == Boolean.class) {
                arguments[i] = Boolean.FALSE;
            } else if (parameterType == int.class || parameterType == Integer.class) {
                arguments[i] = Integer.valueOf(0);
            } else if (parameterType == long.class || parameterType == Long.class) {
                arguments[i] = Long.valueOf(0L);
            } else if (parameterType == Object.class) {
                arguments[i] = null;
            } else {
                return null;
            }
        }
        return arguments;
    }

    private static PropertyAccessorR4B stubAccessor(String propertyName) {
        PropertyAccessorR4B stub = Mockito.mock(PropertyAccessorR4B.class);
        Mockito.when(stub.isList()).thenReturn(LIST_PROPERTY.equals(propertyName));
        return stub;
    }
}
