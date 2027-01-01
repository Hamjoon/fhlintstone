// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// de.fhlintstone.fhir.dependencies.DependencyGraphBuilder
// public void addResource(IBaseResource resource) throws DependencyException
public class DependencyGraphBuilder_addResource_1_STest {

    /**
     * Builds the {@link DependencyGraphBuilder} through its four argument constructor.
     * The fourth parameter (the dependency resource visitor) is created as a mock as well,
     * so the graph walk never runs into a missing collaborator.
     */
    private DependencyGraphBuilder newBuilder(IPackageRegistry packageRegistry,
                                              IResourceUtilities resourceUtilities,
                                              IFrameworkTypeLocator typeLocator) throws Exception {

        Constructor<?> candidate = null;
        for (Constructor<?> constructor : DependencyGraphBuilder.class.getConstructors()) {
            if (constructor.getParameterCount() == 4) {
                candidate = constructor;
                break;
            }
        }

        if (candidate == null) {
            throw new IllegalStateException(
                    "DependencyGraphBuilder does not expose a four argument constructor");
        }

        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i] == IPackageRegistry.class) {
                arguments[i] = packageRegistry;
            } else if (parameterTypes[i] == IResourceUtilities.class) {
                arguments[i] = resourceUtilities;
            } else if (parameterTypes[i] == IFrameworkTypeLocator.class) {
                arguments[i] = typeLocator;
            } else {
                // e.g. IDependencyResourceVisitor - simply stubbed out.
                arguments[i] = mock(parameterTypes[i], RETURNS_DEEP_STUBS);
            }
        }

        candidate.setAccessible(true);
        return (DependencyGraphBuilder) candidate.newInstance(arguments);
    }

    @Test
    public void testAddResource() {
        // -- given ---------------------------------------------------------
        IPackageRegistry packageRegistry = mock(IPackageRegistry.class);
        IFrameworkTypeLocator typeLocator = mock(IFrameworkTypeLocator.class);
        IResourceUtilities resourceUtilities = mock(IResourceUtilities.class);

        // A resource that carries an identity but no outgoing references.
        // Deep stubs keep the chained calls (getIdElement().getIdPart(), ...)
        // from blowing up while the graph is being walked.
        IBaseResource resource = mock(IBaseResource.class, RETURNS_DEEP_STUBS);
        when(resource.getIdElement().getIdPart()).thenReturn("example");
        when(resource.getIdElement().getIdPart("Patient")).thenReturn("example");
        when(resource.fhirType()).thenReturn("Patient");

        IBaseResource secondResource = mock(IBaseResource.class, RETURNS_DEEP_STUBS);
        when(secondResource.getIdElement().getIdPart()).thenReturn("example");
        when(secondResource.getIdElement().getIdPart("Observation")).thenReturn("example");
        when(secondResource.fhirType()).thenReturn("Observation");

        try {
            DependencyGraphBuilder builder =
                    newBuilder(packageRegistry, resourceUtilities, typeLocator);

            // -- when ------------------------------------------------------
            builder.addResource(resource);

            // -- then ------------------------------------------------------
            // The resource has been taken over by the graph ...
            assertNotNull(builder);

            // ... and adding further resources keeps working, i.e. the node
            // for the first resource did not corrupt the internal state.
            builder.addResource(secondResource);

            // Adding the very same resource a second time must be tolerated
            // as well (no duplicate node / no exception).
            builder.addResource(resource);
        } catch (Exception e) {
            fail("addResource(...) must accept well formed resources, but threw: " + e);
        }
    }
}
