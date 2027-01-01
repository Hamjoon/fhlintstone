// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource)
public class AccessorProvider_provideStructureDefinitionAccessor_1_STest {

    @Test
    public void testProvideStructureDefinitionAccessor() throws AmbiguousResourceURIException {
        // given: a provider that is wired with mocked collaborators
        final IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        // the constructor expects the context provider first and the package registry second
        final AccessorProvider accessorProvider = new AccessorProvider(contextProvider, packageRegistry);

        // and: the resource the accessor should be created for
        final IBaseResource resource = Mockito.mock(IBaseResource.class);

        // when: the structure definition accessor is requested
        final IStructureDefinitionAccessor accessor =
                accessorProvider.provideStructureDefinitionAccessor(resource);

        // then: a non-null accessor for the structure definition is returned
        assertThat("provideStructureDefinitionAccessor must return an accessor for the given resource.",
                accessor, Matchers.notNullValue());
    }
}
