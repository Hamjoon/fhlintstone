// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<String> getBaseCastingMethod(TypeName targetType)
public class LocatorSelector_getBaseCastingMethod_13_STest {

    @Test
    public void testGetBaseCastingMethod() throws UnsupportedFHIRVersionException {
        // The selector needs the surrounding context (e.g. the FHIR version) to be able to
        // resolve the casting method for a given target type.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A target type for which the base casting method should be resolved.
        TypeName targetType = Mockito.mock(TypeName.class);

        Optional<String> baseCastingMethod = locatorSelector.getBaseCastingMethod(targetType);

        // The contract of the method is to deliver an Optional, therefore it must never be null.
        assertThat("getBaseCastingMethod() must always return an Optional",
                baseCastingMethod, Matchers.notNullValue());

        // If a casting method is delivered, it has to be a usable (non empty) method name.
        baseCastingMethod.ifPresent(method ->
                assertThat("a resolved casting method must not be empty",
                        method, Matchers.not(Matchers.isEmptyString())));

        // The resolution must be stable for the very same target type.
        assertThat("getBaseCastingMethod() must deliver a stable result",
                locatorSelector.getBaseCastingMethod(targetType),
                Matchers.is(baseCastingMethod));
    }
}
