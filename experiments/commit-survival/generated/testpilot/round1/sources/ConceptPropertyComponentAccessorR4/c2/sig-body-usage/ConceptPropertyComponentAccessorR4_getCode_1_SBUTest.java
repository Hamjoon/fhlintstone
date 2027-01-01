// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class ConceptPropertyComponentAccessorR4_getCode_1_SBUTest {

    @Test
    public void testGetCode() throws Exception {
        // Create the accessor under test without running its constructor (the constructor
        // signature is irrelevant for getCode()), while still executing the real method body.
        final ConceptPropertyComponentAccessorR4 accessor = Mockito.mock(
                ConceptPropertyComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        // Locate the "property" field that getCode() reads from (it may be declared in a
        // super class of the accessor).
        Field propertyField = null;
        for (Class<?> type = ConceptPropertyComponentAccessorR4.class;
             type != null && propertyField == null;
             type = type.getSuperclass()) {
            try {
                propertyField = type.getDeclaredField("property");
            } catch (NoSuchFieldException notDeclaredHere) {
                // continue with the next class of the hierarchy
            }
        }
        assertNotNull("The accessor must hold the wrapped property in a 'property' field.",
                propertyField);
        propertyField.setAccessible(true);

        // Put a controllable stand-in into that field so that both branches can be exercised.
        final Class<?> propertyType = propertyField.getType();
        final Object property = Mockito.mock(propertyType);
        propertyField.set(accessor, property);

        final Method hasCodeMethod = propertyType.getMethod("hasCode");
        hasCodeMethod.setAccessible(true);
        final Method getCodeMethod = propertyType.getMethod("getCode");
        getCodeMethod.setAccessible(true);

        // Case 1: the wrapped property carries no code -> Optional.empty()
        Mockito.when(hasCodeMethod.invoke(property)).thenReturn(Boolean.FALSE);
        assertThat("A property without a code must yield an empty Optional.",
                accessor.getCode(), Matchers.equalTo(Optional.<String>empty()));

        // Case 2: the wrapped property carries a code -> Optional.of(code)
        final String expectedCode = "urn:oid:1.2.3.4.5#8480-6";
        Mockito.when(hasCodeMethod.invoke(property)).thenReturn(Boolean.TRUE);
        Mockito.when(getCodeMethod.invoke(property)).thenReturn(expectedCode);
        assertThat("The code of the wrapped property must be returned.",
                accessor.getCode(), Matchers.equalTo(Optional.of(expectedCode)));
    }
}
