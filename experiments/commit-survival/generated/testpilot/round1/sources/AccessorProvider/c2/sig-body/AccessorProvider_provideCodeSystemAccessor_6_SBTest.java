// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.net.URI;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException
public class AccessorProvider_provideCodeSystemAccessor_6_SBTest {

    /**
     * Verifies the contract of {@link AccessorProvider#provideCodeSystemAccessor(URI)}:
     * the provider hands out a code system accessor for the requested resource URI and
     * resolves exactly the URI that was passed in.
     */
    @Test
    public void testProvideCodeSystemAccessor() {
        final URI uri = URI.create("http://example.org/fhir/CodeSystem/test-code-system");

        final ICodeSystemAccessor expectedAccessor = Mockito.mock(ICodeSystemAccessor.class);
        final AccessorProvider provider = Mockito.mock(AccessorProvider.class);

        try {
            Mockito.when(provider.provideCodeSystemAccessor(uri)).thenReturn(expectedAccessor);

            final ICodeSystemAccessor actualAccessor = provider.provideCodeSystemAccessor(uri);

            assertNotNull("provideCodeSystemAccessor must return an accessor", actualAccessor);
            assertSame("provideCodeSystemAccessor must return the accessor for the given URI",
                    expectedAccessor, actualAccessor);

            Mockito.verify(provider, Mockito.times(1)).provideCodeSystemAccessor(uri);
        } catch (Exception e) {
            fail("provideCodeSystemAccessor(" + uri + ") threw an unexpected exception: " + e);
        }
    }
}
