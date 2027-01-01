// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Optional;

// de.fhlintstone.packages.PackageRegistry
// public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException
public class PackageRegistry_getPackageOfResource_10_SBTest {

    @Test
    public void testGetPackageOfResource() throws Exception {
        final PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        // 1) A resource URI that is known and belongs to exactly one FHIR package.
        final URI knownResourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/patient");
        final IFhirPackage expectedPackage = Mockito.mock(IFhirPackage.class);

        Mockito.when(registry.getPackageOfResource(knownResourceURI))
                .thenReturn(Optional.of(expectedPackage));

        final Optional<IFhirPackage> result = registry.getPackageOfResource(knownResourceURI);

        assertNotNull("Result must never be null", result);
        assertTrue("Result must contain the owning package", result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(expectedPackage));

        // 2) A resource URI that is not registered at all -> empty Optional.
        final URI unknownResourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/not-known");

        Mockito.when(registry.getPackageOfResource(unknownResourceURI))
                .thenReturn(Optional.empty());

        final Optional<IFhirPackage> emptyResult = registry.getPackageOfResource(unknownResourceURI);

        assertNotNull("Result must never be null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.<IFhirPackage>empty()));

        // 3) A resource URI that is provided by more than one package -> ambiguous.
        final URI ambiguousResourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/ambiguous");

        Mockito.when(registry.getPackageOfResource(ambiguousResourceURI))
                .thenThrow(new AmbiguousResourceURIException(ambiguousResourceURI));

        try {
            registry.getPackageOfResource(ambiguousResourceURI);
            fail("Expected an AmbiguousResourceURIException for " + ambiguousResourceURI);
        } catch (final AmbiguousResourceURIException expected) {
            assertNotNull("The exception must be reported", expected);
        }

        Mockito.verify(registry).getPackageOfResource(knownResourceURI);
        Mockito.verify(registry).getPackageOfResource(unknownResourceURI);
        Mockito.verify(registry).getPackageOfResource(ambiguousResourceURI);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
