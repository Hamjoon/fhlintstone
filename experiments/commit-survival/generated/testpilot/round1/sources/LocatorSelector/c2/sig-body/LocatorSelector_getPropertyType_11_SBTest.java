package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.function.Supplier;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getPropertyType()
// @Override
//     public TypeName getPropertyType() {
//         return this.locatorSupplier.get().getPropertyType();
//     }
public class LocatorSelector_getPropertyType_11_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetPropertyType() {
        // given: a mocked locator (delegate) and a supplier that hands it out
        IElementDefinitionAccessor selectedLocator = Mockito.mock(IElementDefinitionAccessor.class);
        Supplier<IElementDefinitionAccessor> locatorSupplier = Mockito.mock(Supplier.class);
        Mockito.when(locatorSupplier.get()).thenReturn(selectedLocator);

        LocatorSelector locatorSelector = new LocatorSelector(locatorSupplier);

        // when: the property type is requested through the selector
        Object propertyType = locatorSelector.getPropertyType();

        // then: the result is the one delivered by the selected locator
        //       (the unstubbed mock returns null, so nothing else is computed here)
        assertNull(propertyType);

        // and: the supplier was consulted exactly once and the result delegated to it
        Mockito.verify(locatorSupplier, Mockito.times(1)).get();
        Mockito.verify(selectedLocator, Mockito.times(1)).getPropertyType();
        Mockito.verifyNoMoreInteractions(selectedLocator);
    }
}
