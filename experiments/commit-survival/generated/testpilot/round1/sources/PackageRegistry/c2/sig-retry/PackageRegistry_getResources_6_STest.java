// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.List;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.fhir.IResourceUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI)
public class PackageRegistry_getResources_6_STest {

    /**
     * Creates a usable argument for the given parameter type without having to
     * reference the concrete type at compile time (the exact location/name of the
     * resource type enumeration is not needed here - any value will do, because the
     * registry has not been populated with any package).
     */
    private static Object createArgument(Class<?> type) {
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (!type.isPrimitive() && !Modifier.isAbstract(type.getModifiers()) == false) {
            // interfaces / abstract classes (and normal classes) can be mocked
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    @Test
    public void testGetResources() throws Exception {
        // Collaborators of the registry are replaced by mocks so that the registry
        // can be tested in isolation (no real packages/context are loaded).
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);

        PackageRegistry packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);

        // Locate the lookup method under test (two parameters: resource type + URI).
        Method getResources = null;
        for (Method candidate : PackageRegistry.class.getMethods()) {
            if ("getResources".equals(candidate.getName())
                    && candidate.getParameterTypes().length == 2) {
                getResources = candidate;
                break;
            }
        }
        assertNotNull("PackageRegistry has to provide a two parameter getResources(..) method",
                getResources);

        // The concrete resource type is irrelevant here - the registry has not been
        // populated with any package yet, therefore every lookup has to stay empty.
        Object resourceType = createArgument(getResources.getParameterTypes()[0]);
        URI resourceUri = URI.create("Patient/example");

        Object result = getResources.invoke(packageRegistry, resourceType, resourceUri);

        assertTrue("getResources(..) has to deliver a list", result instanceof List);

        @SuppressWarnings("unchecked")
        List<?> resources = (List<?>) result;

        // The lookup must never return null, it always delivers an (immutable) list...
        assertThat(resources, Matchers.notNullValue());
        // ... and since no resources are known, that list has to be empty.
        assertEquals(0, resources.size());
    }
}
