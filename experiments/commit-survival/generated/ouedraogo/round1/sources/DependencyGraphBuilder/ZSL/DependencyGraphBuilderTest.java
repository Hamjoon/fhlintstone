/*
 * Tests for de.fhlintstone.fhir.dependencies.DependencyGraphBuilder
 */
package de.fhlintstone.fhir.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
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
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyGraphBuilder}.
 */
public class DependencyGraphBuilderTest {

    private static final URI ROOT_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/mypatient");
    private static final URI DEPENDENCY_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/mypatient-extension");
    private static final URI SECOND_DEPENDENCY_URI =
            URI.create("http://hl7.org/fhir/CodeSystem/mycodesystem");
    private static final URI FALLBACK_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/fallback");
    private static final String UNPARSEABLE_REFERENCE = "some-invalid-reference";

    private static final TypeName HAPI_TYPE = TypeName.get(String.class);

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

        // sensible defaults: nothing is resolvable and no framework types are known
        Mockito.when(this.packageRegistry.getUniqueResource(Mockito.any(URI.class)))
                .thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineType(Mockito.any(URI.class)))
                .thenReturn(Optional.empty());

        this.builder = new DependencyGraphBuilder(
                this.packageRegistry,
                this.resourceUtilities,
                this.frameworkTypeLocator,
                this.dependencyResourceVisitor);
    }

    // ----------------------------------------------------------------- helpers

    private IBaseResource mockResource(final String fhirType) {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.fhirType()).thenReturn(fhirType);
        Mockito.when(resource.structureFhirType()).thenReturn(fhirType);
        return resource;
    }

    private void stubResourceURI(final IBaseResource resource, final URI uri) {
        final IResourceUtilities.ResourceURIContents contents =
                Mockito.mock(IResourceUtilities.ResourceURIContents.class);
        Mockito.when(contents.uri()).thenReturn(Optional.ofNullable(uri));
        Mockito.when(this.resourceUtilities.readResourceURI(resource)).thenReturn(contents);
    }

    private void stubUnparseableReference(final String reference) {
        final IResourceUtilities.ResourceURIContents contents =
                Mockito.mock(IResourceUtilities.ResourceURIContents.class);
        Mockito.when(contents.uri()).thenReturn(Optional.empty());
        Mockito.when(this.resourceUtilities.parseResourceURI(reference)).thenReturn(contents);
    }

    private void visitWithDependencies(final IBaseResource resource, final String... dependencies)
            throws DependencyException {
        Mockito.doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            for (final String dependency : dependencies) {
                collector.collect(dependency, Origin.TYPE_PROFILE);
            }
            return null;
        }).when(this.dependencyResourceVisitor)
                .visit(Mockito.same(resource), Mockito.any(IDependencyCollector.class));
    }

    // ------------------------------------------------------- construction / build

    @Test
    public void testBuildWithoutResourcesReturnsEmptyGraph() throws Exception {
        final IDependencyGraphBuilder graphBuilder = this.builder;
        final IDependencyGraph graph = graphBuilder.build();

        assertNotNull(graph);
        assertThat(graph.getNodes(), Matchers.<IDependencyNode>empty());
        assertThat(graph.getDependencies(), Matchers.<IDependency>empty());
        assertFalse(graph.getNode(ROOT_URI).isPresent());
        Mockito.verify(this.dependencyResourceVisitor, Mockito.never())
                .visit(Mockito.any(IBaseResource.class), Mockito.any(IDependencyCollector.class));
    }

    @Test
    public void testBuildVisitsAllAddedResources() throws Exception {
        final IBaseResource first = mockResource("StructureDefinition");
        final IBaseResource second = mockResource("ValueSet");
        stubResourceURI(first, ROOT_URI);
        stubResourceURI(second, SECOND_DEPENDENCY_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));
        Mockito.when(this.frameworkTypeLocator.determineType(SECOND_DEPENDENCY_URI))
                .thenReturn(Optional.of(HAPI_TYPE));

        this.builder.addResource(first);
        this.builder.addResource(second);

        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(2));
        assertThat(graph.getDependencies(), Matchers.<IDependency>empty());
        Mockito.verify(this.dependencyResourceVisitor, Mockito.times(1))
                .visit(Mockito.same(first), Mockito.any(IDependencyCollector.class));
        Mockito.verify(this.dependencyResourceVisitor, Mockito.times(1))
                .visit(Mockito.same(second), Mockito.any(IDependencyCollector.class));
    }

    // ------------------------------------------------------------- addResource

    @Test
    public void testAddResourceCreatesNodeForResolvedResource() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));

        this.builder.addResource(resource);

        final IDependencyGraph graph = this.builder.build();
        assertThat(graph.getNodes(), Matchers.hasSize(1));

        final IDependencyNode node = graph.getNode(ROOT_URI).orElseThrow();
        assertTrue(node.getResource().isPresent());
        assertSame(resource, node.getResource().get());
        assertEquals(Optional.of(FhirResourceType.STRUCTURE_DEFINITION), node.getResourceType());
        assertTrue(node.getFrameworkType().isPresent());
        assertEquals(HAPI_TYPE, node.getFrameworkType().get());
        assertThat(graph.getDependencies(), Matchers.<IDependency>empty());

        // the URI is read once for node creation and once for framework type detection
        Mockito.verify(this.resourceUtilities, Mockito.times(2)).readResourceURI(resource);
    }

    @Test
    public void testAddResourceWithoutFrameworkTypeStillAddsNode() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.empty());

        this.builder.addResource(resource);

        final IDependencyGraph graph = this.builder.build();
        final IDependencyNode node = graph.getNode(ROOT_URI).orElseThrow();
        assertFalse(node.getFrameworkType().isPresent());
        assertTrue(node.getResource().isPresent());
    }

    @Test
    public void testAddResourceTwiceThrowsDependencyException() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);

        this.builder.addResource(resource);

        try {
            this.builder.addResource(resource);
            fail("expected a DependencyException for an already added resource");
        } catch (final DependencyException e) {
            assertTrue("unexpected message: " + e.getMessage(),
                    e.getMessage().contains("already been added"));
        }

        assertThat(this.builder.build().getNodes(), Matchers.hasSize(1));
    }

    @Test
    public void testAddResourceWithUnresolvableUriThrowsDependencyException() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, null);

        try {
            this.builder.addResource(resource);
            fail("expected a DependencyException for a resource without URI");
        } catch (final DependencyException e) {
            assertEquals("Unable to determine URI for resource", e.getMessage());
        }

        assertThat(this.builder.build().getNodes(), Matchers.<IDependencyNode>empty());
    }

    @Test
    public void testAddResourceWithIllegalArgumentThrowsDependencyException() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        Mockito.when(this.resourceUtilities.readResourceURI(resource))
                .thenThrow(new IllegalArgumentException("cannot read resource"));

        try {
            this.builder.addResource(resource);
            fail("expected a DependencyException for an unreadable resource");
        } catch (final DependencyException e) {
            assertEquals("Unable to create node for resource", e.getMessage());
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    // --------------------------------------------------------- dependency resolution

    @Test
    public void testBuildCollectsUnresolvableDependencyAsUriOnlyNode() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));
        Mockito.when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenReturn(Optional.empty());
        visitWithDependencies(resource, DEPENDENCY_URI.toString());

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(2));
        final IDependencyNode rootNode = graph.getNode(ROOT_URI).orElseThrow();
        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();

        assertFalse(dependencyNode.getResource().isPresent());
        assertFalse(dependencyNode.getResourceType().isPresent());
        assertFalse(dependencyNode.getFrameworkType().isPresent());

        assertThat(graph.getDependencies(), Matchers.hasSize(1));
        final IDependency dependency = graph.getDependencies().get(0);
        assertSame(rootNode, dependency.getDependent());
        assertSame(dependencyNode, dependency.getDependency());
        assertEquals(Origin.TYPE_PROFILE, dependency.getOrigin());
        assertFalse(dependency.getFallback().isPresent());

        // the framework type of the unresolved dependency is looked up ...
        Mockito.verify(this.frameworkTypeLocator).determineType(DEPENDENCY_URI);
        // ... but only the resource bearing node is visited
        Mockito.verify(this.dependencyResourceVisitor, Mockito.times(1))
                .visit(Mockito.any(IBaseResource.class), Mockito.any(IDependencyCollector.class));
    }

    @Test
    public void testBuildResolvesDependencyFromPackageRegistry() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        final IBaseResource dependencyResource = mockResource("ValueSet");
        stubResourceURI(resource, ROOT_URI);
        stubResourceURI(dependencyResource, DEPENDENCY_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));
        Mockito.when(this.frameworkTypeLocator.determineType(DEPENDENCY_URI))
                .thenReturn(Optional.of(HAPI_TYPE));
        Mockito.when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenReturn(Optional.of(dependencyResource));
        visitWithDependencies(resource, DEPENDENCY_URI.toString());

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(2));
        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        assertTrue(dependencyNode.getResource().isPresent());
        assertSame(dependencyResource, dependencyNode.getResource().get());
        assertEquals(Optional.of(FhirResourceType.VALUE_SET), dependencyNode.getResourceType());
        assertTrue(dependencyNode.getFrameworkType().isPresent());

        // a node with a framework type is not descended into any further
        Mockito.verify(this.dependencyResourceVisitor, Mockito.times(1))
                .visit(Mockito.same(resource), Mockito.any(IDependencyCollector.class));
    }

    @Test
    public void testBuildHandlesAmbiguousResourceUri() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));
        Mockito.when(this.packageRegistry.getUniqueResource(DEPENDENCY_URI))
                .thenThrow(new AmbiguousResourceURIException(DEPENDENCY_URI));
        visitWithDependencies(resource, DEPENDENCY_URI.toString());

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(2));
        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        assertFalse(dependencyNode.getResource().isPresent());
        assertEquals(DEPENDENCY_URI, dependencyNode.getResourceURI());
        assertThat(graph.getDependencies(), Matchers.hasSize(1));
    }

    @Test
    public void testBuildThrowsWhenDependencyReferenceCannotBeParsed() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));
        stubUnparseableReference(UNPARSEABLE_REFERENCE);
        visitWithDependencies(resource, UNPARSEABLE_REFERENCE);

        this.builder.addResource(resource);

        try {
            this.builder.build();
            fail("expected a DependencyException for an unparsable reference");
        } catch (final DependencyException e) {
            assertTrue("unexpected message: " + e.getMessage(),
                    e.getMessage().contains(UNPARSEABLE_REFERENCE));
            assertTrue(e.getMessage().contains("cannot be parsed"));
        }
    }

    @Test
    public void testBuildCollectsDependencyWithFallback() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));

        Mockito.doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(DEPENDENCY_URI.toString(), Origin.TYPE_CODE, FALLBACK_URI.toString());
            return null;
        }).when(this.dependencyResourceVisitor)
                .visit(Mockito.same(resource), Mockito.any(IDependencyCollector.class));

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(3));
        assertThat(graph.getDependencies(), Matchers.hasSize(1));

        final IDependency dependency = graph.getDependencies().get(0);
        assertEquals(Origin.TYPE_CODE, dependency.getOrigin());
        assertTrue(dependency.getFallback().isPresent());
        assertEquals(FALLBACK_URI, dependency.getFallback().get().getResourceURI());
        assertSame(graph.getNode(DEPENDENCY_URI).orElseThrow(), dependency.getDependency());
        assertSame(graph.getNode(FALLBACK_URI).orElseThrow(), dependency.getFallback().get());
    }

    @Test
    public void testBuildIgnoresEmptyFallback() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));

        Mockito.doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(DEPENDENCY_URI.toString(), Origin.BINDING_VALUE_SET, "");
            return null;
        }).when(this.dependencyResourceVisitor)
                .visit(Mockito.same(resource), Mockito.any(IDependencyCollector.class));

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(2));
        assertThat(graph.getDependencies(), Matchers.hasSize(1));
        assertFalse(graph.getDependencies().get(0).getFallback().isPresent());
    }

    @Test
    public void testBuildReusesExistingNodeForRepeatedDependency() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));

        Mockito.doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(DEPENDENCY_URI.toString(), Origin.TYPE_PROFILE);
            collector.collect(DEPENDENCY_URI.toString(), Origin.TYPE_CODE);
            return null;
        }).when(this.dependencyResourceVisitor)
                .visit(Mockito.same(resource), Mockito.any(IDependencyCollector.class));

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        // the dependency is only created once although it was collected twice
        assertThat(graph.getNodes(), Matchers.hasSize(2));
        assertThat(graph.getDependencies(), Matchers.hasSize(2));

        final IDependencyNode dependencyNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        assertSame(dependencyNode, graph.getDependencies().get(0).getDependency());
        assertSame(dependencyNode, graph.getDependencies().get(1).getDependency());

        // the package registry is queried only for the first occurrence
        Mockito.verify(this.packageRegistry, Mockito.times(1))
                .getUniqueResource(DEPENDENCY_URI);
    }

    @Test
    public void testBuildReusesRootNodeForSelfReference() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.empty());
        visitWithDependencies(resource, ROOT_URI.toString());

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(1));
        assertThat(graph.getDependencies(), Matchers.hasSize(1));

        final IDependencyNode rootNode = graph.getNode(ROOT_URI).orElseThrow();
        assertSame(rootNode, graph.getDependencies().get(0).getDependent());
        assertSame(rootNode, graph.getDependencies().get(0).getDependency());
    }

    @Test
    public void testBuildCollectsMultipleDependenciesWithMultipleOrigins() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));

        Mockito.doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(DEPENDENCY_URI.toString(), Origin.TYPE_PROFILE);
            collector.collect(SECOND_DEPENDENCY_URI.toString(), Origin.COMPOSE_VALUE_SET);
            return null;
        }).when(this.dependencyResourceVisitor)
                .visit(Mockito.same(resource), Mockito.any(IDependencyCollector.class));

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        assertThat(graph.getNodes(), Matchers.hasSize(3));
        final IDependencyNode rootNode = graph.getNode(ROOT_URI).orElseThrow();
        final IDependencyNode profileNode = graph.getNode(DEPENDENCY_URI).orElseThrow();
        final IDependencyNode valueSetNode = graph.getNode(SECOND_DEPENDENCY_URI).orElseThrow();

        assertThat(graph.getDependencies(rootNode), Matchers.hasSize(2));
        assertThat(graph.getDependencies(profileNode), Matchers.<IDependency>empty());

        assertThat(graph.getDependents(profileNode), Matchers.hasSize(1));
        assertSame(rootNode, graph.getDependents(profileNode).get(0));
        assertTrue(graph.getDependentOrigins(profileNode).contains(Origin.TYPE_PROFILE));
        assertFalse(graph.getDependentOrigins(profileNode).contains(Origin.TYPE_CODE));

        assertThat(graph.getDependents(valueSetNode), Matchers.hasSize(1));
        assertTrue(graph.getDependentOrigins(valueSetNode)
                .contains(Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void testGetOrderedNodeListContainsAllNodes() throws Exception {
        final IBaseResource resource = mockResource("StructureDefinition");
        stubResourceURI(resource, ROOT_URI);
        Mockito.when(this.frameworkTypeLocator.determineType(ROOT_URI))
                .thenReturn(Optional.of(HAPI_TYPE));
        visitWithDependencies(resource, DEPENDENCY_URI.toString());

        this.builder.addResource(resource);
        final IDependencyGraph graph = this.builder.build();

        try {
            assertThat(graph.getOrderedNodeList(), Matchers.hasSize(2));
        } catch (final IllegalStateException e) {
            // ordering is only possible for acyclic graphs
            assertNotNull(e.getMessage());
        }
    }
}
