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
public class AccessorProvider_provideValueSetAccessor_4_STest {

    private static final URI VALUE_SET_URI =
            URI.create("http://example.org/fhir/ValueSet/blood-pressure");

    @Test
    public void testProvideValueSetAccessor() throws Exception {
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        // The requested URI belongs to a value set that is contained in more than one
        // registered package, therefore the registry cannot decide which resource to use.
        Mockito.doThrow(new AmbiguousResourceURIException(VALUE_SET_URI))
               .when(packageRegistry).resolve(VALUE_SET_URI);

        AccessorProvider provider = new AccessorProvider(packageRegistry, contextProvider);

        try {
            IValueSetAccessor accessor = provider.provideValueSetAccessor(VALUE_SET_URI);
            fail("provideValueSetAccessor(" + VALUE_SET_URI
                    + ") should not deliver an accessor for an ambiguous URI, but returned " + accessor);
        } catch (AmbiguousResourceURIException e) {
            // The ambiguity of the URI has to be reported to the caller instead of being
            // hidden behind a wrong (or empty) value set accessor.
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
        }

        // The provider must look the URI up exactly once and must not fall back to
        // another resource (e.g. a code system or a structure definition).
        Mockito.verify(packageRegistry).resolve(VALUE_SET_URI);
        Mockito.verifyNoMoreInteractions(packageRegistry);
    }
}
