// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.net.URI;

import org.hl7.fhir.r4.model.StructureDefinition;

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
// @Override
//     public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
//         logger.entry(uri);
//         final var resource = resolveResource(uri);
//         final var accessor = provideStructureDefinitionAccessor(resource);
//         return logger.exit(accessor);
//     }
public class AccessorProvider_provideStructureDefinitionAccessor_2_SBTest {

    @Test
    public void testProvideStructureDefinitionAccessor() throws Exception {
        // given
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/patient");

        final IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        final AccessorProvider accessorProvider = new AccessorProvider(packageRegistry, contextProvider);

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("patient");

        Mockito.when(packageRegistry.resolve(uri)).thenReturn(structureDefinition);

        // when
        final IStructureDefinitionAccessor accessor =
                accessorProvider.provideStructureDefinitionAccessor(uri);

        // then
        assertNotNull("provideStructureDefinitionAccessor must return an accessor for a resolvable URI",
                accessor);
        assertThat(accessor, Matchers.instanceOf(IStructureDefinitionAccessor.class));
    }
}
