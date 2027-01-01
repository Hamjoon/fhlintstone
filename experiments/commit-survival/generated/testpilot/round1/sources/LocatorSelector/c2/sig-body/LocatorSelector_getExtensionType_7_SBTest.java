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

public class LocatorSelector_getExtensionType_7_SBTest {

    @Test
    public void testGetExtensionType() throws Exception {
        // The locator that is handed out by the supplier of the selector.
        IElementDefinitionAccessor locator = Mockito.mock(IElementDefinitionAccessor.class);

        // The selector only knows how to deliver the call to the locator it gets
        // from its supplier, therefore a stubbed supplier is enough here.
        LocatorSelector locatorSelector = new LocatorSelector(() -> locator);

        // getExtensionType() must not calculate anything on its own, it simply
        // forwards the request to the locator delivered by the supplier.
        assertNull(locatorSelector.getExtensionType());

        // ... and it must have asked exactly the supplied locator for its extension type.
        Mockito.verify(locator).getExtensionType();
    }
}
