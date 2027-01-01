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
        // The selector is driven by the surrounding (FHIR version) context, so a
        // mocked context provider is sufficient to exercise the selection logic.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // getCodingType() must resolve to a concrete coding type for the context.
        assertThat(locatorSelector.getCodingType(), Matchers.notNullValue());

        // The selection is deterministic: repeated calls deliver the same result.
        Object firstCall = locatorSelector.getCodingType();
        Object secondCall = locatorSelector.getCodingType();
        assertThat(secondCall, Matchers.is(firstCall));
    }
}
