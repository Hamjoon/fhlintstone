// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.net.URI;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException
// @Override
//     public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException {
//         logger.entry(uri);
//         final var resource = resolveResource(uri);
//         final var accessor = provideValueSetAccessor(resource);
//         return logger.exit(accessor);
//     }
public class AccessorProvider_provideValueSetAccessor_4_SBTest {

    @Test
    public void testProvideValueSetAccessor() {
        // given
        final URI uri = URI.create("http://hl7.org/fhir/ValueSet/test-value-set");

        // every lookup performed while resolving the URI ends up ambiguous
        final IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class, invocation -> {
            throw new AmbiguousResourceURIException(uri);
        });
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        final AccessorProvider provider = new AccessorProvider(packageRegistry, contextProvider);

        // when / then
        try {
            final IValueSetAccessor accessor = provider.provideValueSetAccessor(uri);
            fail("Expected an " + AmbiguousResourceURIException.class.getSimpleName()
                    + " for the ambiguous URI " + uri + " but received: " + accessor);
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(AmbiguousResourceURIException.class));
        }
    }
}
