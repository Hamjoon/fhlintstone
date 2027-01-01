package de.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link DependencyGraphBuilder}.
 *
 * <p>All collaborating abstractions ({@link IPackageRegistry}, {@link IResourceUtilities},
 * {@link IFrameworkTypeLocator}, {@link IDependencyResourceVisitor} and
 * {@link IResourceUtilities.ResourceURIContents}) are supplied as stand-ins, because the class
 * under test receives them exclusively through its injected constructor. Assertions are made
 * exclusively against the published {@link IDependencyGraph} / {@link IDependency} /
 * {@link IDependencyNode} contracts.</p>
 */
public class DependencyGraphBuilderTest {

    private static final URI ROOT_URI = URI.create("http://example.org/fhir/StructureDefinition/RootProfile");
    private static final String ROOT_REF = ROOT_URI.toString();

    private static final URI SECOND_ROOT_URI =
            URI.create("http://example.org/fhir/StructureDefinition/SecondRootProfile");
    private static final String SECOND_ROOT_REF = SECOND_ROOT_URI.toString();

    private static final URI BASE_URI =
            URI.create("http://example.org/fhir/StructureDefinition/BaseProfile");
    private static final String BASE_REF = BASE_URI.toString();

    private static final URI FALLBACK_URI =
            URI.create("http://example.org/fhir/StructureDefinition/FallbackProfile");
    private static final String FALLBACK_REF = FALLBACK_URI.toString();

    private IPackageRegistry packageRegistry;
    private IResourceUtilities resourceUtilities;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IDependencyResourceVisitor dependencyResourceVisitor;

    private DependencyGraphBuilder graphBuilder;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.resourceUtilities = Mockito.mock(IResourceUtilities.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.dependencyResourceVisitor = Mockito.mock(IDependencyResourceVisitor.class);

        this.graphBuilder = new DependencyGraphBuilder(
                this.packageRegistry,
                this.resourceUtilities,
                this.frameworkTypeLocator,
                this.dependencyResourceVisitor);
    }

    // ----------------------------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------------------------

    /** Stand-in for {@link IResourceUtilities.ResourceURIContents} carrying the given URI. */
    private IResourceUtilities.ResourceURIContents uriContents(final URI uri) {
        final IResourceUtilities.ResourceURIContents contents =
                Mockito.mock(IResourceUtilities.ResourceURIContents.class);
        when(contents.uri()).thenReturn(Optional.ofNullable(uri));
        return contents;
    }

    /**
     * Creates a resource stand-in whose URI can be read successfully and which has no framework
     * type mapped yet.
     */
    private IBaseResource stubResource(final URI uri) {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        // defensive stub: FhirResourceType.fromResource may derive the resource type from the
        // FHIR type name of the resource
        when(resource.fhirType()).thenReturn("StructureDefinition");
        when(this.resourceUtilities.readResourceURI(resource)).thenReturn(uriContents(uri));
        when(this.frameworkTypeLocator.determineType(uri)).thenReturn(Optional.empty());
        return resource;
    }

    /** Makes the visitor emit exactly one dependency for every visited resource. */
    private void visitorCollects(
            final String dependency, final Origin origin, final String fallback) throws DependencyException {
        final Answer<Void> answer = invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            if (fallback == null) {
                collector.collect(dependency, origin);
            } else {
                collector.collect(dependency, origin, fallback);
            }
            return null;
        };
        doAnswer(answer)
                .when(this.dependencyResourceVisitor)
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    private static IDependencyNode requireNode(final IDependencyGraph graph, final URI uri) {
        return graph.getNode(uri).orElseThrow(() -> new AssertionError("Expected a node for " + uri));
    }

    /**
     * Supplies a stand-in for {@link TypeName}. No public factory for {@code TypeName} is part of
     * the API surface available to these tests, and the code under test only ever asks whether a
     * framework type is present or absent.
     */
    @SuppressWarnings("unchecked")
    private static Optional<TypeName> opaqueTypeName() {
        return (Optional<TypeName>) (Optional<?>) Optional.of("java.lang.String");
    }

    // ----------------------------------------------------------------------------------------
    // build() - empty graph
    // ----------------------------------------------------------------------------------------

    @Test
    public void buildWithoutAnyAddedResourceReturnsEmptyGraph() throws Exception {
        final IDependencyGraph graph = this.graphBuilder.build();

        assertNotNull("build() must always return a graph", graph);
        assertTrue("No nodes expected", graph.getNodes().isEmpty());
        assertTrue("No dependencies expected", graph.getDependencies().isEmpty());
        assertFalse("No node may be resolvable", graph.getNode(ROOT_URI).isPresent());
        verify(this.dependencyResourceVisitor, never()).visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    // ----------------------------------------------------------------------------------------
    // addResource() - typical use case
    // ----------------------------------------------------------------------------------------

    @Test
    public void addResourceRegistersResourceNodeWhichBuildVisits() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);

        this.graphBuilder.addResource(resource);
        final IDependencyGraph graph = this.graphBuilder.build();

        assertEquals("Exactly one node expected", 1, graph.getNodes().size());
        final IDependencyNode node = requireNode(graph, ROOT_URI);
        assertEquals(ROOT_URI, node.getResourceURI());
        assertTrue("The added resource must be retained", node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
        assertTrue("No framework type is mapped for " + ROOT_URI, node.getFrameworkType().isEmpty());
        assertTrue("Nothing was collected, so no dependencies may exist", graph.getDependencies().isEmpty());

        verify(this.dependencyResourceVisitor, times(1))
                .visit(Mockito.same(resource), any(IDependencyCollector.class));
    }

    // ----------------------------------------------------------------------------------------
    // addResource() - error scenarios
    // ----------------------------------------------------------------------------------------

    @Test
    public void addResourceRejectsAlreadyRegisteredResource() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);
        this.graphBuilder.addResource(resource);

        try {
            this.graphBuilder.addResource(resource);
            fail("Adding the same resource twice must raise a DependencyException");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("has already been added"));
        }

        assertEquals("The duplicate attempt must not add a further node", 1, this.graphBuilder.build().getNodes().size());
    }

    @Test
    public void addResourceFailsWhenResourceUriIsEmpty() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        when(this.resourceUtilities.readResourceURI(resource)).thenReturn(uriContents(null));

        try {
            this.graphBuilder.addResource(resource);
            fail("A resource without a URI must raise a DependencyException");
        } catch (final DependencyException e) {
            assertEquals("Unable to determine URI for resource", e.getMessage());
        }

        assertTrue("Failed resources must not be registered", this.graphBuilder.build().getNodes().isEmpty());
        verify(this.dependencyResourceVisitor, never()).visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void addResourceWrapsIllegalArgumentExceptionInDependencyException() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IllegalArgumentException cause = new IllegalArgumentException("unreadable resource");
        when(this.resourceUtilities.readResourceURI(resource)).thenThrow(cause);

        try {
            this.graphBuilder.addResource(resource);
            fail("An IllegalArgumentException must be wrapped into a DependencyException");
        } catch (final DependencyException e) {
            assertEquals("Unable to create node for resource", e.getMessage());
            assertSame("The original failure must be preserved as cause", cause, e.getCause());
        }

        assertTrue("Failed resources must not be registered", this.graphBuilder.build().getNodes().isEmpty());
    }

    // ----------------------------------------------------------------------------------------
    // build() - dependency collection
    // ----------------------------------------------------------------------------------------

    @Test
    public void buildResolvesCollectedDependencyIntoAdditionalNode() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);
        this.graphBuilder.addResource(resource);

        visitorCollects(BASE_REF, Origin.BASE_DEFINITION, null);
        when(this.resourceUtilities.parseResourceURI(BASE_REF)).thenReturn(uriContents(BASE_URI));
        when(this.packageRegistry.getUniqueResource(BASE_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(BASE_URI)).thenReturn(Optional.empty());

        final IDependencyGraph graph = this.graphBuilder.build();

        assertEquals("Root node plus dependency node expected", 2, graph.getNodes().size());
        final IDependencyNode baseNode = requireNode(graph, BASE_URI);
        assertEquals(BASE_URI, baseNode.getResourceURI());
        assertFalse("Unresolvable dependencies stay URI-only nodes", baseNode.getResource().isPresent());

        assertEquals("Exactly one dependency expected", 1, graph.getDependencies().size());
        final IDependency dependency = graph.getDependencies().get(0);
        assertEquals(ROOT_URI, dependency.getDependent().getResourceURI());
        assertEquals(BASE_URI, dependency.getDependency().getResourceURI());
        assertEquals(Origin.BASE_DEFINITION, dependency.getOrigin());
        assertFalse("No fallback was collected", dependency.getFallback().isPresent());

        assertEquals("The base node is depended upon by the root", 1, graph.getDependents(baseNode).size());
        verify(this.resourceUtilities, times(1)).parseResourceURI(BASE_REF);
    }

    @Test
    public void buildRecordsFallbackNodeWhenDependencyIsCollectedWithFallback() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);
        this.graphBuilder.addResource(resource);

        visitorCollects(BASE_REF, Origin.TYPE_CODE, FALLBACK_REF);
        when(this.resourceUtilities.parseResourceURI(BASE_REF)).thenReturn(uriContents(BASE_URI));
        when(this.resourceUtilities.parseResourceURI(FALLBACK_REF)).thenReturn(uriContents(FALLBACK_URI));
        when(this.packageRegistry.getUniqueResource(any(URI.class))).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(any(URI.class))).thenReturn(Optional.empty());

        final IDependencyGraph graph = this.graphBuilder.build();

        assertEquals("Root, dependency and fallback node expected", 3, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());
        final IDependency dependency = graph.getDependencies().get(0);
        assertEquals(Origin.TYPE_CODE, dependency.getOrigin());
        assertTrue("The fallback node must be recorded", dependency.getFallback().isPresent());
        assertEquals(FALLBACK_URI, dependency.getFallback().get().getResourceURI());
        assertTrue(requireNode(graph, FALLBACK_URI).getResource().isPresent() == false);
    }

    @Test
    public void buildReusesExistingNodeForSharedDependency() throws Exception {
        final IBaseResource first = stubResource(ROOT_URI);
        final IBaseResource second = stubResource(SECOND_ROOT_URI);
        this.graphBuilder.addResource(first);
        this.graphBuilder.addResource(second);

        visitorCollects(BASE_REF, Origin.BASE_DEFINITION, null);
        when(this.resourceUtilities.parseResourceURI(BASE_REF)).thenReturn(uriContents(BASE_URI));
        when(this.packageRegistry.getUniqueResource(BASE_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(BASE_URI)).thenReturn(Optional.empty());

        final IDependencyGraph graph = this.graphBuilder.build();

        assertEquals("Two roots sharing one dependency node", 3, graph.getNodes().size());
        assertEquals("Both roots contribute a dependency", 2, graph.getDependencies().size());
        final IDependencyNode baseNode = requireNode(graph, BASE_URI);
        assertEquals("The shared node must be visited only once", 1, graph.getDependents(baseNode).size() - 1);
        assertEquals(2, graph.getDependents(baseNode).size());
        verify(this.dependencyResourceVisitor, times(1))
                .visit(Mockito.same(requireNode(graph, BASE_URI).getResource().orElse(null)), any(IDependencyCollector.class));
    }

    @Test
    public void buildDoesNotDescendIntoNodesWithKnownFrameworkType() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);
        this.graphBuilder.addResource(resource);

        visitorCollects(BASE_REF, Origin.BASE_DEFINITION, null);
        when(this.resourceUtilities.parseResourceURI(BASE_REF)).thenReturn(uriContents(BASE_URI));
        when(this.packageRegistry.getUniqueResource(BASE_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(BASE_URI)).thenReturn(opaqueTypeName());

        final IDependencyGraph graph = this.graphBuilder.build();

        assertEquals("Root node plus dependency node expected", 2, graph.getNodes().size());
        assertTrue("The framework type must be stored on the node",
                requireNode(graph, BASE_URI).getFrameworkType().isPresent());
        verify(this.dependencyResourceVisitor, times(1))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    // ----------------------------------------------------------------------------------------
    // build() - registry failures
    // ----------------------------------------------------------------------------------------

    @Test
    public void buildFallsBackToUriOnlyNodeWhenResourceUriIsAmbiguous() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);
        this.graphBuilder.addResource(resource);

        visitorCollects(BASE_REF, Origin.BASE_DEFINITION, null);
        when(this.resourceUtilities.parseResourceURI(BASE_REF)).thenReturn(uriContents(BASE_URI));
        when(this.packageRegistry.getUniqueResource(BASE_URI))
                .thenThrow(new AmbiguousResourceURIException(BASE_URI));
        when(this.frameworkTypeLocator.determineType(BASE_URI)).thenReturn(Optional.empty());

        final IDependencyGraph graph = this.graphBuilder.build();

        assertEquals("The ambiguous dependency must still become a node", 2, graph.getNodes().size());
        final IDependencyNode baseNode = requireNode(graph, BASE_URI);
        assertFalse("An ambiguous dependency cannot carry a resource", baseNode.getResource().isPresent());
        assertEquals(1, graph.getDependencies().size());
        assertEquals(BASE_URI, graph.getDependencies().get(0).getDependency().getResourceURI());
    }

    @Test
    public void buildFailsWhenDependencyUriCannotBeParsed() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);
        this.graphBuilder.addResource(resource);

        final String invalidRef = "not a parsable uri";
        visitorCollects(invalidRef, Origin.BASE_DEFINITION, null);
        when(this.resourceUtilities.parseResourceURI(invalidRef)).thenReturn(uriContents(null));

        try {
            this.graphBuilder.build();
            fail("An unparsable dependency URI must raise a DependencyException");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("cannot be parsed"));
        }

        verify(this.packageRegistry, never()).getUniqueResource(any(URI.class));
    }

    // ----------------------------------------------------------------------------------------
    // repeatability
    // ----------------------------------------------------------------------------------------

    @Test
    public void buildCanBeInvokedRepeatedlyWithoutLosingNodes() throws Exception {
        final IBaseResource resource = stubResource(ROOT_URI);
        this.graphBuilder.addResource(resource);

        visitorCollects(BASE_REF, Origin.BASE_DEFINITION, null);
        when(this.resourceUtilities.parseResourceURI(BASE_REF)).thenReturn(uriContents(BASE_URI));
        when(this.packageRegistry.getUniqueResource(BASE_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(BASE_URI)).thenReturn(Optional.empty());

        final IDependencyGraph first = this.graphBuilder.build();
        final IDependencyGraph second = this.graphBuilder.build();

        assertEquals(2, first.getNodes().size());
        assertEquals("The registered resources must survive a second build", 2, second.getNodes().size());
        assertTrue(requireNode(second, ROOT_URI).getResource().isPresent());
        assertEquals(1, second.getDependencies().size());
        verify(this.dependencyResourceVisitor, times(2))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }
}
