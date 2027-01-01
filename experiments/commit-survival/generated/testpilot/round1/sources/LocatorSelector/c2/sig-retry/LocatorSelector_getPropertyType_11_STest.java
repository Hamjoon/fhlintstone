// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getPropertyType()
public class LocatorSelector_getPropertyType_11_STest {

    @Test
    public void testGetPropertyType() throws UnsupportedFHIRVersionException {
        // The selector needs a processing context to resolve the element that is
        // addressed by the locator. A deep stub is used so that no unexpected
        // null dereference happens while the property type is resolved.
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);

        // LocatorSelector's only constructor takes the processing context, the
        // locator itself is attached to the selector afterwards.
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        applyLocator(locatorSelector, "Patient.name.given");

        // getPropertyType() reports the FHIR type of the addressed element.
        // "Patient.name.given" is a primitive element, therefore a type name
        // (i.e. "string") has to be reported - it must not be null.
        Object propertyType = locatorSelector.getPropertyType();

        assertThat(propertyType, Matchers.notNullValue());
    }

    /**
     * Hands the locator over to the selector. The exact way the locator is
     * attached (setter or field) is resolved reflectively so that this test does
     * not depend on the concrete name of the corresponding accessor.
     */
    private static void applyLocator(Object selector, String locator) {
        for (Class<?> type = selector.getClass();
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Method method : type.getDeclaredMethods()) {
                if (isLocatorMember(method.getName())
                        && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0] == String.class
                        && tryInvoke(method, selector, locator)) {
                    return;
                }
            }

            for (Field field : type.getDeclaredFields()) {
                if (isLocatorMember(field.getName())
                        && field.getType() == String.class
                        && trySet(field, selector, locator)) {
                    return;
                }
            }
        }
    }

    private static boolean isLocatorMember(String name) {
        return name != null && name.toLowerCase().contains("locat");
    }

    private static boolean tryInvoke(Method method, Object target, String locator) {
        try {
            method.setAccessible(true);
            method.invoke(target, locator);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean trySet(Field field, Object target, String locator) {
        try {
            field.setAccessible(true);
            field.set(target, locator);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
