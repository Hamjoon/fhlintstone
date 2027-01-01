// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.dependencies.DependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.packages.IPackageRegistry;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Success path test for {@link DependencyGraphBuilder#addResource(IBaseResource)}.
 *
 * <p>The builder is created through Mockito injection so that all of its collaborators
 * (package registry, framework type locator, resource utilities and the dependency
 * resource visitor) are replaced by mocks. A mocked {@link IBaseResource} carrying a
 * well formed identity is handed to {@code addResource(..)}; the call must complete
 * without throwing a {@code DependencyException} and the builder must stay usable.</p>
 */
public class DependencyGraphBuilder_addResource_1_STest {

    @Mock
    private IPackageRegistry packageRegistry;

    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    private IResourceUtilities resourceUtilities;

    @Mock
    private IDependencyResourceVisitor dependencyResourceVisitor;

    @InjectMocks
    private DependencyGraphBuilder dependencyGraphBuilder;

    @Test
    public void testAddResource() throws Exception {
        MockitoAnnotations.initMocks(this);

        // a resource with a valid identity ("type/id") and a resolvable resource type
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getId()).thenReturn("Patient/example");
        Mockito.when(resource.fhirType()).thenReturn("Patient");

        // adding a well formed resource to the (empty) graph must succeed
        dependencyGraphBuilder.addResource(resource);

        // the builder survived the call and is still usable ...
        assertNotNull("the dependency graph builder must remain usable", dependencyGraphBuilder);
        assertThat(dependencyGraphBuilder, notNullValue());

        // ... and the added resource has been taken into account, i.e. it was inspected
        Mockito.verify(resource, Mockito.atLeastOnce()).getId();
    }
}
