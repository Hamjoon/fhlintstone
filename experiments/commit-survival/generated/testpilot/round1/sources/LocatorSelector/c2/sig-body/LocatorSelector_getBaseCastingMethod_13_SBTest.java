// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;

import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<String> getBaseCastingMethod(TypeName targetType)
// @Override
//     public Optional<String> getBaseCastingMethod(TypeName targetType) {
//         return this.locatorSupplier.get().getBaseCastingMethod(targetType);
//     }
public class LocatorSelector_getBaseCastingMethod_13_SBTest {

    @Test
    public void testGetBaseCastingMethod() {
        // given: the target type the casting method should be resolved for
        TypeName targetType = Mockito.mock(TypeName.class);

        // given: the locator that is provided by the supplier and that answers the request
        ILocator locator = Mockito.mock(ILocator.class);
        Mockito.when(locator.getBaseCastingMethod(targetType))
               .thenReturn(Optional.of("java.lang.String"));

        // given: the supplier that hands out the locator
        @SuppressWarnings("unchecked")
        Supplier<ILocator> locatorSupplier = Mockito.mock(Supplier.class);
        Mockito.when(locatorSupplier.get()).thenReturn(locator);

        LocatorSelector locatorSelector = new LocatorSelector(locatorSupplier);

        // when
        Optional<String> result = locatorSelector.getBaseCastingMethod(targetType);

        // then: the result of the delegated call is passed through unchanged
        assertNotNull("The returned Optional must not be null", result);
        assertTrue("The returned Optional must contain a value", result.isPresent());
        assertEquals("java.lang.String", result.get());
        assertThat(result, Matchers.is(Optional.of("java.lang.String")));

        // then: the request was fully delegated to the supplied locator
        Mockito.verify(locatorSupplier, Mockito.times(1)).get();
        Mockito.verify(locator, Mockito.times(1)).getBaseCastingMethod(targetType);
        Mockito.verifyNoMoreInteractions(locatorSupplier, locator);
    }
}
