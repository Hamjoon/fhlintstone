// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.net.URI;
import java.net.URISyntaxException;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import org.junit.Test;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException
public class FrameworkTypeLocatorBase_makeAbsoluteValueSetReference_3_STest {

    @Test
    public void testMakeAbsoluteValueSetReference() {
        // Partial mock so that the real implementation of the base class is executed
        // without having to know the concrete subclass / its constructor requirements.
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // A reference that can never be turned into a valid (absolute) URI, because it
        // contains characters that are not allowed in a URI (blanks).
        String illegalReference = "ValueSet/illegal reference";

        try {
            URI result = locator.makeAbsoluteValueSetReference(illegalReference);
            fail("Expected a failure for the illegal reference <" + illegalReference
                    + "> but the locator returned: " + result);
        } catch (URISyntaxException | IllegalArgumentException expected) {
            // The reference is rejected instead of being silently turned into a bogus URI.
            assertNotNull("The raised exception must not be null", expected);
        }
    }
}
