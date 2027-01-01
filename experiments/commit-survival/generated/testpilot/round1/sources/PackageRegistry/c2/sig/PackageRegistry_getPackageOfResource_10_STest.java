// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.net.URI;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException
public class PackageRegistry_getPackageOfResource_10_STest {

    @Test
    public void testGetPackageOfResource() throws Exception {
        // A registry that is not backed by any loaded package must never resolve a resource URI.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        PackageRegistry registry = new PackageRegistry(contextProvider);

        URI resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

        Optional<IFhirPackage> result = registry.getPackageOfResource(resourceURI);

        // The contract guarantees a non-null Optional instead of null.
        assertNotNull("getPackageOfResource must return an Optional, never null", result);

        // Nothing was registered, therefore no package can own the requested resource.
        assertThat("an unregistered resource URI must not be mapped to a package",
                result, Matchers.is(Optional.<IFhirPackage>empty()));
        assertFalse("an unregistered resource URI must not be mapped to a package", result.isPresent());

        // The lookup is deterministic: repeated calls deliver the same outcome.
        Optional<IFhirPackage> repeatResult = registry.getPackageOfResource(resourceURI);
        assertThat(repeatResult, Matchers.is(Optional.<IFhirPackage>empty()));
        assertThat(repeatResult, Matchers.equalTo(result));

        // The registry stays usable after a miss (no state corruption, no unexpected exception).
        Optional<IFhirPackage> otherResult = registry.getPackageOfResource(
                URI.create("http://hl7.org/fhir/ValueSet/administrative-gender"));
        assertThat(otherResult, Matchers.is(Optional.<IFhirPackage>empty()));

        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
