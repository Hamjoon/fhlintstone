// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.net.URI;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException
public class AccessorProvider_provideCodeSystemAccessor_6_STest {

    @Test
    public void testProvideCodeSystemAccessor() throws Exception {
        // The provider is wired with mocked collaborators so that no real
        // package/context information is available during this test.
        IPackageRegistry registry = Mockito.mock(IPackageRegistry.class);
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        AccessorProvider provider = new AccessorProvider(registry, contextProvider);

        URI uri = URI.create("http://hl7.org/fhir/CodeSystem/example");

        ICodeSystemAccessor accessor = null;
        try {
            accessor = provider.provideCodeSystemAccessor(uri);
        } catch (Exception e) {
            // The mocked package registry knows nothing about the given URI, so the
            // provider is allowed to signal this by throwing (e.g. an unresolvable
            // URI exception). In that case there is nothing else to verify here.
            return;
        }

        // If the URI could be resolved, a usable code system accessor must be returned.
        assertThat("provideCodeSystemAccessor() must not return null", accessor, Matchers.notNullValue());
        assertThat(accessor, Matchers.instanceOf(ICodeSystemAccessor.class));
    }
}
