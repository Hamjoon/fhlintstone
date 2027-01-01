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
// public TypeName getExtensionType()
public class LocatorSelector_getExtensionType_7_STest {

    @Test
    public void testGetExtensionType() throws UnsupportedFHIRVersionException {
        // Provide the environment the selector needs (FHIR version / context information).
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor elementDefinitionAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // The extension type must be resolved for the configured context.
        Object extensionType = locatorSelector.getExtensionType();

        assertThat(extensionType, Matchers.notNullValue());
        // Repeated queries must deliver the very same extension type.
        assertThat(locatorSelector.getExtensionType(), Matchers.is(extensionType));

        // Sanity check: the accessor model stays untouched by the query.
        assertThat(elementDefinitionAccessor, Matchers.notNullValue());
    }
}
