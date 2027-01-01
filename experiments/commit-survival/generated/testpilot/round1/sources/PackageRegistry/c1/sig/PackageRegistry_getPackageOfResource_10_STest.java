// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.net.URI;
import java.util.Arrays;
import java.util.Optional;

import org.junit.Test;

import de.fhlintstone.packages.PackageRegistry;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PackageRegistry_getPackageOfResource_10_STest {

    @Test
    public void testGetPackageOfResource() throws Exception {
        // given
        URI knownResourceURI = URI.create("http://example.org/fhir/StructureDefinition/example-questionnaire");
        URI unknownResourceURI = URI.create("http://example.org/fhir/Patient/4711");

        IFhirPackage owningPackage = Mockito.mock(IFhirPackage.class);
        Mockito.when(owningPackage.contains(knownResourceURI)).thenReturn(true);

        IFhirPackage unrelatedPackage = Mockito.mock(IFhirPackage.class);
        Mockito.when(unrelatedPackage.contains(knownResourceURI)).thenReturn(false);

        PackageRegistry registry = new PackageRegistry(Arrays.asList(owningPackage, unrelatedPackage));

        // when
        Optional<IFhirPackage> result = registry.getPackageOfResource(knownResourceURI);

        // then: the package that owns the resource is returned
        assertTrue("Expected a package for " + knownResourceURI, result.isPresent());
        assertSame(owningPackage, result.get());
        Mockito.verify(owningPackage).contains(knownResourceURI);

        // and then: a resource that is not contained in any package yields an empty result
        assertFalse("Expected no package for " + unknownResourceURI,
                registry.getPackageOfResource(unknownResourceURI).isPresent());

        // and then: a resource owned by more than one package is reported as ambiguous
        IFhirPackage secondOwningPackage = Mockito.mock(IFhirPackage.class);
        Mockito.when(secondOwningPackage.contains(knownResourceURI)).thenReturn(true);

        PackageRegistry ambiguousRegistry =
                new PackageRegistry(Arrays.asList(owningPackage, secondOwningPackage));

        try {
            ambiguousRegistry.getPackageOfResource(knownResourceURI);
            fail("Expected AmbiguousResourceURIException for " + knownResourceURI);
        } catch (AmbiguousResourceURIException expected) {
            assertNotNull(expected);
        }
    }
}
