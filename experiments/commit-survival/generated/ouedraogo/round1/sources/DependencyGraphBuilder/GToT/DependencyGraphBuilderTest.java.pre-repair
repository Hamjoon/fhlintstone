package de.fhlintstone.fhir.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link DependencyGraphBuilder}.
 *
 * <p>The four collaborators of the builder are interfaces without any usable implementation in
 * the test scope, therefore they are supplied as Mockito doubles. {@link IBaseResource} instances
 * are doubles as well, because {@code FhirResourceType.fromResource(..)} requires genuine HAPI
 * model instances which cannot be created with the API available here.
 *
 * <p>Because of that last restriction, nodes that already carry a resource cannot be produced
 * through {@code addResource(..)}; they are seeded into the (private) node list of the builder
 * using the very same {@code DependencyNode} factory the production code uses. Everything below
 * that point (graph construction, dependency collection, node lookup/creation, fallback handling,
 * origin propagation) is exercised through the public {@code build()} call.
 */
public class DependencyGraphBuilderTest {

    private static final URI ROOT_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient");
    private static final URI OTHER_ROOT_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/observation");
    private static final URI DEPENDENCY_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient-name");
    private static final URI FALLBACK_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient-birthDate");
    private static final String UNPARSEABLE_DEPENDENCY = "this is not a uri";

    private IPackageRegistry packageRegistry;
    private IResourceUtilities resourceUtilities;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IDependencyResourceVisitor dependencyResourceVisitor;

    private DependencyGraphBuilder builder;

    @Before
    public void setUp() throws Exception {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.resourceUtilities = Mockito.mock(IResourceUtilities.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.dependencyResourceVisitor = Mockito.mock(IDependencyResourceVisitor.class);

        this.builder = new DependencyGraphBuilder(
                this.packageRegistry,
                this.resourceUtilities,
                this.frameworkTypeLocator,
                this.dependencyResourceVisitor);

        // Default behaviour: any syntactically valid URI string is parsed into matching contents.
        Mockito.when(this.resourceUtilities.parseResourceURI(Mockito.anyString()))
                .thenAnswer(invocation -> {
                    final String candidate = invocation.getArgument(0);
                    try {
                        return uriContents(Optional.of(URI.create(candidate)));
                    } catch (final IllegalArgumentException e) {
                        return uriContents(Optional.empty());
                    }
                });

        // Nothing is resolvable from a package registry and no type is known by default.
        Mockito.when(this.packageRegistry.getUniqueResource(Mockito.any(URI.class)))
                .thenReturn(Optional.<IBaseResource>empty());
        Mockito.when(this.frameworkTypeLocator.determineType(Mockito.any(URI.class)))
                .thenReturn(Optional.<TypeName>empty());
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorDoesNotTouchCollaborators() throws Exception {
        final DependencyGraphBuilder freshBuilder = new DependencyGraphBuilder(
                this.packageRegistry,
                this.resourceUtilities,
                this.frameworkTypeLocator,
                this.dependencyResourceVisitor);

        assertNotNull(freshBuilder);
        assertTrue("A freshly created builder must not contain any nodes",
                freshBuilder.build().getNodes().isEmpty());

        Mockito.verify(this.resourceUtilities, Mockito.never())
                .readResourceURI(Mockito.any(IBaseResource.class));
        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(URI.class));
        Mockito.verify(this.dependencyResourceVisitor, Mockito.never())
                .visit(Mockito.any(IBaseResource.class), Mockito.any(IDependencyCollector.class));
    }

    // ------------------------------------------------------------------
    // build()
    // ------------------------------------------------------------------

    @Test
    public void testBuildWithoutResourcesReturnsEmptyGraph() throws Exception {
        final IDependencyGraph graph = this.builder.build();

        assertNotNull(graph);
        assertTrue(graph.getNodes().isEmpty());
        assertTrue(graph.getDependencies().isEmpty());
        assertFalse(graph.getNode(ROOT_URI).isPresent());
    }

    @Test
    public void testBuildExposesResourceAndResourceTypeOfNode() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));

        final IDependencyGraph graph = this.builder.build();

        final IDependencyNode node = graph.getNode(ROOT_URI).orElseThrow();
        assertNotNull(node);
        assertTrue(node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_DEFINITION), node.getResourceType());
        assertThat(node.getResourceURI(), is(ROOT_URI));
    }

    @Test
    public void testBuildSkipsNodesWithoutResource() throws Exception {
        seedNodes(nodeWithoutResource(ROOT_URI));

        final IDependencyGraph graph = this.builder.build();

        assertEquals(1, graph.getNodes().size());
        assertFalse(graph.getNode(ROOT_URI).get().getResource().isPresent());
        Mockito.verify(this.dependencyResourceVisitor, Mockito.never())
                .visit(Mockito.any(IBaseResource.class), Mockito.any(IDependencyCollector.class));
    }

    @Test
    public void testBuildCollectsDependencyFromVisitedResource() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));
        resourceIsVisited(resource, collector ->
                collector.collect(DEPENDENCY_URI.toString(), IDependency.Origin.TYPE_CODE, null));

        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());

        final IDependency dependency = graph.getDependencies().get(0);
        assertThat(dependency.getDependent().getResourceURI(), is(ROOT_URI));
        assertThat(dependency.getDependency().getResourceURI(), is(DEPENDENCY_URI));
        assertEquals(IDependency.Origin.TYPE_CODE, dependency.getOrigin());
        assertFalse(dependency.getFallback().isPresent());

        Mockito.verify(this.packageRegistry).getUniqueResource(DEPENDENCY_URI);
        Mockito.verify(this.dependencyResourceVisitor, Mockito.times(1))
                .visit(Mockito.any(IBaseResource.class), Mockito.any(IDependencyCollector.class));
    }

    @Test
    public void testBuildRecordsFallbackDependency() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));
        resourceIsVisited(resource, collector ->
                collector.collect(DEPENDENCY_URI.toString(),
                        IDependency.Origin.TYPE_CODE, FALLBACK_URI.toString()));

        final IDependencyGraph graph = this.builder.build();

        assertEquals(3, graph.getNodes().size());
        final IDependency dependency = graph.getDependencies().get(0);
        assertTrue(dependency.getFallback().isPresent());
        assertThat(dependency.getFallback().get().getResourceURI(), is(FALLBACK_URI));

        Mockito.verify(this.packageRegistry).getUniqueResource(FALLBACK_URI);
    }

    @Test
    public void testBuildIgnoresEmptyFallback() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));
        resourceIsVisited(resource, collector ->
                collector.collect(DEPENDENCY_URI.toString(), IDependency.Origin.BASE_DEFINITION, ""));

        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        assertFalse(graph.getDependencies().get(0).getFallback().isPresent());
        Mockito.verify(this.packageRegistry, Mockito.never()).getUniqueResource(FALLBACK_URI);
    }

    @Test
    public void testBuildReusesExistingNodeForKnownDependencyUri() throws Exception {
        final IBaseResource first = Mockito.mock(IBaseResource.class);
        final IBaseResource second = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(first, ROOT_URI), nodeWithResource(second, OTHER_ROOT_URI));
        resourceIsVisited(first, collector ->
                collector.collect(DEPENDENCY_URI.toString(), IDependency.Origin.TYPE_CODE, null));
        resourceIsVisited(second, collector ->
                collector.collect(DEPENDENCY_URI.toString(), IDependency.Origin.TYPE_PROFILE, null));

        final IDependencyGraph graph = this.builder.build();

        assertEquals(3, graph.getNodes().size());
        assertEquals(2, graph.getDependencies().size());

        final IDependencyNode sharedNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        final Set<IDependency.Origin> origins = new HashSet<>();
        for (final IDependency dependency : graph.getDependencies()) {
            assertSame(sharedNode, dependency.getDependency());
            origins.add(dependency.getOrigin());
        }
        assertEquals(2, origins.size());
        assertTrue(origins.contains(IDependency.Origin.TYPE_CODE));
        assertTrue(origins.contains(IDependency.Origin.TYPE_PROFILE));

        // The dependency node must only be looked up (and created) once.
        Mockito.verify(this.packageRegistry, Mockito.times(1)).getUniqueResource(DEPENDENCY_URI);
    }

    @Test
    public void testBuildResolvesFrameworkTypeForDependencyNode() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));
        Mockito.when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI))
                .thenReturn(Optional.of(TypeName.OBJECT));
        resourceIsVisited(resource, collector ->
                collector.collect(DEPENDENCY_URI.toString(), IDependency.Origin.TYPE_CODE, null));

        final IDependencyGraph graph = this.builder.build();

        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        assertEquals(Optional.of(TypeName.OBJECT), dependencyNode.getFrameworkType());

        Mockito.verify(this.frameworkTypeLocator, Mockito.times(1)).determineType(DEPENDENCY_URI);
        // A node with a known framework type is not descended into any further.
        Mockito.verify(this.dependencyResourceVisitor, Mockito.times(1))
                .visit(Mockito.any(IBaseResource.class), Mockito.any(IDependencyCollector.class));
    }

    @Test
    public void testBuildThrowsIfDependencyUriCannotBeParsed() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));
        Mockito.when(this.resourceUtilities.parseResourceURI(UNPARSEABLE_DEPENDENCY))
                .thenReturn(uriContents(Optional.empty()));
        resourceIsVisited(resource, collector ->
                collector.collect(UNPARSEABLE_DEPENDENCY, IDependency.Origin.TYPE_CODE));

        try {
            this.builder.build();
            fail("Expected a DependencyException for an unparseable dependency URI");
        } catch (final DependencyException e) {
            assertEquals(
                    String.format("Resource URI %s cannot be parsed", UNPARSEABLE_DEPENDENCY),
                    e.getMessage());
        }
    }

    @Test
    public void testBuildCreatesUriOnlyNodeWhenResourceIsAmbiguous() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));
        Mockito.when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenThrow(new AmbiguousResourceURIException(DEPENDENCY_URI));
        resourceIsVisited(resource, collector ->
                collector.collect(DEPENDENCY_URI.toString(), IDependency.Origin.TYPE_CODE, null));

        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        assertFalse("Ambiguous resources must degrade to URI only nodes",
                dependencyNode.getResource().isPresent());
        assertEquals(1, graph.getDependencies().size());

        Mockito.verify(this.frameworkTypeLocator).determineType(DEPENDENCY_URI);
    }

    // ------------------------------------------------------------------
    // addResource(..)
    // ------------------------------------------------------------------

    @Test
    public void testAddResourceThrowsIfUriCannotBeDetermined() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(this.resourceUtilities.readResourceURI(resource))
                .thenReturn(uriContents(Optional.empty()));

        try {
            this.builder.addResource(resource);
            fail("Expected a DependencyException when the resource URI is empty");
        } catch (final DependencyException e) {
            assertEquals("Unable to determine URI for resource", e.getMessage());
        }

        Mockito.verify(this.frameworkTypeLocator, Mockito.never()).determineType(Mockito.any(URI.class));
    }

    @Test
    public void testAddResourceWrapsIllegalArgumentException() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IllegalArgumentException cause = new IllegalArgumentException("not a FHIR resource");
        Mockito.when(this.resourceUtilities.readResourceURI(resource)).thenThrow(cause);

        try {
            this.builder.addResource(resource);
            fail("Expected a DependencyException wrapping the IllegalArgumentException");
        } catch (final DependencyException e) {
            assertEquals("Unable to create node for resource", e.getMessage());
            assertSame(cause, e.getCause());
        }
    }

    @Test
    public void testAddResourceThrowsIfResourceIsAlreadyAdded() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        seedNodes(nodeWithResource(resource, ROOT_URI));

        try {
            this.builder.addResource(resource);
            fail("Expected a DependencyException for an already added resource");
        } catch (final DependencyException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("already been added"));
        }

        // The rejected resource must not have been appended to the graph.
        assertEquals(1, this.builder.build().getNodes().size());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IResourceUtilities.ResourceURIContents uriContents(final Optional<URI> uri) {
        final IResourceUtilities.ResourceURIContents contents =
                Mockito.mock(IResourceUtilities.ResourceURIContents.class);
        Mockito.when(contents.uri()).thenReturn(uri);
        return contents;
    }

    private static IDependencyNode nodeWithResource(final IBaseResource resource, final URI uri) {
        return DependencyNode.builder()
                .withResource(Optional.of(resource))
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .withResourceURI(uri)
                .withFrameworkType(Optional.empty())
                .build();
    }

    private static IDependencyNode nodeWithoutResource(final URI uri) {
        return DependencyNode.builder()
                .withResourceURI(uri)
                .withFrameworkType(Optional.empty())
                .build();
    }

    /**
     * Seeds the builder with pre-created nodes. Required because {@code addResource(..)} runs the
     * resource through {@code FhirResourceType.fromResource(..)}, which needs a genuine HAPI model
     * instance that cannot be produced with the API available to this test.
     */
    @SuppressWarnings("unchecked")
    private void seedNodes(final IDependencyNode... nodes) throws Exception {
        final Field field = DependencyGraphBuilder.class.getDeclaredField("resourceNodes");
        field.setAccessible(true);
        final List<IDependencyNode> resourceNodes = (List<IDependencyNode>) field.get(this.builder);
        resourceNodes.addAll(Arrays.asList(nodes));
    }

    private interface VisitorBehaviour {
        void visit(IDependencyCollector collector) throws DependencyException;
    }

    private void resourceIsVisited(final IBaseResource resource, final VisitorBehaviour behaviour)
            throws DependencyException {
        Mockito.doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            behaviour.visit(collector);
            return null;
        }).when(this.dependencyResourceVisitor)
          .visit(Mockito.same(resource), Mockito.any(IDependencyCollector.class));
    }
}
