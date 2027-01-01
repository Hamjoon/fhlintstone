// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

public class LocatorSelector_determineType_1_SBTest {

    @Test
    public void testDetermineType() throws Exception {
        final URI resourceURI = URI.create("Patient/123/_history/1");

        // --- the field that provides the locator doing the real work -------------------
        Field locatorSupplierField = null;
        for (Class<?> type = LocatorSelector.class; type != null && locatorSupplierField == null; type = type.getSuperclass()) {
            try {
                locatorSupplierField = type.getDeclaredField("locatorSupplier");
            } catch (NoSuchFieldException ignored) {
                // look in the next type up the hierarchy
            }
        }
        assertNotNull("LocatorSelector has to hold a locator supplier.", locatorSupplierField);
        locatorSupplierField.setAccessible(true);
        final Class<?> supplierType = locatorSupplierField.getType();

        // --- a stubbed locator answering with a fixed (optional) type name -------------
        final Method getMethod = supplierType.getMethod("get");
        final Class<?> locatorType = getMethod.getReturnType();
        final Object locator = Mockito.mock(locatorType);

        Method locatorDetermineType = null;
        for (Method candidate : locatorType.getMethods()) {
            if ("determineType".equals(candidate.getName()) && candidate.getParameterCount() == 1) {
                locatorDetermineType = candidate;
                break;
            }
        }
        assertNotNull("The supplied locator has to offer a determineType(..) method.", locatorDetermineType);

        final Object typeName = new Object();               // placeholder for the returned type name
        final Optional<?> expected = Optional.of(typeName);
        Mockito.when(locatorDetermineType.invoke(locator, resourceURI)).thenReturn(expected);

        // --- the supplier handing that locator out -------------------------------------
        final Object supplier = Mockito.mock(supplierType);
        Mockito.when(getMethod.invoke(supplier)).thenReturn(locator);

        // --- the object under test ------------------------------------------------------
        LocatorSelector selector = null;
        for (Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(supplier)) {
                constructor.setAccessible(true);
                selector = (LocatorSelector) constructor.newInstance(supplier);
                break;
            }
        }
        if (selector == null) {
            selector = Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);
        }
        locatorSupplierField.set(selector, supplier);

        // --- exercise -------------------------------------------------------------------
        final Optional<?> result = selector.determineType(resourceURI);

        assertNotNull("determineType(..) must not return null.", result);
        assertEquals("The result of the supplied locator has to be passed through unchanged.", expected, result);
        assertSame(typeName, result.get());
    }
}
