// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.AccessorProvider
// public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource)
public class AccessorProvider_provideStructureDefinitionAccessor_1_STest {

    @Test
    public void testProvideStructureDefinitionAccessor() {
        // Arrange: the provider needs its collaborators (package registry + context provider)
        IPackageRegistry packageRegistry = mock(IPackageRegistry.class);
        IContextProvider contextProvider = mock(IContextProvider.class);
        AccessorProvider provider = new AccessorProvider(packageRegistry, contextProvider);

        // Act: a (mocked) base resource is handed to the provider
        IBaseResource resource = mock(IBaseResource.class);
        IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(resource);

        // Assert: a structure definition accessor is created for the given resource
        assertNotNull("provideStructureDefinitionAccessor must return an accessor", accessor);
    }
}
