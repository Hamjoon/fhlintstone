package de.fhlintstone.fhir.dependencies;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import com.palantir.javapoet.TypeName;

import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.IResourceUtilities.ResourceURIContents;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;

/**
 * Tests for {@link DependencyGraphBuilder}.
 */
public class DependencyGraphBuilderTest {

    private static final URI RESOURCE_URI = URI.create("http://hl7.org/fhir/StructureDefinition/my-resource");
    private static final URI OTHER_RESOURCE_URI = URI.create("http://hl7.org/fhir/StructureDefinition/my-other-resource");
    private static final URI DEPENDENCY_URI = URI.create("http://hl7.org/fhir/StructureDefinition/my-dependency");
    private static final URI FALLBACK_URI = URI.create("http://hl7.org/fhir/StructureDefinition/my-fallback");

    private IPackageRegistry packageRegistry;
    private IResourceUtilities resourceUtilities;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IDependencyResourceVisitor dependencyResourceVisitor;

    private DependencyGraphBuilder builder;

    @Before
    public void setUp() {
        this.packageRegistry = mock(IPackageRegistry.class);
        this.resourceUtilities = mock(IResourceUtilities.class);
        this.frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        this.dependencyResourceVisitor = mock(IDependencyResourceVisitor.class);
        this.builder = new DependencyGraphBuilder(
                this.packageRegistry,
                this.resourceUtilities,
                this.frameworkTypeLocator,
                this.dependencyResourceVisitor);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ResourceURIContents contentsOf(final URI uri) {
        final ResourceURIContents contents = mock(ResourceURIContents.class);
        when(contents.uri()).thenReturn(Optional.ofNullable(uri));
        return contents;
    }

    private IBaseResource stubResource(final String fhirType, final URI uri) {
        final IBaseResource resource = mock(IBaseResource.class);
        when(resource.fhirType()).thenReturn(fhirType);
        when(this.resourceUtilities.readResourceURI(resource)).thenReturn(contentsOf(uri));
        return resource;
    }

    private void stubParsedURI(final String resourceURI, final URI uri) {
        when(this.resourceUtilities.parseResourceURI(resourceURI)).thenReturn(contentsOf(uri));
    }

    private void stubVisitor(final IBaseResource visited, final String dependency,
            final Origin origin, final String fallback) {
        doAnswer(invocation -> {
            final IBaseResource current = invocation.getArgument(0);
            final IDependencyCollector collector = invocation.getArgument(1);
            if (current == visited) {
                if (fallback == null) {
                    collector.collect(dependency, origin);
                } else {
                    collector.collect(dependency, origin, fallback);
                }
            }
            return null;
        }).when(this.dependencyResourceVisitor).visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    // ------------------------------------------------------------------
    // build() without any resources
    // ------------------------------------------------------------------

    @Test
    public void testBuildWithoutAnyResourcesProducesEmptyGraph() throws Exception {
        final IDependencyGraph graph = this.builder.build();

        assertNotNull(graph);
        assertTrue(graph.getNodes().isEmpty());
        assertTrue(graph.getDependencies().isEmpty());
        assertFalse(graph.getNode(RESOURCE_URI).isPresent());
        verify(this.dependencyResourceVisitor, never()).visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    // ------------------------------------------------------------------
    // addResource()
    // ------------------------------------------------------------------

    @Test
    public void testAddResourceFailsWhenURIIsMissing() throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        when(resource.fhirType()).thenReturn("StructureDefinition");
        when(this.resourceUtilities.readResourceURI(resource)).thenReturn(contentsOf(null));

        try {
            this.builder.addResource(resource);
            fail("expected a DependencyException");
        } catch (final DependencyException e) {
            assertEquals("Unable to determine URI for resource", e.getMessage());
        }
    }

    @Test
    public void testAddResourceFailsWhenResourceUtilitiesThrows() throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        when(resource.fhirType()).thenReturn("StructureDefinition");
        when(this.resourceUtilities.readResourceURI(resource))
                .thenThrow(new IllegalArgumentException("cannot read the resource"));

        try {
            this.builder.addResource(resource);
            fail("expected a DependencyException");
        } catch (final DependencyException e) {
            assertEquals("Unable to create node for resource", e.getMessage());
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testAddResourceTwiceFails() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        this.builder.addResource(resource);

        try {
            this.builder.addResource(resource);
            fail("expected a DependencyException");
        } catch (final DependencyException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("has already been added to the dependency graph"));
        }
    }

    @Test
    public void testAddResourceCreatesNode() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        final TypeName typeName = mock(TypeName.class);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(typeName));

        this.builder.addResource(resource);

        final IDependencyGraph graph = this.builder.build();
        final Optional<IDependencyNode> node = graph.getNode(RESOURCE_URI);
        assertTrue(node.isPresent());
        assertEquals(RESOURCE_URI, node.get().getResourceURI());
        assertEquals(Optional.of(resource), node.get().getResource());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_DEFINITION), node.get().getResourceType());
        assertEquals(Optional.of(typeName), node.get().getFrameworkType());
    }

    // ------------------------------------------------------------------
    // dependency resolution
    // ------------------------------------------------------------------

    @Test
    public void testBuildCollectsDependencyWithFallback() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        stubParsedURI(DEPENDENCY_URI.toString(), DEPENDENCY_URI);
        stubParsedURI(FALLBACK_URI.toString(), FALLBACK_URI);
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI)).thenReturn(Optional.empty());
        when(this.packageRegistry.getUniqueResource(FALLBACK_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(FALLBACK_URI)).thenReturn(Optional.empty());

        stubVisitor(resource, DEPENDENCY_URI.toString(), Origin.TYPE_CODE, FALLBACK_URI.toString());

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(3, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());

        final IDependency dependency = graph.getDependencies().get(0);
        assertEquals(RESOURCE_URI, dependency.getDependent().getResourceURI());
        assertEquals(DEPENDENCY_URI, dependency.getDependency().getResourceURI());
        assertEquals(Origin.TYPE_CODE, dependency.getOrigin());
        assertTrue(dependency.getFallback().isPresent());
        assertEquals(FALLBACK_URI, dependency.getFallback().get().getResourceURI());

        assertEquals(1, graph.getDependencies(graph.getNode(RESOURCE_URI).get()).size());
        assertEquals(1, graph.getDependents(graph.getNode(DEPENDENCY_URI).get()).size());

        // all created nodes have a framework type, so nothing else is visited
        verify(this.dependencyResourceVisitor, times(1)).visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void testBuildCollectsDependencyWithoutFallback() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        stubParsedURI(DEPENDENCY_URI.toString(), DEPENDENCY_URI);
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());

        stubVisitor(resource, DEPENDENCY_URI.toString(), Origin.BASE_DEFINITION, null);

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());
        final IDependency dependency = graph.getDependencies().get(0);
        assertEquals(Origin.BASE_DEFINITION, dependency.getOrigin());
        assertFalse(dependency.getFallback().isPresent());
    }

    @Test
    public void testBuildCollectsDependencyWithEmptyFallback() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        stubParsedURI(DEPENDENCY_URI.toString(), DEPENDENCY_URI);
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI)).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());

        stubVisitor(resource, DEPENDENCY_URI.toString(), Origin.TYPE_CODE, "");

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());
        assertFalse(graph.getDependencies().get(0).getFallback().isPresent());
    }

    @Test
    public void testBuildFailsForUnparseableDependency() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        final String unparseable = "not a uri at all";
        when(this.resourceUtilities.parseResourceURI(unparseable)).thenReturn(contentsOf(null));

        stubVisitor(resource, unparseable, Origin.TYPE_CODE, null);

        this.builder.addResource(resource);

        try {
            this.builder.build();
            fail("expected a DependencyException");
        } catch (final DependencyException e) {
            assertEquals(String.format("Resource URI %s cannot be parsed", unparseable), e.getMessage());
        }
    }

    @Test
    public void testBuildHandlesAmbiguousResourceURI() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        stubParsedURI(DEPENDENCY_URI.toString(), DEPENDENCY_URI);
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenThrow(new AmbiguousResourceURIException(DEPENDENCY_URI));
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());

        stubVisitor(resource, DEPENDENCY_URI.toString(), Origin.TYPE_CODE, null);

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        assertFalse(dependencyNode.getResource().isPresent());
        assertFalse(dependencyNode.getResourceType().isPresent());
        assertFalse(dependencyNode.getFrameworkType().isPresent());
        assertEquals(1, graph.getDependencies().size());
    }

    @Test
    public void testBuildVisitsResolvedDependencyWithoutFrameworkType() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        final IBaseResource dependencyResource = stubResource("CodeSystem", DEPENDENCY_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        stubParsedURI(DEPENDENCY_URI.toString(), DEPENDENCY_URI);
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI)).thenReturn(Optional.of(dependencyResource));
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.empty());

        stubVisitor(resource, DEPENDENCY_URI.toString(), Origin.TYPE_CODE, null);

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        assertEquals(Optional.of(dependencyResource), dependencyNode.getResource());
        assertEquals(Optional.of(FhirResourceType.CODE_SYSTEM), dependencyNode.getResourceType());

        // the resolved dependency has no framework type and is therefore visited as well
        verify(this.dependencyResourceVisitor, times(2))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void testBuildDoesNotVisitDependencyWithFrameworkType() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        final IBaseResource dependencyResource = stubResource("CodeSystem", DEPENDENCY_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));
        when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        stubParsedURI(DEPENDENCY_URI.toString(), DEPENDENCY_URI);
        when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI)).thenReturn(Optional.of(dependencyResource));

        stubVisitor(resource, DEPENDENCY_URI.toString(), Origin.TYPE_CODE, null);

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        assertTrue(graph.getNode(DEPENDENCY_URI).orElseThrow().getFrameworkType().isPresent());
        verify(this.dependencyResourceVisitor, times(1))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void testBuildReusesAlreadyKnownNode() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        final IBaseResource otherResource = stubResource("StructureDefinition", OTHER_RESOURCE_URI);
        when(this.frameworkTypeLocator.determineType(RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));
        when(this.frameworkTypeLocator.determineType(OTHER_RESOURCE_URI)).thenReturn(Optional.of(mock(TypeName.class)));

        stubParsedURI(OTHER_RESOURCE_URI.toString(), OTHER_RESOURCE_URI);

        stubVisitor(resource, OTHER_RESOURCE_URI.toString(), Origin.TYPE_CODE, null);

        this.builder.addResource(resource);
        this.builder.addResource(otherResource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());
        assertEquals(OTHER_RESOURCE_URI, graph.getDependencies().get(0).getDependency().getResourceURI());
        verify(this.dependencyResourceVisitor, times(1))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }

    @Test
    public void testBuildWithMultipleRootResourcesWithoutDependencies() throws Exception {
        final IBaseResource resource = stubResource("StructureDefinition", RESOURCE_URI);
        final IBaseResource otherResource = stubResource("ValueSet", OTHER_RESOURCE_URI);
        when(this.frameworkTypeLocator.determineType(anyString())).thenReturn(Optional.empty());

        this.builder.addResource(resource);
        this.builder.addResource(otherResource);
        final IDependencyGraph graph = this.builder.build();

        assertEquals(2, graph.getNodes().size());
        assertTrue(graph.getDependencies().isEmpty());
        assertTrue(graph.getDependencies(graph.getNode(RESOURCE_URI).get()).isEmpty());
        assertTrue(graph.getDependents(graph.getNode(RESOURCE_URI).get()).isEmpty());
        verify(this.dependencyResourceVisitor, times(2))
                .visit(any(IBaseResource.class), any(IDependencyCollector.class));
    }
}
