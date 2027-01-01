package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class LocatorSelector_getCodingType_10_STest {

    @Test
    public void testGetCodingType() throws UnsupportedFHIRVersionException {
        // The selector needs a context (e.g. to resolve the current FHIR version),
        // so a mocked context provider is sufficient for this unit test.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        // The selector resolves the current FHIR version through the context provider.
        // Without a stubbed value the mock returns an empty Optional, and the
        // subsequent Optional.get() inside getCodingType() fails with
        // java.util.NoSuchElementException: No value present.
        Mockito.when(contextProvider.getFhirVersion())
                .thenReturn(Optional.of("R4"));

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // The return type is intentionally kept untyped here so that the test
        // only relies on the public contract of getCodingType().
        Object codingType = locatorSelector.getCodingType();

        assertThat("LocatorSelector must supply the Coding type",
                codingType, Matchers.notNullValue());
    }
}
