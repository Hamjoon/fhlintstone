// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getCodingType()
// @Override
//     public TypeName getCodingType() {
//         return this.locatorSupplier.get().getCodingType();
//     }
public class LocatorSelector_getCodingType_10_SBTest {

    @Test
    public void testGetCodingType() throws Exception {
        // The locator that is currently selected by the supplier.
        IElementDefinitionAccessor selectedLocator = Mockito.mock(IElementDefinitionAccessor.class);

        // The supplier hands out the selected locator.
        @SuppressWarnings("unchecked")
        IContextProvider<IElementDefinitionAccessor> locatorSupplier = Mockito.mock(IContextProvider.class);
        Mockito.when(locatorSupplier.get()).thenReturn(selectedLocator);

        LocatorSelector selector = new LocatorSelector(locatorSupplier);

        // getCodingType() must simply forward the call to the supplied locator.
        Object result = selector.getCodingType();

        // The un-stubbed mock returns its default value, therefore the selector
        // must return exactly that value (no wrapping, no transformation).
        assertThat(result, Matchers.nullValue());
        assertEquals(selectedLocator.getCodingType(), result);

        // Verify the delegation: the supplier is queried and the located
        // element definition accessor is asked for its coding type.
        Mockito.verify(locatorSupplier).get();
        Mockito.verify(selectedLocator, Mockito.atLeastOnce()).getCodingType();
    }
}
