package de.fhlintstone.accessors;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class AccessorProvider_provideCodeSystemAccessor_5_SBTest {

    @Test
    public void testProvideCodeSystemAccessor() {
        // given a provider that reports FHIR version R4
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);

        AccessorProvider provider = new AccessorProvider(contextProvider, packageRegistry);

        // when a resource of the expected type is handed in
        ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(new CodeSystem());

        // then an accessor for code systems is returned
        assertThat(accessor, Matchers.notNullValue());
        assertThat(accessor, Matchers.instanceOf(ICodeSystemAccessor.class));

        // and a resource that is no code system is rejected
        try {
            provider.provideCodeSystemAccessor(new ValueSet());
            fail("Expected an IllegalArgumentException for a resource that is not a CodeSystem");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("org.hl7.fhir.r4.model.CodeSystem"));
        }
    }
}
