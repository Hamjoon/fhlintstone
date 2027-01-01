// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.function.Supplier;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getCodingType()
// @Override
//     public TypeName getCodingType() {
//         return this.locatorSupplier.get().getCodingType();
//     }
public class LocatorSelector_getCodingType_10_SBTest {

    @Test
    public void testGetCodingType() {
        // given: a locator supplier that hands out a mocked element definition accessor
        @SuppressWarnings("unchecked")
        Supplier<IElementDefinitionAccessor> locatorSupplier = Mockito.mock(Supplier.class);
        IElementDefinitionAccessor delegate =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(locatorSupplier.get()).thenReturn(delegate);

        LocatorSelector selector = new LocatorSelector(locatorSupplier);

        // when: the coding type is requested from the selector and from the delegate
        Object expected = delegate.getCodingType();
        Object actual = selector.getCodingType();

        // then: the selector forwards the call to the accessor delivered by the locator supplier
        assertSame("LocatorSelector#getCodingType() must return the coding type of the supplied accessor",
                expected, actual);
        Mockito.verify(locatorSupplier).get();
        Mockito.verify(delegate).getCodingType();
    }
}
