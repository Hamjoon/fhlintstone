// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getBaseType()
// @Override
//     public TypeName getBaseType() {
//         return this.locatorSupplier.get().getBaseType();
//     }
public class LocatorSelector_getBaseType_8_SBTest {

    @Test
    public void testGetBaseType() {
        // a locator whose base type is resolved lazily (deep stubs give us a
        // non null value for whatever type getBaseType() declares)
        Locator locator = Mockito.mock(Locator.class, Mockito.RETURNS_DEEP_STUBS);

        @SuppressWarnings("unchecked")
        Supplier<Locator> locatorSupplier = Mockito.mock(Supplier.class);
        Mockito.when(locatorSupplier.get()).thenReturn(locator);

        LocatorSelector selector = new LocatorSelector(locatorSupplier);

        // getBaseType() must simply delegate to the locator of the supplier
        assertThat(selector.getBaseType(), Matchers.sameInstance(locator.getBaseType()));

        // the supplier and the locator really have been consulted
        Mockito.verify(locatorSupplier, Mockito.atLeastOnce()).get();
        Mockito.verify(locator, Mockito.atLeastOnce()).getBaseType();
    }
}
