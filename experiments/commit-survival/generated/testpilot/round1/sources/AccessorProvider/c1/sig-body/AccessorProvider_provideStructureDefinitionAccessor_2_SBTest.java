// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.net.URI;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;

public class AccessorProvider_provideStructureDefinitionAccessor_2_SBTest {

    @Test
    public void testProvideStructureDefinitionAccessor() throws Exception {
        // given: a canonical URI that can be resolved to a StructureDefinition resource
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/patient");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("patient");
        structureDefinition.setName("Patient");
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/patient");
        structureDefinition.setKind(StructureDefinition.StructureDefinitionKind.COMPLEX_TYPE);

        final IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        Mockito.when(packageRegistry.resolve(uri)).thenReturn(structureDefinition);

        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        final AccessorProvider provider = new AccessorProvider(packageRegistry, contextProvider);

        // when: the accessor for the given URI is requested
        final IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(uri);

        // then: a non-null accessor is returned that wraps the resolved resource
        assertThat(accessor, is(notNullValue()));
        assertNotNull(accessor.getStructureDefinition());
        assertThat(accessor.getStructureDefinition(), is(sameInstance(structureDefinition)));
        assertEquals("patient", accessor.getId());
        assertEquals("http://hl7.org/fhir/StructureDefinition/patient", accessor.getUrl());

        // and: the URI has been resolved exactly once through the package registry
        Mockito.verify(packageRegistry).resolve(uri);
    }
}
