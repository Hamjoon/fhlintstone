package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.List;

import org.mockito.Mockito;
import org.mockito.invocation.Invocation;
import org.mockito.stubbing.Answer;

/**
 * Tests {@link LocatorSelector#getGenericType()}.
 *
 * <p>The constructor of {@code LocatorSelector} demands an {@code IContextProvider}, which is
 * <em>not</em> a functional interface (it declares several non-overriding abstract methods),
 * therefore a lambda such as {@code () -> locator} cannot be used. To keep this unit test free
 * of any knowledge about the context provider API, the selector is instantiated without running
 * its constructor and the locator supplier is handed in afterwards.</p>
 */
public class LocatorSelector_getGenericType_9_SBTest {

    @Test
    public void testGetGenericType() throws Exception {
        // Arrange: a locator that is handed out by the locator supplier of the selector.
        LocatorSelector locatorSelector =
                Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        Field supplierField = findField(LocatorSelector.class, "locatorSupplier");
        supplierField.setAccessible(true);

        Object locator = Mockito.mock(resolveLocatorType(supplierField));
        Answer<Object> locatorSupplierAnswer = invocation -> locator;
        Object locatorSupplier = Mockito.mock(supplierField.getType(), locatorSupplierAnswer);

        supplierField.set(locatorSelector, locatorSupplier);

        // Act: the result is kept in an Object so that no concrete type name is required here.
        Object genericType = locatorSelector.getGenericType();

        // Assert: the selector does not compute anything itself, it simply forwards the
        // call to the locator delivered by its supplier (the mock returns null by default).
        assertNull(genericType);

        List<Invocation> locatorInvocations = Mockito.mockingDetails(locator).getInvocations();
        assertEquals(1, locatorInvocations.size());
        assertEquals("getGenericType", locatorInvocations.get(0).getMethod().getName());
    }

    /**
     * Searches the given field in the whole class hierarchy of the supplied type.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignore) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException("No field '" + name + "' found in " + type.getName());
    }

    /**
     * Determines the type of the objects that are handed out by the locator supplier.
     */
    private static Class<?> resolveLocatorType(Field supplierField) {
        Type fieldType = supplierField.getGenericType();
        if (fieldType instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) fieldType).getActualTypeArguments()[0];
            Class<?> resolved = toClass(argument);
            if (resolved != null) {
                return resolved;
            }
        }
        return Object.class;
    }

    private static Class<?> toClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return toClass(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? toClass(upperBounds[0]) : null;
        }
        if (type instanceof GenericArrayType) {
            Class<?> componentType =
                    toClass(((GenericArrayType) type).getGenericComponentType());
            return componentType == null ? null : Array.newInstance(componentType, 0).getClass();
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            return bounds.length > 0 ? toClass(bounds[0]) : null;
        }
        return null;
    }
}
