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
// public TypeName getConfigurationType()
// @Override
//     public TypeName getConfigurationType() {
//         return this.locatorSupplier.get().getConfigurationType();
//     }
public class LocatorSelector_getConfigurationType_5_SBTest {

    @Test
    public void testGetConfigurationType() {
        // Arrange: a locator that is handed out by the supplier used by the selector.
        Locator locator = Mockito.mock(Locator.class);
        LocatorSelector locatorSelector = new LocatorSelector(() -> locator);

        // Act
        Object configurationType = locatorSelector.getConfigurationType();

        // Assert: the selector does not create its own configuration type, it simply
        // forwards the call to the locator that was delivered by the locator supplier.
        assertThat(configurationType, Matchers.nullValue());
        assertThat(locatorSelector.getConfigurationType(), Matchers.nullValue());

        Mockito.verify(locator, Mockito.times(2)).getConfigurationType();
        Mockito.verifyNoMoreInteractions(locator);
    }
}
