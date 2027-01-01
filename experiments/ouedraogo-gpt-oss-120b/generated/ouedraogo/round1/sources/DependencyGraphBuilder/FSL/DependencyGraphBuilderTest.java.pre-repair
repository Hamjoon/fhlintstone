package de.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.IResourceUtilities.ResourceURIContents;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link DependencyGraphBuilder}.
 *
 * The tests use Mockito to provide lightweight stubs for the collaborators
 * {@link IPackageRegistry}, {@link IResourceUtilities},
 * {@link IFrameworkTypeLocator} and {@link IDependencyResourceVisitor}.  All
 * public behaviour of {@code DependencyGraphBuilder} is exercised:
 *
 * <ul>
 *   <li>adding resources (including duplicate detection)</li>
 *   <li>building a graph and ensuring that the visitor is invoked</li>
 *   <li>the {@code collect(..)} overloads – normal dependency, dependency with
 *       fallback and error handling when a URI cannot be parsed</li>
 *   <li>the internal logic that decides whether a newly discovered node should be
 *       enqueued for further visitation (framework‑type present vs absent)</li>
 * </ul>
 *
 * The tests do **not** rely on any external FHIR packages – all required
 * objects are created in‑memory.
 */
public class DependencyGraphBuilderTest {

    private IPackageRegistry packageRegistry;
    private IResourceUtilities resourceUtilities;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IDependencyResourceVisitor dependencyResourceVisitor;
    private DependencyGraphBuilder builder;

    /** A constant URI used for the synthetic test resources. */
    private static final URI TEST_URI = URI.create("http://example.org/fhir/StructureDefinition/Test");

    /** A simple {@link TypeName} used as a dummy framework type. */
    private static final TypeName DUMMY_FRAMEWORK_TYPE = TypeName.get(String.class);

    @Before
    public void setUp() {
        // ----------------------------------------------------------------------
        // Create mocks for all collaborators.
        // ----------------------------------------------------------------------
        packageRegistry = mock(IPackageRegistry.class);
        resourceUtilities = mock(IResourceUtilities.class);
        frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        dependencyResourceVisitor = mock(IDependencyResourceVisitor.class);

        // ----------------------------------------------------------------------
        // Common stubbing shared by many tests.
        // ----------------------------------------------------------------------
        // readResourceURI(resource) → a ResourceURIContents containing TEST_URI
        ResourceURIContents uriContents = mock(ResourceURIContents.class);
        when(uriContents.uri()).thenReturn(Optional.of(TEST_URI));
        when(resourceUtilities.readResourceURI(any(IBaseResource.class))).thenReturn(uriContents);

        // parseResourceURI(string) → a ResourceURIContents containing TEST_URI
        ResourceURIContents parsedContents = mock(ResourceURIContents.class);
        when(parsedContents.uri()).thenReturn(Optional.of(TEST_URI));
        when(resourceUtilities.parseResourceURI(anyString())).thenReturn(parsedContents);

        // framework type locator always returns a dummy type (unless overridden)
        when(frameworkTypeLocator.determineType(any(URI.class))).thenReturn(Optional.of(DUMMY_FRAMEWORK_TYPE));

        // Build the object under test.
        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                dependencyResourceVisitor);
    }

    // ----------------------------------------------------------------------
    // Helper methods
    // ----------------------------------------------------------------------
    private IBaseResource createDummyResource() {
        // Using a concrete HAPI resource keeps the test simple.
        return mock(IBaseResource.class);
    }

    // ----------------------------------------------------------------------
    // 1. addResource – happy path
    // ----------------------------------------------------------------------
    @Test
    public void addResource_successfulAddsNode() throws Exception {
        IBaseResource resource = createDummyResource();

        // Act
        builder.addResource(resource);
        IDependencyGraph graph = builder.build();

        // Assert – the graph must contain exactly one node whose URI matches TEST_URI
        assertThat(graph.getNodes(), hasSize(1));
        IDependencyNode node = graph.getNodes().get(0);
        assertEquals(TEST_URI, node.getResourceURI());
        assertTrue(node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
    }

    // ----------------------------------------------------------------------
    // 2. addResource – duplicate detection
    // ----------------------------------------------------------------------
    @Test(expected = DependencyException.class)
    public void addResource_duplicateThrowsException() throws Exception {
        IBaseResource resource = createDummyResource();

        builder.addResource(resource);
        // second addition of the *same* instance must fail
        builder.addResource(resource);
    }

    // ----------------------------------------------------------------------
    // 3. build – visitor is invoked for each resource node that has a
    //    concrete IBaseResource attached.
    // ----------------------------------------------------------------------
    @Test
    public void build_invokesVisitorForEachResource() throws Exception {
        IBaseResource resource1 = createDummyResource();
        IBaseResource resource2 = createDummyResource();

        // Two distinct resources → two distinct nodes
        builder.addResource(resource1);
        builder.addResource(resource2);

        // Stub the visitor to call back into the collector – this mimics a real
        // dependency discovery step.
        doAnswer(invocation -> {
            IBaseResource visited = invocation.getArgument(0);
            IDependencyCollector collector = invocation.getArgument(1);
            // For the first resource we add a simple dependency, for the second we add
            // a dependency with a fallback.
            if (visited == resource1) {
                collector.collect("http://example.org/fhir/StructureDefinition/Dep1", IDependency.Origin.TYPE_CODE);
            } else if (visited == resource2) {
                collector.collect(
                        "http://example.org/fhir/StructureDefinition/Dep2",
                        IDependency.Origin.BASE_DEFINITION,
                        "http://example.org/fhir/StructureDefinition/Fallback2");
            }
            return null;
        }).when(dependencyResourceVisitor).visit(any(IBaseResource.class), any(IDependencyCollector.class));

        // Act
        IDependencyGraph graph = builder.build();

        // Verify that the visitor was called twice (once per resource)
        verify(dependencyResourceVisitor, times(2)).visit(any(IBaseResource.class), any(IDependencyCollector.class));

        // ------------------------------------------------------------------
        // Verify that the collected dependencies are present in the graph.
        // ------------------------------------------------------------------
        assertThat(graph.getDependencies(), hasSize(2));

        // Dependency without fallback
        IDependency dep1 = graph.getDependencies().stream()
                .filter(d -> d.getOrigin() == IDependency.Origin.TYPE_CODE)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing TYPE_CODE dependency"));
        assertEquals(TEST_URI, dep1.getDependent().getResourceURI());
        assertThat(dep1.getDependency().getResourceURI().toString(), containsString("Dep1"));
        assertFalse(dep1.getFallback().isPresent());

        // Dependency with fallback
        IDependency dep2 = graph.getDependencies().stream()
                .filter(d -> d.getOrigin() == IDependency.Origin.BASE_DEFINITION)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing BASE_DEFINITION dependency"));
        assertEquals(TEST_URI, dep2.getDependent().getResourceURI());
        assertThat(dep2.getDependency().getResourceURI().toString(), containsString("Dep2"));
        assertTrue(dep2.getFallback().isPresent());
        assertThat(dep2.getFallback().get().getResourceURI().toString(), containsString("Fallback2"));
    }

    // ----------------------------------------------------------------------
    // 4. collect – normal dependency (no fallback)
    // ----------------------------------------------------------------------
    @Test
    public void collect_simpleDependency_isRecorded() throws Exception {
        // Prepare a resource whose visitor will invoke collect(...)
        IBaseResource resource = createDummyResource();
        builder.addResource(resource);

        // Visitor simply records a dependency
        doAnswer(invocation -> {
            IDependencyCollector collector = invocation.getArgument(1);
            collector.collect("http://example.org/fhir/StructureDefinition/DepSimple", IDependency.Origin.TYPE_PROFILE);
            return null;
        }).when(dependencyResourceVisitor).visit(any(IBaseResource.class), any(IDependencyCollector.class));

        IDependencyGraph graph = builder.build();

        // Verify the graph contains exactly one dependency
        assertThat(graph.getDependencies(), hasSize(1));
        IDependency dep = graph.getDependencies().get(0);
        assertEquals(IDependency.Origin.TYPE_PROFILE, dep.getOrigin());
        assertThat(dep.getDependency().getResourceURI().toString(), containsString("DepSimple"));
        assertFalse(dep.getFallback().isPresent());
    }

    // ----------------------------------------------------------------------
    // 5. collect – dependency with fallback
    // ----------------------------------------------------------------------
    @Test
    public void collect_dependencyWithFallback_isRecorded() throws Exception {
        IBaseResource resource = createDummyResource();
        builder.addResource(resource);

        doAnswer(invocation -> {
            IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(
                    "http://example.org/fhir/StructureDefinition/DepWithFallback",
                    IDependency.Origin.COMPOSE_CODE_SYSTEM,
                    "http://example.org/fhir/StructureDefinition/FallbackNode");
            return null;
        }).when(dependencyResourceVisitor).visit(any(IBaseResource.class), any(IDependencyCollector.class));

        IDependencyGraph graph = builder.build();

        assertThat(graph.getDependencies(), hasSize(1));
        IDependency dep = graph.getDependencies().get(0);
        assertEquals(IDependency.Origin.COMPOSE_CODE_SYSTEM, dep.getOrigin());
        assertThat(dep.getDependency().getResourceURI().toString(), containsString("DepWithFallback"));
        assertTrue(dep.getFallback().isPresent());
        assertThat(dep.getFallback().get().getResourceURI().toString(), containsString("FallbackNode"));
    }

    // ----------------------------------------------------------------------
    // 6. findOrCreateNode – when the package registry resolves a resource
    //    (i.e. getUniqueResource returns a non‑empty Optional)
    // ----------------------------------------------------------------------
    @Test
    public void findOrCreateNode_resolvesResourceFromPackageRegistry() throws Exception {
        // Configure the package registry to return a concrete resource for the URI.
        IBaseResource resolved = createDummyResource();
        when(packageRegistry.getUniqueResource(TEST_URI)).thenReturn(Optional.of(resolved));

        // The visitor will *not* add any further dependencies – we only want to ensure
        // that the node created from the resolved resource is present in the final
        // graph.
        doNothing().when(dependencyResourceVisitor).visit(any(IBaseResource.class), any(IDependencyCollector.class));

        // Add a *different* resource that refers to the same URI via a dependency.
        IBaseResource starter = createDummyResource();
        builder.addResource(starter);

        // Visitor creates a dependency that points to TEST_URI.
        doAnswer(invocation -> {
            IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(TEST_URI.toString(), IDependency.Origin.TYPE_CODE);
            return null;
        }).when(dependencyResourceVisitor).visit(eq(starter), any(IDependencyCollector.class));

        IDependencyGraph graph = builder.build();

        // The graph should contain two nodes:
        // 1. the starter node (resource present)
        // 2. the resolved node (resource present, created via the package registry)
        assertThat(graph.getNodes(), hasSize(2));

        // Verify that the resolved node indeed carries the *resolved* resource.
        IDependencyNode resolvedNode = graph.getNode(TEST_URI)
                .orElseThrow(() -> new AssertionError("Resolved node missing"));
        assertTrue(resolvedNode.getResource().isPresent());
        assertSame(resolved, resolvedNode.getResource().get());
    }

    // ----------------------------------------------------------------------
    // 7. findOrCreateNode – when the package registry cannot resolve the URI
    //    (i.e. getUniqueResource returns empty).  The node should be created
    //    without a framework type and be enqueued for later visitation.
    // ----------------------------------------------------------------------
    @Test
    public void findOrCreateNode_unresolvedUri_createsNodeWithoutFrameworkType() throws Exception {
        // Package registry cannot resolve the URI.
        when(packageRegistry.getUniqueResource(TEST_URI)).thenReturn(Optional.empty());

        // Framework type locator returns empty for this particular URI – simulate a
        // situation where the type is unknown.
        when(frameworkTypeLocator.determineType(TEST_URI)).thenReturn(Optional.empty());

        // Visitor does nothing – we are only interested in the node creation path.
        doNothing().when(dependencyResourceVisitor).visit(any(IBaseResource.class), any(IDependencyCollector.class));

        // Create a starter resource that will depend on the unresolved URI.
        IBaseResource starter = createDummyResource();
        builder.addResource(starter);

        doAnswer(invocation -> {
            IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(TEST_URI.toString(), IDependency.Origin.TYPE_CODE);
            return null;
        }).when(dependencyResourceVisitor).visit(eq(starter), any(IDependencyCollector.class));

        // Build the graph.
        IDependencyGraph graph = builder.build();

        // The graph must contain the starter node and the newly created node.
        assertThat(graph.getNodes(), hasSize(2));

        IDependencyNode createdNode = graph.getNode(TEST_URI)
                .orElseThrow(() -> new AssertionError("Created node missing"));
        // No framework type → the node will be scheduled for later processing.
        assertFalse(createdNode.getFrameworkType().isPresent());
        // No resource attached because the registry could not resolve it.
        assertFalse(createdNode.getResource().isPresent());
    }

    // ----------------------------------------------------------------------
    // 8. findOrCreateNode – invalid URI parsing leads to DependencyException
    // ----------------------------------------------------------------------
    @Test(expected = DependencyException.class)
    public void findOrCreateNode_invalidUri_throwsDependencyException() throws Exception {
        // Make parseResourceURI return a ResourceURIContents with an empty Optional.
        ResourceURIContents badContents = mock(ResourceURIContents.class);
        when(badContents.uri()).thenReturn(Optional.empty());
        when(resourceUtilities.parseResourceURI(anyString())).thenReturn(badContents);

        // Add a starter resource.
        IBaseResource starter = createDummyResource();
        builder.addResource(starter);

        // Visitor tries to collect a dependency whose URI cannot be parsed.
        doAnswer(invocation -> {
            IDependencyCollector collector = invocation.getArgument(1);
            collector.collect("not-a-valid-uri", IDependency.Origin.TYPE_CODE);
            return null;
        }).when(dependencyResourceVisitor).visit(eq(starter), any(IDependencyCollector.class));

        // The build step should now fail with DependencyException.
        builder.build();
    }

    // ----------------------------------------------------------------------
    // 9. determineFrameworkType – when the resource URI is missing the method
    //    returns Optional.empty().
    // ----------------------------------------------------------------------
    @Test
    public void determineFrameworkType_missingUri_returnsEmpty() throws Exception {
        // readResourceURI returns a ResourceURIContents with empty Optional.
        ResourceURIContents emptyUriContents = mock(ResourceURIContents.class);
        when(emptyUriContents.uri()).thenReturn(Optional.empty());
        when(resourceUtilities.readResourceURI(any(IBaseResource.class))).thenReturn(emptyUriContents);

        // Use reflection to invoke the private method (allowed for testing private logic).
        java.lang.reflect.Method method = DependencyGraphBuilder.class
                .getDeclaredMethod("determineFrameworkType", IBaseResource.class);
        method.setAccessible(true);

        IBaseResource dummy = createDummyResource();
        Optional<TypeName> result = (Optional<TypeName>) method.invoke(builder, dummy);
        assertFalse("Expected empty Optional when URI cannot be determined", result.isPresent());
    }

    // ----------------------------------------------------------------------
    // 10. addResource – when readResourceURI throws IllegalArgumentException the
    //     builder must wrap it in a DependencyException.
    // ----------------------------------------------------------------------
    @Test(expected = DependencyException.class)
    public void addResource_resourceUtilitiesThrows_wrapsInDependencyException() throws Exception {
        IBaseResource badResource = createDummyResource();
        when(resourceUtilities.readResourceURI(badResource))
                .thenThrow(new IllegalArgumentException("bad URI"));

        // The call should be wrapped.
        builder.addResource(badResource);
    }
}
