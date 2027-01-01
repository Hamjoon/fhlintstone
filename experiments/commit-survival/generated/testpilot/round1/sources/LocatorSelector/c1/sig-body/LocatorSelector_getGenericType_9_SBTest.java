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
// @Override
//     public TypeName getGenericType() {
//         return this.locatorSupplier.get().getGenericType();
//     }
public class LocatorSelector_getGenericType_9_SBTest {

    /**
     * Verifies that {@link LocatorSelector#getGenericType()} simply forwards the call to the
     * locator that is delivered by the internal locator supplier.
     *
     * <p>The locator (and therefore the returned generic type) is completely determined by the
     * supplied locator, so the test asserts that the value returned by the selector is exactly the
     * value returned by the selected locator and that the locator has been asked for its generic
     * type.</p>
     */
    @Test
    public void testGetGenericType() throws UnsupportedFHIRVersionException {
        // given - a context provider and the locator that the selector has to delegate to
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor locator = Mockito.mock(IElementDefinitionAccessor.class);

        // when - the selector is created and its generic type is requested
        LocatorSelector selector = new LocatorSelector(contextProvider, locator);

        Object genericType = selector.getGenericType();

        // then - the result is the generic type of the selected locator (nothing is altered)
        assertThat(genericType, Matchers.is(locator.getGenericType()));

        // and - the delegation really happened exactly once
        Mockito.verify(locator, Mockito.times(1)).getGenericType();
        Mockito.verifyNoMoreInteractions(locator);
    }
}
