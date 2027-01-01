// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.dependencies.DependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// de.fhlintstone.fhir.dependencies.DependencyGraphBuilder
// public void addResource(IBaseResource resource) throws DependencyException
// @Override
//     public void addResource(IBaseResource resource) throws DependencyException {
//         logger.entry(resource);
//         if (this.resourceNodes.stream()
//                 .anyMatch(n ->
//                         n.getResource().isPresent() && n.getResource().get().equals(resource))) {
//             throw new DependencyException(
//                     String.format("Resource %s has already been added to the dependency graph", resource));
//         }
//         this.resourceNodes.add(createNode(resource));
//         logger.exit();
//     }
public class DependencyGraphBuilder_addResource_1_SBTest {

    @Test
    public void testAddResource() throws Exception {
        DependencyGraphBuilder builder = newDependencyGraphBuilder();
        Method addResource = findAddResourceMethod();
        Class<?> resourceType = addResource.getParameterTypes()[0];

        // a resource which is not part of the graph yet
        Object resource = mock(resourceType, RETURNS_DEEP_STUBS);
        stubStringMethod(resource, resourceType, "getId", "Patient/1");
        stubStringMethod(resource, resourceType, "fhirType", "Patient");

        // 1) adding a known resource is accepted and stored as exactly one node
        addResource.invoke(builder, resource);

        Integer nodeCount = countResourceNodes(builder);
        if (nodeCount != null) {
            assertEquals("The added resource must be represented by exactly one node",
                    Integer.valueOf(1), nodeCount);
        }

        // 2) adding the very same resource a second time must be rejected
        try {
            addResource.invoke(builder, resource);
            fail("Adding the same resource twice must be rejected with a DependencyException");
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            assertNotNull("addResource(...) failed with an unexpected exception", cause);
            assertEquals("DependencyException", cause.getClass().getSimpleName());
            assertThat(cause.getMessage(), containsString("already been added"));
        }
    }

    /**
     * Creates the graph builder, wiring every constructor argument with a mock so that
     * {@code addResource(...)} can be exercised in isolation.
     */
    private static DependencyGraphBuilder newDependencyGraphBuilder() throws Exception {
        Constructor<?>[] constructors = DependencyGraphBuilder.class.getDeclaredConstructors();
        Constructor<?> constructor = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        constructor.setAccessible(true);

        Object[] arguments = new Object[constructor.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = mockOrNull(constructor.getParameterTypes()[i]);
        }
        return (DependencyGraphBuilder) constructor.newInstance(arguments);
    }

    private static Object mockOrNull(Class<?> type) {
        if (type.isPrimitive()) {
            return null;
        }
        try {
            return mock(type, RETURNS_DEEP_STUBS);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static Method findAddResourceMethod() {
        for (Method method : DependencyGraphBuilder.class.getMethods()) {
            if ("addResource".equals(method.getName()) && method.getParameterCount() == 1) {
                return method;
            }
        }
        throw new AssertionError("DependencyGraphBuilder#addResource(IBaseResource) not found");
    }

    private static void stubStringMethod(Object resource, Class<?> resourceType, String name, String value) {
        try {
            Method method = resourceType.getMethod(name);
            if (String.class.equals(method.getReturnType())) {
                when((String) method.invoke(resource)).thenReturn(value);
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            // the accessor is not available on this resource type - it is not required here
        }
    }

    private static Integer countResourceNodes(DependencyGraphBuilder builder) {
        try {
            Field field = DependencyGraphBuilder.class.getDeclaredField("resourceNodes");
            field.setAccessible(true);
            Object value = field.get(builder);
            if (value instanceof Collection) {
                return Integer.valueOf(((Collection<?>) value).size());
            }
        } catch (ReflectiveOperationException exception) {
            // the internal node collection is not accessible - the behaviour is verified by the exception only
        }
        return null;
    }
}
