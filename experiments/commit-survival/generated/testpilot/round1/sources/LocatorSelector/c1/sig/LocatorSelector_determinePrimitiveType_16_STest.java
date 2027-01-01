package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LocatorSelector_determinePrimitiveType_16_STest {

    @Test
    public void testDeterminePrimitiveType() throws UnsupportedFHIRVersionException {
        // The selector needs a process context (e.g. the FHIR version in use), so provide a
        // fully controlled mock instead of a real implementation.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A framework type that cannot be resolved to a primitive datatype must not blow up,
        // but result in an (empty) Optional instead of a null reference.
        Optional<?> primitiveType = locatorSelector.determinePrimitiveType(null);

        assertThat("determinePrimitiveType must always return an Optional",
                primitiveType, Matchers.notNullValue());

        assertThat("An unresolved framework type must not be mapped to a primitive type",
                primitiveType.isPresent(), Matchers.is(false));
    }
}
