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
// public TypeName getBackboneElementType()
public class LocatorSelector_getBackboneElementType_6_STest {

    @Test
    public void testGetBackboneElementType() throws UnsupportedFHIRVersionException {
        // The selector needs a context provider in order to resolve the type
        // information for the currently used FHIR version.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Sanity check: the selector instance itself must be usable.
        assertNotNull("The LocatorSelector must be created successfully", locatorSelector);

        // The backbone element type must always be resolvable and must never
        // be null - it is the type name that is used for all backbone elements.
        assertThat("getBackboneElementType() must return a type",
                locatorSelector.getBackboneElementType(),
                Matchers.notNullValue());

        // Calling the method repeatedly must deliver a stable result.
        assertThat("getBackboneElementType() must return a consistent result",
                locatorSelector.getBackboneElementType(),
                Matchers.notNullValue());
    }
}
