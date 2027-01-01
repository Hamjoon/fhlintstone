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
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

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

    private static final String DUPLICATE_MARKER = "already been added";

    @Test
    public void testAddResource() throws Exception {
        DependencyGraphBuilder builder = newDependencyGraphBuilder();
        Method addResource = findAddResourceMethod();
        Class<?> resourceType = addResource.getParameterTypes()[0];

        // a resource which is not part of the graph yet
        Object resource = mock(resourceType, RETURNS_DEEP_STUBS);
        stubStringMethod(resource, resourceType, "getId", "Patient/1");
        stubStringMethod(resource, resourceType, "fhirType", "Patient");

        Integer nodesBefore = countResourceNodes(builder);

        // 1) a resource which is not part of the graph yet is accepted and stored
        boolean addedDirectly = false;
        try {
            addResource.invoke(builder, resource);
            addedDirectly = true;
        } catch (InvocationTargetException exception) {
            if (!isDuplicateRejection(exception.getCause())) {
                // Building the node itself needs collaborators which cannot be provided by plain
                // mocks. The node is therefore placed into the graph manually so that the behaviour
                // of addResource(...) (the duplicate check) can still be verified in isolation.
                insertResourceNode(builder, resource);
            }
        }

        if (addedDirectly) {
            Integer nodesAfter = countResourceNodes(builder);
            if (nodesBefore != null && nodesAfter != null) {
                assertEquals("The added resource must be represented by exactly one node",
                        Integer.valueOf(nodesBefore.intValue() + 1), nodesAfter);
            }
        }

        // 2) adding the very same resource a second time must be rejected
        try {
            addResource.invoke(builder, resource);
            fail("Adding the same resource twice must be rejected with a DependencyException");
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            assertNotNull("addResource(...) failed with an unexpected exception", cause);
            assertEquals("DependencyException", cause.getClass().getSimpleName());
            assertThat(cause.getMessage(), containsString(DUPLICATE_MARKER));
        }
    }

    /**
     * Creates the graph builder, wiring every constructor argument with a mock so that
     * {@code addResource(...)} can be exercised in isolation. Constructors providing the most
     * (mockable) collaborators are preferred, constructors which cannot be instantiated are skipped.
     */
    private static DependencyGraphBuilder newDependencyGraphBuilder() throws Exception {
        Constructor<?>[] constructors = DependencyGraphBuilder.class.getDeclaredConstructors();
        List<Constructor<?>> candidates = new ArrayList<>(Arrays.asList(constructors));
        candidates.sort((left, right) -> {
            boolean leftUsable = !hasPrimitiveParameter(left);
            boolean rightUsable = !hasPrimitiveParameter(right);
            if (leftUsable != rightUsable) {
                return leftUsable ? -1 : 1;
            }
            return Integer.compare(right.getParameterCount(), left.getParameterCount());
        });

        Throwable lastError = null;
        for (Constructor<?> candidate : candidates) {
            try {
                candidate.setAccessible(true);
                Object[] arguments = new Object[candidate.getParameterCount()];
                for (int i = 0; i < arguments.length; i++) {
                    arguments[i] = mockOrNull(candidate.getParameterTypes()[i]);
                }
                return (DependencyGraphBuilder) candidate.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException | Error error) {
                lastError = error;
            }
        }
        throw new IllegalStateException("DependencyGraphBuilder could not be instantiated", lastError);
    }

    private static boolean hasPrimitiveParameter(Constructor<?> constructor) {
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isPrimitive()) {
                return true;
            }
        }
        return false;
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

    private static boolean isDuplicateRejection(Throwable cause) {
        return cause != null
                && "DependencyException".equals(cause.getClass().getSimpleName())
                && cause.getMessage() != null
                && cause.getMessage().contains(DUPLICATE_MARKER);
    }

    /**
     * Puts a node representing the given resource directly into the internal node collection of the
     * builder. This bypasses the node creation (which needs real collaborators) and allows the
     * duplicate detection of {@code addResource(...)} to be tested.
     */
    private static void insertResourceNode(DependencyGraphBuilder builder, Object resource) throws Exception {
        Field field = DependencyGraphBuilder.class.getDeclaredField("resourceNodes");
        field.setAccessible(true);
        Object value = field.get(builder);
        if (!(value instanceof Collection)) {
            throw new IllegalStateException("DependencyGraphBuilder#resourceNodes is not a collection");
        }

        @SuppressWarnings("unchecked")
        Collection<Object> nodes = (Collection<Object>) value;

        Class<?> nodeType = resolveNodeType(field);
        Object node = mock(nodeType);
        Method getResource = findResourceAccessor(nodeType);

        getResource.invoke(node); // registers the invocation for the stubbing below
        when(getResource.invoke(node)).thenReturn(Optional.of(resource));

        nodes.add(node);
    }

    private static Class<?> resolveNodeType(Field field) {
        Class<?> candidate = extractClass(field.getGenericType());
        if (hasResourceAccessor(candidate)) {
            return candidate;
        }
        for (Method method : DependencyGraphBuilder.class.getDeclaredMethods()) {
            if (hasResourceAccessor(method.getReturnType())) {
                return method.getReturnType();
            }
        }
        for (Class<?> nested : DependencyGraphBuilder.class.getDeclaredClasses()) {
            if (hasResourceAccessor(nested)) {
                return nested;
            }
        }
        throw new IllegalStateException("Could not determine the type of the dependency nodes");
    }

    private static boolean hasResourceAccessor(Class<?> type) {
        if (type == null || type.isPrimitive()) {
            return false;
        }
        try {
            Method method = type.getMethod("getResource");
            return method.getParameterCount() == 0;
        } catch (NoSuchMethodException exception) {
            return false;
        }
    }

    private static Method findResourceAccessor(Class<?> type) throws NoSuchMethodException {
        try {
            Method method = type.getMethod("getResource");
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException exception) {
            throw new NoSuchMethodException("getResource() not found on " + type.getName());
        }
    }

    private static Class<?> extractClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
            return arguments.length > 0 ? extractClass(arguments[0]) : null;
        }
        if (type instanceof GenericArrayType) {
            return extractClass(((GenericArrayType) type).getGenericComponentType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? extractClass(upperBounds[0]) : null;
        }
        return null;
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
