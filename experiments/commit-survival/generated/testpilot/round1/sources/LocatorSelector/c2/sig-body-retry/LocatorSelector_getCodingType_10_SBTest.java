// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        // IContextProvider is not generic here, so the raw type has to be used.
        // A deep stub guarantees that the chained lookup inside the selector
        // never runs into a NullPointerException, independent of the concrete
        // type the supplier delivers.
        IContextProvider locatorSupplier =
                Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);

        LocatorSelector selector = new LocatorSelector(locatorSupplier);

        // getCodingType() must simply forward the call to the supplied locator.
        Object result = selector.getCodingType();

        // The un-stubbed (deep) stub returns its default value, therefore the
        // selector must return exactly that value (no wrapping, no
        // transformation).
        assertThat(result, Matchers.nullValue());

        // Verify the delegation: the supplier is queried for the locator that
        // is currently selected.
        Mockito.verify(locatorSupplier, Mockito.atLeastOnce()).get();
    }
}
