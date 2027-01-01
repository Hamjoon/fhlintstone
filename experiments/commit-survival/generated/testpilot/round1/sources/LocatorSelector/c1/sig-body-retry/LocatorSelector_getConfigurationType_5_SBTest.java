package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getConfigurationType()
// @Override
//     public TypeName getConfigurationType() {
//         return this.locatorSupplier.get().getConfigurationType();
//     }
public class LocatorSelector_getConfigurationType_5_SBTest {

    private static final String LOCATOR_SUPPLIER_FIELD = "locatorSupplier";
    private static final String CONFIGURATION_TYPE_GETTER = "getConfigurationType";

    @Test
    public void testGetConfigurationType() throws Throwable {
        // Arrange: the selector must not build its own configuration type, therefore a
        // locator is handed out by the supplier the selector works with. The selector is
        // created without running its constructor so that only the method under test is
        // exercised.
        LocatorSelector locatorSelector =
                Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        Field locatorSupplierField = findLocatorSupplierField();
        assertThat("LocatorSelector has to hold a locator supplier", locatorSupplierField, notNullValue());

        Class<?> locatorSupplierType = locatorSupplierField.getType();
        Method locatorHandOut = findLocatorHandOutMethod(locatorSupplierType);
        assertThat("The locator supplier has to hand out a locator", locatorHandOut, notNullValue());

        Object locator = Mockito.mock(locatorHandOut.getReturnType());
        Object locatorSupplier = Mockito.mock(locatorSupplierType);
        Mockito.when(invoke(locatorHandOut, locatorSupplier)).thenReturn(locator);

        locatorSupplierField.set(locatorSelector, locatorSupplier);

        // Act
        Object configurationType = locatorSelector.getConfigurationType();
        Object configurationTypeOfSecondCall = locatorSelector.getConfigurationType();

        // Assert: the selector does not create its own configuration type, it simply
        // forwards the call to the locator that was delivered by the locator supplier.
        assertThat(configurationType, nullValue());
        assertThat(configurationTypeOfSecondCall, nullValue());

        verifyTimes(locator, 2);
    }

    private static Field findLocatorSupplierField() {
        for (Class<?> current = LocatorSelector.class;
             current != null && !Object.class.equals(current);
             current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(LOCATOR_SUPPLIER_FIELD);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException e) {
                // continue with the next part of the hierarchy
            }
        }
        return null;
    }

    /**
     * Finds the no-arg method of the supplier that hands out the locator, i.e. the method
     * whose return type provides the configuration type getter.
     */
    private static Method findLocatorHandOutMethod(Class<?> locatorSupplierType) {
        Method fallback = null;
        for (Method method : locatorSupplierType.getMethods()) {
            if (method.getParameterCount() != 0) {
                continue;
            }
            if (CONFIGURATION_TYPE_GETTER.equals(method.getName())) {
                continue;
            }
            Class<?> returnType = method.getReturnType();
            if (returnType.isPrimitive() || void.class.equals(returnType)) {
                continue;
            }
            if (!declaresConfigurationTypeGetter(returnType)) {
                continue;
            }
            if ("get".equals(method.getName())) {
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        return fallback;
    }

    private static boolean declaresConfigurationTypeGetter(Class<?> type) {
        return Arrays.stream(type.getMethods())
                .anyMatch(method -> CONFIGURATION_TYPE_GETTER.equals(method.getName())
                        && method.getParameterCount() == 0);
    }

    private static Object invoke(Method method, Object target) throws Throwable {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static void verifyTimes(Object mock, int wantedTimes) throws Exception {
        Method verify = Mockito.class.getMethod("verify", Object.class, VerificationMode.class);
        verify.invoke(null, mock, Mockito.times(wantedTimes));
    }
}
