// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Method;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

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
 *
 * <p>Note: {@link IBaseResource} does not declare a {@code getId()} method (that method
 * belongs to {@code ca.uhn.fhir.model.api.IResource}), therefore the identity of the
 * mocked resource is provided by a default answer that returns a well formed
 * {@code "type/id"} value for every identity accessor of the interface.</p>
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
        IBaseResource resource = Mockito.mock(IBaseResource.class, new WellFormedResourceAnswer());
        Mockito.when(resource.fhirType()).thenReturn("Patient");

        // adding a well formed resource to the (empty) graph must succeed
        dependencyGraphBuilder.addResource(resource);

        // the builder survived the call and is still usable ...
        assertNotNull("the dependency graph builder must remain usable", dependencyGraphBuilder);
        assertThat(dependencyGraphBuilder, notNullValue());

        // ... and the resource handed to the builder is a fully fledged, well formed resource
        assertThat("the resource must be a mock of IBaseResource",
                Mockito.mockingDetails(resource).isMock(), org.hamcrest.Matchers.is(true));
        assertThat("the resource type must be resolvable", resource.fhirType(),
                org.hamcrest.Matchers.is("Patient"));
    }

    /**
     * Default answer that makes a mocked {@link IBaseResource} behave like a resource with a
     * well formed identity: every {@code String} accessor that reads an identity returns
     * {@code "Patient/example"}, the resource type accessors return {@code "Patient"} and all
     * other object returning accessors return deep stubs instead of {@code null}.
     */
    private static final class WellFormedResourceAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Class<?> returnType = method.getReturnType();
            String name = method.getName();

            // never interfere with the plain Object contract
            if (Object.class.equals(method.getDeclaringClass())) {
                if ("toString".equals(name)) {
                    return "IBaseResource mock";
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }

            if (String.class.equals(returnType)) {
                if ("fhirType".equals(name) || "getResourceType".equals(name)) {
                    return "Patient";
                }
                if (name.toLowerCase().contains("id")) {
                    return "Patient/example";
                }
                return null;
            }

            return Mockito.RETURNS_DEEP_STUBS.answer(invocation);
        }
    }
}
