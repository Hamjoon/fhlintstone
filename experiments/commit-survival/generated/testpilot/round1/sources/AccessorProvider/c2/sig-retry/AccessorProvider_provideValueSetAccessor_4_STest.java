package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.net.URI;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

/**
 * Tests {@link AccessorProvider#provideValueSetAccessor(URI)}.
 */
public class AccessorProvider_provideValueSetAccessor_4_STest {

    @Test
    public void testProvideValueSetAccessor() throws Exception {
        // The provider is set up with mocked collaborators so that no real package
        // content is required for this test.
        // Note: the constructor expects the context provider first and the package
        // registry second - the arguments must therefore be passed in this order.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);

        AccessorProvider provider = new AccessorProvider(contextProvider, packageRegistry);

        URI valueSetUri = URI.create("http://hl7.org/fhir/ValueSet/example");

        IValueSetAccessor accessor = null;
        try {
            accessor = provider.provideValueSetAccessor(valueSetUri);
        } catch (UnresolvableURIException e) {
            // The mocked package registry does not know anything about the given URI,
            // therefore the provider is allowed to report it as unresolvable.
            return;
        }

        // Either the URI could not be resolved (handled above) or the provider has to
        // deliver a usable accessor - it must never silently return null.
        assertNotNull("provideValueSetAccessor must return an accessor for " + valueSetUri, accessor);
        assertThat(accessor, Matchers.instanceOf(IValueSetAccessor.class));
    }
}
