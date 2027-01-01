// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getCodingType()
public class LocatorSelector_getCodingType_10_STest {

    @Test
    public void testGetCodingType() throws UnsupportedFHIRVersionException {
        // The selector needs a context (e.g. to resolve the current FHIR version),
        // so a mocked context provider is sufficient for this unit test.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // The return type is intentionally kept untyped here so that the test
        // only relies on the public contract of getCodingType().
        Object codingType = locatorSelector.getCodingType();

        assertThat("LocatorSelector must supply the Coding type",
                codingType, Matchers.notNullValue());
    }
}
