// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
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

        LocatorSelector locatorSelector =
                new LocatorSelector(contextProvider, "Patient.name.given");

        String propertyType = locatorSelector.getPropertyType();

        // "Patient.name.given" is a primitive FHIR element of type "string",
        // therefore the selector has to report "string" as its property type.
        assertThat(propertyType, Matchers.is("string"));
    }
}
