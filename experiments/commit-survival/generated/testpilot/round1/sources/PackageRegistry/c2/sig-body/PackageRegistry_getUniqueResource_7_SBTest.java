// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// de.fhlintstone.packages.PackageRegistry
// public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException
// @Override
//     public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
//         logger.entry(resourceURI);
//         final var result = this.resourcesByURI.get(resourceURI).stream()
//                 .map(info -> info.resource)
//                 .toList();
//         switch (result.size()) {
//             case 0:
//                 return logger.exit(Optional.empty());
//             case 1:
//                 return logger.exit(Optional.of(result.getFirst()));
//             default:
//                 throw logger.throwing(new AmbiguousResourceURIException(resourceURI));
//         }
//     }
public class PackageRegistry_getUniqueResource_7_SBTest {

    @Test
    public void testGetUniqueResource() throws Exception {
        // Build a PackageRegistry instance without relying on its (unknown) constructor
        // signature and let every invoked method fall through to the real implementation.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("A PackageRegistry instance is required for this test.", registry);

        // Locate the internal lookup table ('resourcesByURI'), possibly declared in a super class.
        Field resourcesByURIField = null;
        for (Class<?> current = PackageRegistry.class;
             current != null && resourcesByURIField == null;
             current = current.getSuperclass()) {
            try {
                resourcesByURIField = current.getDeclaredField("resourcesByURI");
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super class hierarchy
            }
        }
        assertNotNull("PackageRegistry must expose a 'resourcesByURI' lookup table.", resourcesByURIField);
        resourcesByURIField.setAccessible(true);

        // Provide an empty lookup table so that no resource is registered at all.
        Class<?> mapType = resourcesByURIField.getType();
        Object emptyLookupTable = null;
        if (mapType.isInterface()) {
            emptyLookupTable = new HashMap<>();
        } else {
            try {
                Constructor<?> emptyCtor = mapType.getDeclaredConstructor();
                emptyCtor.setAccessible(true);
                emptyLookupTable = emptyCtor.newInstance();
            } catch (ReflectiveOperationException ignored) {
                emptyLookupTable = new HashMap<>();
            }
        }
        if (!mapType.isInstance(emptyLookupTable)) {
            emptyLookupTable = new HashMap<>();
        }
        resourcesByURIField.set(registry, emptyLookupTable);

        final URI patientURI = URI.create("http://example.org/fhir/Patient/4711");
        final URI encounterURI = URI.create("http://example.org/fhir/Encounter/1");

        // Case 0: nothing is registered for the requested URI -> an empty Optional is returned.
        Optional<?> result = registry.getUniqueResource(patientURI);
        assertNotNull("getUniqueResource must never return null.", result);
        assertTrue("An unregistered URI must not resolve to any resource.", result.isEmpty());
        assertThat(result, Matchers.equalTo(Optional.empty()));

        // The behaviour is stable for further URIs and repeated lookups (no exception is thrown).
        assertThat(registry.getUniqueResource(encounterURI), Matchers.equalTo(Optional.empty()));
        assertThat(registry.getUniqueResource(patientURI), Matchers.equalTo(Optional.empty()));
    }
}
