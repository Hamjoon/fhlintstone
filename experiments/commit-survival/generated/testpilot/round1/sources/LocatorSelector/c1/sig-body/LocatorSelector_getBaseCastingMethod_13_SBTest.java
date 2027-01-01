package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<String> getBaseCastingMethod(TypeName targetType)
// @Override
//     public Optional<String> getBaseCastingMethod(TypeName targetType) {
//         return this.locatorSupplier.get().getBaseCastingMethod(targetType);
//     }
public class LocatorSelector_getBaseCastingMethod_13_SBTest {

    @Test
    public void testGetBaseCastingMethod() throws Throwable {
        // getBaseCastingMethod only forwards the call to the locator that is delivered by
        // the locatorSupplier, therefore both collaborators are mocked and the forwarding
        // (plus the returned value) is asserted.

        // instance of the class under test without executing its constructor
        LocatorSelector selector = Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        // the field holding the locator supplier (searched in the whole hierarchy)
        Field supplierField = null;
        for (Class<?> type = LocatorSelector.class; type != null && supplierField == null; type = type.getSuperclass()) {
            try {
                supplierField = type.getDeclaredField("locatorSupplier");
            } catch (NoSuchFieldException notFoundHere) {
                // continue with the next super class
            }
        }
        assertNotNull("LocatorSelector is expected to hold a locator supplier", supplierField);
        supplierField.setAccessible(true);

        // the type of the locators that are supplied
        Class<?> locatorType = Object.class;
        Type declaredType = supplierField.getGenericType();
        if (declaredType instanceof ParameterizedType) {
            Type suppliedType = ((ParameterizedType) declaredType).getActualTypeArguments()[0];
            if (suppliedType instanceof Class) {
                locatorType = (Class<?>) suppliedType;
            }
        }

        // the "get()" method of the supplier
        Method getMethod = null;
        for (Method method : supplierField.getType().getMethods()) {
            if ("get".equals(method.getName()) && method.getParameterCount() == 0) {
                getMethod = method;
                break;
            }
        }
        assertNotNull("The locator supplier is expected to provide a 'get()' method", getMethod);
        if (locatorType == Object.class && getMethod.getReturnType() != Object.class) {
            locatorType = getMethod.getReturnType();
        }
        assertTrue("Could not determine the type of the supplied locator", locatorType != Object.class);

        // the parameter type of the method under test
        Method selectorMethod = null;
        for (Method method : LocatorSelector.class.getMethods()) {
            if ("getBaseCastingMethod".equals(method.getName()) && method.getParameterCount() == 1) {
                selectorMethod = method;
                break;
            }
        }
        assertNotNull("LocatorSelector is expected to declare getBaseCastingMethod(TypeName)", selectorMethod);

        // the corresponding method of the locator
        Method locatorMethod = null;
        for (Method method : locatorType.getMethods()) {
            if ("getBaseCastingMethod".equals(method.getName()) && method.getParameterCount() == 1) {
                locatorMethod = method;
                break;
            }
        }
        assertNotNull("The supplied locator is expected to provide getBaseCastingMethod(TypeName)", locatorMethod);

        // stub the supplier and the locator it hands out
        Object supplier = Mockito.mock(supplierField.getType());
        Object locator = Mockito.mock(locatorType);
        Mockito.when(getMethod.invoke(supplier)).thenReturn(locator);

        Optional<String> expected = Optional.of("fhirString()");
        Mockito.when(locatorMethod.invoke(locator, new Object[]{null})).thenReturn(expected);

        // wire the supplier into the selector and execute the method under test
        supplierField.set(selector, supplier);
        Optional<String> actual = selector.getBaseCastingMethod(null);

        assertThat(actual, Matchers.equalTo(expected));

        // the call really has been delegated to the supplier and to its locator
        getMethod.invoke(Mockito.verify(supplier));
        locatorMethod.invoke(Mockito.verify(locator), new Object[]{null});
    }
}
