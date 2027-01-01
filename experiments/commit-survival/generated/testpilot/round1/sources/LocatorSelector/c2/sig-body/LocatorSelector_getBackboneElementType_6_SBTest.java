// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LocatorSelector_getBackboneElementType_6_SBTest {

    @Test
    public void testGetBackboneElementType() throws UnsupportedFHIRVersionException {
        // given: the locator supplier hands out a mocked locator,
        // which in turn reports a mocked backbone element type.
        IContextProvider<Locator> locatorProvider = Mockito.mock(IContextProvider.class);
        Locator locator = Mockito.mock(Locator.class);
        TypeName expectedBackboneElementType = Mockito.mock(TypeName.class);

        Mockito.when(locatorProvider.get()).thenReturn(locator);
        Mockito.when(locator.getBackboneElementType()).thenReturn(expectedBackboneElementType);

        LocatorSelector locatorSelector = new LocatorSelector(locatorProvider);

        // when
        TypeName actualBackboneElementType = locatorSelector.getBackboneElementType();

        // then: the selector delegates to the locator delivered by the supplier
        assertThat(actualBackboneElementType, Matchers.sameInstance(expectedBackboneElementType));
        Mockito.verify(locatorProvider).get();
        Mockito.verify(locator).getBackboneElementType();
    }
}
