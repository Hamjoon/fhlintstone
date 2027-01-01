// Use this package and copy the imports your test needs.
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

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getGenericType()
public class LocatorSelector_getGenericType_9_STest {

    @Test
    public void testGetGenericType() throws UnsupportedFHIRVersionException {
        // The selector is driven by the surrounding context provider, so a plain
        // mock is sufficient: no concrete FHIR version information is required to
        // resolve the generic type of the selected locator.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector selector = new LocatorSelector(contextProvider);

        // Act: ask the selector for the generic type it resolves for.
        TypeName genericType = selector.getGenericType();

        // Assert: a generic type is resolved and the resolution is stable, i.e.
        // repeated queries deliver the same result instead of failing or drifting.
        assertThat(genericType, Matchers.notNullValue());

        TypeName genericTypeAgain = selector.getGenericType();
        assertThat(genericTypeAgain, Matchers.notNullValue());
        assertThat(genericTypeAgain, Matchers.equalTo(genericType));

        // The lookup must not consume or invalidate the injected context.
        Mockito.verify(contextProvider, Mockito.atLeastOnce()).getVersion();
    }
}
