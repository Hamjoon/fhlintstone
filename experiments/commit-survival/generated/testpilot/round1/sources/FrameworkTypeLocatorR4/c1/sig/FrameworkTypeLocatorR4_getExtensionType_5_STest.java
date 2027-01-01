// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getExtensionType()
public class FrameworkTypeLocatorR4_getExtensionType_5_STest {

    @Test
    public void testGetExtensionType() {
        // The locator is wired against a (mocked) context provider.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4(contextProvider);

        // The result is kept as Object so that no additional type has to be imported here.
        Object extensionType = locator.getExtensionType();

        // The R4 locator must always be able to resolve the extension type ...
        assertNotNull("getExtensionType() must not return null", extensionType);

        // ... and the resolved type has to refer to the FHIR Extension type.
        assertThat(
                "getExtensionType() must resolve the FHIR extension type",
                String.valueOf(extensionType),
                Matchers.containsStringIgnoringCase("Extension"));

        // Resolving the type is a pure lookup, therefore repeated calls are stable.
        assertThat(
                "getExtensionType() must return a consistent result",
                locator.getExtensionType(),
                Matchers.equalTo(extensionType));
    }
}
