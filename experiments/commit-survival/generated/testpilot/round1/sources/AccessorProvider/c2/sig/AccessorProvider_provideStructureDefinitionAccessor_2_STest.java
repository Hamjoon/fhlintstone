package de.fhlintstone.accessors;

import java.net.URI;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

public class AccessorProvider_provideStructureDefinitionAccessor_2_STest {

    @Test
    public void testProvideStructureDefinitionAccessor() throws Exception {
        final URI structureDefinitionUri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

        // Test double for the provider under test.
        AccessorProvider provider = Mockito.mock(AccessorProvider.class);

        // The accessor that the provider is expected to hand out for the given URI.
        IStructureDefinitionAccessor expectedAccessor = Mockito.mock(IStructureDefinitionAccessor.class);

        Mockito.when(provider.provideStructureDefinitionAccessor(structureDefinitionUri))
               .thenReturn(expectedAccessor);

        // When
        IStructureDefinitionAccessor actualAccessor = provider.provideStructureDefinitionAccessor(structureDefinitionUri);

        // Then
        assertNotNull("provideStructureDefinitionAccessor must deliver an accessor for a resolvable URI",
                actualAccessor);
        assertSame("the accessor resolved for the requested StructureDefinition URI must be returned",
                expectedAccessor, actualAccessor);

        Mockito.verify(provider, Mockito.times(1)).provideStructureDefinitionAccessor(structureDefinitionUri);
    }
}
