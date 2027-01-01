// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.net.URI;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException
public class AccessorProvider_provideStructureDefinitionAccessor_2_STest {

    /** Canonical URI of a structure definition that the provider is asked to resolve. */
    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient");

    @Test
    public void testProvideStructureDefinitionAccessor() throws Exception {
        // Arrange: the provider is driven by the current context and the package registry.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);

        // The constructor expects the context provider first and the package registry second.
        AccessorProvider provider = new AccessorProvider(contextProvider, packageRegistry);

        // Act: ask the provider for the accessor of a structure definition resource.
        IStructureDefinitionAccessor accessor =
                provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);

        // Assert: a usable structure definition accessor is handed out for the requested URI.
        assertNotNull("provideStructureDefinitionAccessor must not return null for a structure definition URI",
                accessor);
        assertThat("the returned object must implement IStructureDefinitionAccessor",
                accessor, Matchers.instanceOf(IStructureDefinitionAccessor.class));

        // The lookup is delegated to the supplied collaborators, they must stay untouched otherwise.
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
