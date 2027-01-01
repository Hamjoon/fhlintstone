// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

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
        // IContextProvider declares several abstract methods, therefore it is NOT a
        // functional interface and cannot be provided as a lambda expression.
        // It has to be created as a regular Mockito mock instead.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        // The selector only knows how to deliver the call to the context provider
        // it has been constructed with, therefore a plain mock is enough here.
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // getExtensionType() must not calculate anything on its own, it simply
        // forwards the request to the collaborator delivered by the constructor.
        assertNull(locatorSelector.getExtensionType());
    }
}
