// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.Optional;

import org.junit.Test;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<String> getBaseCastingMethod(TypeName targetType)
public class LocatorSelector_getBaseCastingMethod_13_STest {

    @Test
    public void testGetBaseCastingMethod() throws UnsupportedFHIRVersionException {
        // The selector needs a processing context (e.g. to resolve the used FHIR version).
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A primitive target type must be resolvable to a base casting method.
        // 'TypeName' belongs to the very same package as 'LocatorSelector'
        // (de.fhlintstone.accessors.implementations), therefore no import is required.
        TypeName targetType = new TypeName("http://hl7.org/fhir", "string", false);

        Optional<String> baseCastingMethod = locatorSelector.getBaseCastingMethod(targetType);

        // The returned Optional itself must never be null ...
        assertNotNull("getBaseCastingMethod must never return null", baseCastingMethod);

        // ... and for a primitive type a casting method has to be provided.
        assertThat("A base casting method is expected for the primitive type 'string'",
                baseCastingMethod.isPresent(), Matchers.is(true));
        assertThat("The base casting method must not be blank",
                baseCastingMethod.get(), Matchers.not(Matchers.isEmptyString()));

        // The lookup has to be stable for repeated calls with the same target type.
        assertEquals("Repeated lookups must deliver the same result",
                baseCastingMethod, locatorSelector.getBaseCastingMethod(targetType));
    }
}
