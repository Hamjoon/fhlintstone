// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getExtensionType()
public class FrameworkTypeLocatorR4_getExtensionType_5_STest {

    @Test
    public void testGetExtensionType() {
        // The locator needs a context provider to resolve framework specific types.
        IContextProvider contextProvider = mock(IContextProvider.class);

        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // The concrete return type is not needed here - the contract of
        // getExtensionType() is that a (non null) type descriptor for the
        // FHIR R4 "Extension" datatype is supplied.
        Object extensionType = typeLocator.getExtensionType();

        assertNotNull("getExtensionType() must deliver the R4 extension type", extensionType);
    }
}
