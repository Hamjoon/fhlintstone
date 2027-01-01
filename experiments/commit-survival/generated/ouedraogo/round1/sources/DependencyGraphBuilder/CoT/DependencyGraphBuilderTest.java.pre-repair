/*
 * Unit tests for de.fhlintstone.fhir.dependencies.DependencyGraphBuilder
 */
package de.fhlintstone.fhir.dependencies;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit 4 test suite covering {@link DependencyGraphBuilder}.
 *
 * <p>All collaborators of the builder ({@link IPackageRegistry}, {@link IResourceUtilities},
 * {@link IFrameworkTypeLocator} and {@link IDependencyResourceVisitor}) are supplied as test doubles so
 * that the builder logic can be verified in isolation.</p>
 */
public class DependencyGraphBuilderTest {

    private static final URI ROOT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/root");
    private static final URI DEPENDENCY_URI = URI.create("http://hl7.org/fhir/StructureDefinition/dependency");
    private static final URI SECOND_DEPENDENCY_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/second-dependency");
    private static final URI FALLBACK_URI = URI.create("http://hl7.org/fhir/StructureDefinition/fallback");

    private static final String ROOT_REFERENCE = "StructureDefinition/root";
    private static final String DEPENDENCY_REFERENCE = "StructureDefinition/dependency";
    private static final String SECOND_DEPENDENCY_REFERENCE = "StructureDefinition/second-dependency";
    private static final String FALLBACK_REFERENCE = "StructureDefinition/fallback";
    private static final String UNPARSEABLE_REFERENCE = "!!!not-a-resource!!!";

    private IPackageRegistry packageRegistry;
    private IResourceUtilities resourceUtilities;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IDependencyResourceVisitor dependencyResourceVisitor;
    private DependencyGraphBuilder dependencyGraphBuilder;

    @Before
    public void setUp() {
        this.packageRegistry = mock(IPackageRegistry.class);
        this.resourceUtilities = mock(IResourceUtilities.class);
        this.frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        this.dependencyResourceVisitor = mock(IDependencyResourceVisitor.class);
        this.dependencyGraphBuilder = new DependencyGraphBuilder(
                this.packageRegistry,
                this.resourceUtilities,
                this.frameworkTypeLocator,
                this.dependencyResourceVisitor);
    }

    // ---------------------------------------------------------------------------------------------
    // helper methods
    // ---------------------------------------------------------------------------------------------

    /** Creates a {@link IResourceUtilities.ResourceURIContents} test double exposing the given URI. */
    private static IResourceUtilities.ResourceURIContents contentsOf(final Optional<URI> uri) {
        final IResourceUtilities.ResourceURIContents contents =
                mock(IResourceUtilities.ResourceURIContents.class);
        when(contents.uri()).thenReturn(uri);
        return contents;
    }

    /** Creates an {@link IDependencyNode} test double for the given URI/resource/framework type. */
    private static IDependencyNode nodeFor(
            final URI resourceURI, final IBaseResource resource, final Optional<TypeName> frameworkType) {
        final IDependencyNode node = mock(IDependencyNode.class);
        when(node.getResourceURI()).thenReturn(resourceURI);
        when(node.getResource()).thenReturn(Optional.ofNullable(resource));
        when(node.getResourceType())
                .thenReturn(resource == null
                        ? Optional.<FhirResourceType>empty()
                        : Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        when(node.getFrameworkType()).thenReturn(frameworkType);
        return node;
    }

    /** Seeds the private node collection of the builder under test. */
    private void registerNode(final IDependencyNode node) throws Exception {
        final Field field = DependencyGraphBuilder.class.getDeclaredField("resourceNodes");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        final List<IDependencyNode> nodes =
                (List<IDependencyNode>) field.get(this.dependencyGraphBuilder);
        nodes.add(node);
    }

    /** Makes the visitor collect a single dependency while visiting {@code resource}. */
    private void visiting(final IBaseResource resource, final String dependency) throws DependencyException {
        doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(dependency, IDependency.Origin.TYPE_CODE);
            return null;
        }).when(this.dependencyResourceVisitor).visit(eq(resource), any(IDependencyCollector.class));
    }

    private static URI uriOf(final IDependencyGraph graph, final URI resourceURI) {
        assertTrue("expected a node for " + resourceURI, graph.getNode(resourceURI).isPresent());
        return graph.getNode(resourceURI).get().getResourceURI();
    }

    // ---------------------------------------------------------------------------------------------
    // constructor
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testConstructorInitialisesBuilder() throws Exception {
        final DependencyGraphBuilder underTest = new DependencyGraphBuilder(
                this.packageRegistry,
                this.resourceUtilities,
                this.frameworkTypeLocator,
                this.dependencyResourceVisitor);

        assertNotNull("constructor must return a usable builder", underTest);

        final IDependencyGraph graph = underTest.build();
        assertNotNull("build() must always return a graph", graph);
        assertTrue("a freshly created builder must not contain any node", graph.getNodes().isEmpty());
        assertTrue("a freshly created builder must not contain any dependency", graph.getDependencies().isEmpty());
    }

    // ---------------------------------------------------------------------------------------------
    // addResource - happy paths / basic behaviour
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testAddResourceRejectsEmptyResourceUri() throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        when(this.resourceUtilities.readResourceURI(resource)).thenReturn(contentsOf(Optional.empty()));

        try {
            this.dependencyGraphBuilder.addResource(resource);
            fail("expected a DependencyException for a resource without URI");
        } catch (final DependencyException e) {
            assertEquals("Unable to determine URI for resource", e.getMessage());
        }

        verify(this.frameworkTypeLocator, never()).determineType(any(URI.class));
    }

    @Test
    public void testAddResourceWrapsIllegalArgumentException() throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        final IllegalArgumentException cause = new IllegalArgumentException("broken resource");
        when(this.resourceUtilities.readResourceURI(resource)).thenThrow(cause);

        try {
            this.dependencyGraphBuilder.addResource(resource);
            fail("expected a DependencyException wrapping the IllegalArgumentException");
        } catch (final DependencyException e) {
            assertEquals("Unable to create node for resource", e.getMessage());
            assertNotNull("the original cause must be preserved", e.getCause());
            assertEquals(cause, e.getCause());
        }
    }

    @Test
    public void testAddResourceRejectsDuplicateResource() throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        // simulate a previously added resource
        registerNode(nodeFor(ROOT_URI, resource, Optional.empty()));

        try {
            this.dependencyGraphBuilder.addResource(resource);
            fail("adding the same resource twice must be rejected");
        } catch (final DependencyException e) {
            assertTrue("unexpected message: " + e.getMessage(),
                    e.getMessage().contains("already been added to the dependency graph"));
        }

        // the duplicate check happens before node creation - no collaborator may be touched
        verify(this.resourceUtilities, never()).readResourceURI(any(IBaseResource.class));
    }

    // ---------------------------------------------------------------------------------------------
    // build - basic behaviour
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testBuildWithoutResourcesProducesEmptyGraph() throws Exception {
        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertNotNull(graph);
        assertTrue(graph.getNodes().isEmpty());
        assertTrue(graph.getDependencies().isEmpty());
        assertFalse(graph.getNode(ROOT_URI).isPresent());
        verify(this.dependencyResourceVisitor, never())
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void testBuildKeepsResourcelessNodeWithoutVisitingIt() throws Exception {
        registerNode(nodeFor(ROOT_URI, null, Optional.empty()));

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(1, graph.getNodes().size());
        assertEquals(ROOT_URI, uriOf(graph, ROOT_URI));
        assertTrue(graph.getDependencies().isEmpty());
        verify(this.dependencyResourceVisitor, never())
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void testBuildResolvesCollectedDependencyByUriOnly() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());
        visiting(rootResource, DEPENDENCY_REFERENCE);

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(DEPENDENCY_URI, uriOf(graph, DEPENDENCY_URI));
        assertFalse("unresolvable dependency must stay resource-less",
                graph.getNode(DEPENDENCY_URI).get().getResource().isPresent());

        assertEquals(1, graph.getDependencies().size());
        final IDependency dependency = graph.getDependencies().get(0);
        assertEquals(ROOT_URI, dependency.getDependent().getResourceURI());
        assertEquals(DEPENDENCY_URI, dependency.getDependency().getResourceURI());
        assertEquals(IDependency.Origin.TYPE_CODE, dependency.getOrigin());
        assertFalse("no fallback has been supplied", dependency.getFallback().isPresent());
    }

    @Test
    public void testBuildResolvesDependencyFromPackageRegistry() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        final IBaseResource dependencyResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenReturn(Optional.of(dependencyResource));
        when(this.resourceUtilities.readResourceURI(dependencyResource))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());
        visiting(rootResource, DEPENDENCY_REFERENCE);

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(DEPENDENCY_URI, uriOf(graph, DEPENDENCY_URI));
        assertTrue("the resolved resource must be attached to the node",
                graph.getNode(DEPENDENCY_URI).get().getResource().isPresent());

        // the resolved dependency is a real resource and therefore gets visited as well
        verify(this.dependencyResourceVisitor, times(2))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
        verify(this.dependencyResourceVisitor).visit(eq(dependencyResource), any(IDependencyCollector.class));
    }

    @Test
    public void testBuildPropagatesDependencyExceptionFromVisitor() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        final DependencyException boom = new DependencyException("visitor failed");
        doThrow(boom).when(this.dependencyResourceVisitor)
                .visit(eq(rootResource), any(IDependencyCollector.class));

        try {
            this.dependencyGraphBuilder.build();
            fail("the DependencyException of the visitor must propagate");
        } catch (final DependencyException e) {
            assertEquals("visitor failed", e.getMessage());
        }
    }

    // ---------------------------------------------------------------------------------------------
    // edge cases of dependency resolution
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testBuildFailsWhenDependencyReferenceCannotBeParsed() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(UNPARSEABLE_REFERENCE))
                .thenReturn(contentsOf(Optional.empty()));
        doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(UNPARSEABLE_REFERENCE, IDependency.Origin.TYPE_CODE);
            return null;
        }).when(this.dependencyResourceVisitor).visit(eq(rootResource), any(IDependencyCollector.class));

        try {
            this.dependencyGraphBuilder.build();
            fail("an unparseable dependency reference must fail the build");
        } catch (final DependencyException e) {
            assertEquals(String.format("Resource URI %s cannot be parsed", UNPARSEABLE_REFERENCE), e.getMessage());
        }

        verify(this.packageRegistry, never()).getUniqueResource(any(URI.class));
    }

    @Test
    public void testBuildFallsBackToUriOnlyNodeForAmbiguousResource() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenThrow(new AmbiguousResourceURIException(DEPENDENCY_URI));
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());
        visiting(rootResource, DEPENDENCY_REFERENCE);

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(DEPENDENCY_URI, uriOf(graph, DEPENDENCY_URI));
        assertFalse("ambiguous resources must degrade to a URI only node",
                graph.getNode(DEPENDENCY_URI).get().getResource().isPresent());
        assertEquals(1, graph.getDependencies().size());
        verify(this.frameworkTypeLocator).determineType(DEPENDENCY_URI);
    }

    @Test
    public void testBuildDoesNotDescendIntoKnownFrameworkTypes() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        final IBaseResource dependencyResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenReturn(Optional.of(dependencyResource));
        when(this.resourceUtilities.readResourceURI(dependencyResource))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        // a HAPI/Fhlintstone type is known => do not enqueue the node
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI))
                .thenReturn(Optional.of(mock(TypeName.class)));
        visiting(rootResource, DEPENDENCY_REFERENCE);

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(DEPENDENCY_URI, uriOf(graph, DEPENDENCY_URI));
        // only the root resource is visited, the known type stops the traversal
        verify(this.dependencyResourceVisitor, times(1))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
        verify(this.dependencyResourceVisitor, never())
                .visit(eq(dependencyResource), any(IDependencyCollector.class));
    }

    @Test
    public void testSelfReferencingDependencyDoesNotRecurseInfinitely() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(ROOT_REFERENCE))
                .thenReturn(contentsOf(Optional.of(ROOT_URI)));
        visiting(rootResource, ROOT_REFERENCE);

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(1, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());
        final IDependency dependency = graph.getDependencies().get(0);
        assertEquals(ROOT_URI, dependency.getDependent().getResourceURI());
        assertEquals(ROOT_URI, dependency.getDependency().getResourceURI());
        verify(this.dependencyResourceVisitor, times(1))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void testCollectCreatesFallbackNode() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.resourceUtilities.parseResourceURI(FALLBACK_REFERENCE))
                .thenReturn(contentsOf(Optional.of(FALLBACK_URI)));
        when(this.packageRegistry.getUniqueResource(any(URI.class))).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(any(URI.class))).thenReturn(Optional.empty());

        doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(DEPENDENCY_REFERENCE, IDependency.Origin.TYPE_PROFILE, FALLBACK_REFERENCE);
            return null;
        }).when(this.dependencyResourceVisitor).visit(eq(rootResource), any(IDependencyCollector.class));

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(3, graph.getNodes().size());
        assertEquals(FALLBACK_URI, uriOf(graph, FALLBACK_URI));

        assertEquals(1, graph.getDependencies().size());
        final IDependency dependency = graph.getDependencies().get(0);
        assertTrue("the fallback node must be attached", dependency.getFallback().isPresent());
        assertEquals(FALLBACK_URI, dependency.getFallback().get().getResourceURI());
        assertEquals(IDependency.Origin.TYPE_PROFILE, dependency.getOrigin());
    }

    @Test
    public void testCollectTreatsEmptyFallbackAsAbsent() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());

        doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(DEPENDENCY_REFERENCE, IDependency.Origin.TYPE_CODE, "");
            return null;
        }).when(this.dependencyResourceVisitor).visit(eq(rootResource), any(IDependencyCollector.class));

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());
        assertFalse("an empty fallback string must not create a fallback node",
                graph.getDependencies().get(0).getFallback().isPresent());
    }

    @Test
    public void testCollectMultipleDependenciesFromSameNode() throws Exception {
        final IBaseResource rootResource = mock(IBaseResource.class);
        registerNode(nodeFor(ROOT_URI, rootResource, Optional.empty()));

        when(this.resourceUtilities.parseResourceURI(DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(DEPENDENCY_URI)));
        when(this.resourceUtilities.parseResourceURI(SECOND_DEPENDENCY_REFERENCE))
                .thenReturn(contentsOf(Optional.of(SECOND_DEPENDENCY_URI)));
        when(this.packageRegistry.getUniqueResource(any(URI.class))).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(any(URI.class))).thenReturn(Optional.empty());

        doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(DEPENDENCY_REFERENCE, IDependency.Origin.TYPE_CODE);
            collector.collect(SECOND_DEPENDENCY_REFERENCE, IDependency.Origin.TYPE_PROFILE);
            return null;
        }).when(this.dependencyResourceVisitor).visit(eq(rootResource), any(IDependencyCollector.class));

        final IDependencyGraph graph = this.dependencyGraphBuilder.build();

        assertEquals(3, graph.getNodes().size());
        assertEquals(2, graph.getDependencies().size());

        final List<URI> collected = new ArrayList<>();
        for (final IDependency dependency : graph.getDependencies()) {
            assertEquals(ROOT_URI, dependency.getDependent().getResourceURI());
            collected.add(dependency.getDependency().getResourceURI());
        }
        assertTrue(collected.contains(DEPENDENCY_URI));
        assertTrue(collected.contains(SECOND_DEPENDENCY_URI));
    }

    @Test
    public void testCollectBeforeBuildFailsWithIllegalStateException() throws Exception {
        final Class<?> innerClass = Class.forName(
                "de.fhlintstone.fhir.dependencies.DependencyGraphBuilder$InternalDependencyGraphBuilder");
        final Constructor<?> constructor = innerClass.getDeclaredConstructor(DependencyGraphBuilder.class);
        constructor.setAccessible(true);
        final IDependencyCollector collector = (IDependencyCollector) constructor.newInstance(this.dependencyGraphBuilder);

        try {
            collector.collect(DEPENDENCY_REFERENCE, IDependency.Origin.TYPE_CODE);
            fail("collecting without a current node must fail");
        } catch (final IllegalStateException e) {
            assertEquals("Current node not set (implementation error)", e.getMessage());
        }
    }

    @Test
    public void testBuildCanBeInvokedRepeatedly() throws Exception {
        final IDependencyNode node = nodeFor(ROOT_URI, null, Optional.empty());
        registerNode(node);

        final IDependencyGraph first = this.dependencyGraphBuilder.build();
        final IDependencyGraph second = this.dependencyGraphBuilder.build();

        assertEquals(1, first.getNodes().size());
        assertEquals(1, second.getNodes().size());
        assertEquals(ROOT_URI, uriOf(second, ROOT_URI));
        assertTrue(first.getDependencies().isEmpty());
        assertTrue(second.getDependencies().isEmpty());
    }
}
