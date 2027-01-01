package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.model.Locator;
import de.fhlintstone.accessors.model.TypeName;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocatorSelector_getBaseType_8_SBTest {

    @Test
    public void testGetBaseType() {
        // The base type that the underlying locator is expected to report.
        TypeName expectedBaseType = Mockito.mock(TypeName.class);

        // The locator that is handed out by the supplier.
        Locator locator = Mockito.mock(Locator.class);
        when(locator.getBaseType()).thenReturn(expectedBaseType);

        // The selector simply delegates to whatever its supplier provides.
        LocatorSelector locatorSelector = new LocatorSelector(() -> locator);

        TypeName actualBaseType = locatorSelector.getBaseType();

        assertThat(actualBaseType, is(notNullValue()));
        assertThat(actualBaseType, sameInstance(expectedBaseType));

        // The supplier was consulted and the result was forwarded unchanged.
        verify(locator).getBaseType();
        Mockito.verifyNoMoreInteractions(locator);
    }
}
