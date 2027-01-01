package de.fhlintstone.accessors.implementations;

// Use this package and copy the imports your test needs.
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

public class LocatorSelector_getPropertyType_11_SBTest {

    @Test
    public void testGetPropertyType() throws UnsupportedFHIRVersionException {
        // given: the selector delegates to the locator supplied by the context
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor locator = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(contextProvider.getLocator()).thenReturn(locator);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // when
        Object propertyType = locatorSelector.getPropertyType();

        // then: the value of the selected locator is passed through unchanged
        assertThat(propertyType, Matchers.is(Matchers.equalTo(locator.getPropertyType())));
        assertNull(propertyType);

        // and: the property type was requested from the selected locator
        Mockito.verify(locator).getPropertyType();
    }
}
