package de.fhlintstone.accessors;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

public class AccessorProvider_provideStructureDefinitionAccessor_1_SBTest {

    @Test
    public void testProvideStructureDefinitionAccessor() {
        // given: the context reports FHIR R4
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));

        // The cache is deliberately empty: the supplied resource is rejected by the
        // type check before any accessor lookup happens, therefore the cache is
        // never consulted.
        AccessorProvider cut = new AccessorProvider(contextProvider, () -> null);

        // given: a resource that is no org.hl7.fhir.r4.model.StructureDefinition
        IBaseResource resource = new CodeSystem();

        // when / then: the provider refuses the resource and reports the mismatch
        try {
            IStructureDefinitionAccessor accessor = cut.provideStructureDefinitionAccessor(resource);
            fail("Expected an IllegalArgumentException, but an accessor was returned: " + accessor);
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    is("Expected type org.hl7.fhir.r4.model.StructureDefinition, "
                            + "actual type org.hl7.fhir.r4.model.CodeSystem"));
        }

        // the FHIR version of the context is evaluated exactly once
        Mockito.verify(contextProvider).getFhirVersion();
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
