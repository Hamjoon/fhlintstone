// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.lang.reflect.Constructor;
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

    /**
     * Builds a PackageRegistry through whichever constructor accepts an IContextProvider,
     * supplying a stand-in for every additional collaborator the constructor demands
     * (e.g. the resource utilities). This keeps the test independent of the exact
     * collaborator type/signature while still exercising the real registry logic.
     */
    private static PackageRegistry newRegistry(IContextProvider contextProvider) throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : PackageRegistry.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length > 0 && IContextProvider.class.equals(parameterTypes[0])) {
                chosen = candidate;
                break;
            }
        }
        assertNotNull("PackageRegistry must provide a constructor taking an IContextProvider", chosen);
        chosen.setAccessible(true);

        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        arguments[0] = contextProvider;
        for (int i = 1; i < parameterTypes.length; i++) {
            arguments[i] = collaboratorFor(parameterTypes[i]);
        }
        return (PackageRegistry) chosen.newInstance(arguments);
    }

    private static Object collaboratorFor(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable mockingProblem) {
            try {
                Constructor<?> fallback = type.getDeclaredConstructor();
                fallback.setAccessible(true);
                return fallback.newInstance();
            } catch (Throwable instantiationException) {
                return null;
            }
        }
    }

    @Test
    public void testGetPackageOfResource() throws Exception {
        // A registry that is not backed by any loaded package must never resolve a resource URI.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        PackageRegistry registry = newRegistry(contextProvider);

        // Ignore whatever the construction itself may have done with the provider.
        Mockito.reset(contextProvider);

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
