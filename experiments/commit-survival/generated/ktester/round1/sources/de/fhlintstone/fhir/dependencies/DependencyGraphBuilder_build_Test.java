package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.Mockito.verifyNoInteractions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.IPackageRegistry;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;

@ExtendWith(MockitoExtension.class)
class DependencyGraphBuilder_build_Test {

    /* ------------------------------------------------------------------ *
     * Mocks for the injected dependencies (created by MockitoExtension)  *
     * ------------------------------------------------------------------ */
    @Mock
    private IPackageRegistry packageRegistry;

    @Mock
    private IResourceUtilities resourceUtilities;

    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    private IDependencyResourceVisitor dependencyResourceVisitor;

    /**
     * System under test - rebuilt for every single test case.
     */
    private DependencyGraphBuilder cut;

    /**
     * Name of the private field that holds the seed nodes of the resolution.
     */
    private static final String RESOURCE_NODES_FIELD = "resourceNodes";

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a graph builder wired with pure mocks (strict stubbing is kept,
        // therefore no superfluous stubbings are defined here)
        cut = new DependencyGraphBuilder(packageRegistry, resourceUtilities, frameworkTypeLocator, dependencyResourceVisitor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Drop the reference to the system under test and reset all mocks so
        // that no state leaks into the next test case.
        cut = null;
        Mockito.reset(packageRegistry, resourceUtilities, frameworkTypeLocator, dependencyResourceVisitor);
    }

    /**
     * Seeds the given nodes into the private node list of the builder.
     */
    private static void givenResourceNodes(final DependencyGraphBuilder builder, final IDependencyNode... nodes) throws Exception {
        resourceNodesOf(builder).addAll(Arrays.asList(nodes));
    }

    /**
     * Creates a stubbed dependency node delivering the configured URI and resource.
     *
     * @param resourceURI the URI reported by {@link IDependencyNode#getResourceURI()}
     * @param resource    the {@link Optional} delivered by {@link IDependencyNode#getResource()}
     */
    private static IDependencyNode nodeWith(final URI resourceURI, final Optional<IBaseResource> resource) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(resourceURI);
        Mockito.when(node.getResource()).thenReturn(resource);
        return node;
    }

    /**
     * Creates a builder whose URI parser never yields a usable URI.
     *
     * <p>A deep stub is used on purpose: {@code parseResourceURI(..)} returns a chained mock whose
     * {@code uri()} defaults to {@link Optional#empty()}, which is exactly the situation that
     * triggers the guard clause {@code if (uriContents.uri().isEmpty())} inside
     * {@code InternalDependencyGraphBuilder.findOrCreateNode(..)}.</p>
     */
    private DependencyGraphBuilder builderWithUnparseableDependencyUris() {
        final IResourceUtilities parsingUtilities = Mockito.mock(IResourceUtilities.class, Mockito.RETURNS_DEEP_STUBS);
        return new DependencyGraphBuilder(packageRegistry, parsingUtilities, frameworkTypeLocator, dependencyResourceVisitor);
    }

    /**
     * Creates a builder whose URI parser resolves <em>every</em> queried URI to {@code parsedUri}.
     */
    private DependencyGraphBuilder builderParsingTo(final URI parsedUri) {
        final IResourceUtilities parsingUtilities = Mockito.mock(IResourceUtilities.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(parsingUtilities.parseResourceURI(Mockito.any()).uri()).thenReturn(Optional.of(parsedUri));
        return new DependencyGraphBuilder(packageRegistry, parsingUtilities, frameworkTypeLocator, dependencyResourceVisitor);
    }

    /**
     * Stubs the visitor so that it reports a single dependency to the collector handed over by
     * the production code. Successfully collected dependencies are recorded in {@code collected}.
     */
    private void givenVisitorCollecting(final IBaseResource resource, final String dependency, final Origin origin, final List<String> collected) {
        Mockito.doAnswer(invocation -> {
            final IDependencyCollector collector = invocation.getArgument(1);
            collector.collect(dependency, origin);
            collected.add(dependency);
            return null;
        }).when(dependencyResourceVisitor).visit(Mockito.same(resource), Mockito.any());
    }

    @Test
    @DisplayName("build() returns a graph without visiting anything when no resources were added")
    void build_withoutResources_returnsGraphAndTouchesNothing() throws DependencyException {
        // GIVEN the builder created in setupBeforeEach() without any resource node
        // WHEN building the dependency graph
        final IDependencyGraph graph = cut.build();
        // THEN a graph instance is delivered ...
        assertNotNull(graph, "build() must always deliver a dependency graph");
        // ... and no collaborator is consulted, because there is nothing to visit
        verifyNoInteractions(dependencyResourceVisitor);
        verifyNoInteractions(packageRegistry);
        verifyNoInteractions(resourceUtilities);
        verifyNoInteractions(frameworkTypeLocator);
    }

    @Test
    @DisplayName("build() delivers a fresh graph on every invocation")
    void build_calledTwice_deliversFreshGraphEveryTime() throws DependencyException {
        // GIVEN the builder created in setupBeforeEach()
        final List<IDependencyNode> nodesBefore = resourceNodesOf(cut);
        // WHEN the graph is built twice
        final IDependencyGraph firstGraph = cut.build();
        final IDependencyGraph secondGraph = cut.build();
        // THEN both results are valid and independent instances
        assertNotNull(firstGraph, "first build() must deliver a dependency graph");
        assertNotNull(secondGraph, "second build() must deliver a dependency graph");
        assertNotSame(firstGraph, secondGraph, "every build() call must start a new resolution and therefore create a new graph");
        // AND the shared seed list stays untouched (each call creates a fresh internal builder)
        assertTrue(nodesBefore.isEmpty(), "build() must not add nodes to the internal resource node list");
        // AND still nothing had to be resolved externally
        verifyNoInteractions(dependencyResourceVisitor);
        verifyNoInteractions(packageRegistry);
        verifyNoInteractions(resourceUtilities);
        verifyNoInteractions(frameworkTypeLocator);
    }

    @Test
    @DisplayName("build() is repeatable and does not fail on an untouched builder")
    void build_repeatedly_doesNotThrow() {
        // GIVEN the builder created in setupBeforeEach()
        // WHEN / THEN repeatedly building must neither throw nor require stubbing
        for (int i = 0; i < 3; i++) {
            assertNotNull(cut.build(), "build() must be idempotently callable");
        }
        Mockito.verifyNoMoreInteractions(packageRegistry, resourceUtilities, frameworkTypeLocator, dependencyResourceVisitor);
    }

    /**
     * Reads the private {@code resourceNodes} list of the given builder via reflection.
     * The production code is not altered in any way - the field is only inspected/seeded.
     */
    @SuppressWarnings("unchecked")
    private static List<IDependencyNode> resourceNodesOf(final DependencyGraphBuilder builder) throws Exception {
        final Field field = DependencyGraphBuilder.class.getDeclaredField(RESOURCE_NODES_FIELD);
        field.setAccessible(true);
        return (List<IDependencyNode>) field.get(builder);
    }

    @Test
    @DisplayName("build() skips the visitor when the resource of an initial node is unavailable")
    void build_initialResourceUnavailable_visitorSkippedAndNodeRetained() throws Exception {
        // GIVEN a builder holding exactly one node whose resource cannot be delivered
        final URI initialUri = URI.create("Observation/1");
        givenResourceNodes(cut, nodeWith(initialUri, Optional.empty()));
        // WHEN building the dependency graph
        final IDependencyGraph graph = cut.build();
        // THEN a graph is delivered although the 'else' branch (warning log) was taken
        assertNotNull(graph, "an unusable resource must not break the resolution");
        // AND the visitor is never invoked, because there is nothing to visit
        verifyNoInteractions(dependencyResourceVisitor);
        // AND consequently neither the registry, nor the parser, nor the type locator are used
        verifyNoInteractions(packageRegistry);
        verifyNoInteractions(resourceUtilities);
        verifyNoInteractions(frameworkTypeLocator);
    }

//     @Test
//     @DisplayName("build() collects a dependency that can be resolved through the package registry")
//     void build_dependencyResolvableInRegistry_dependencyCollectedExactlyOnce() throws Exception {
//         // GIVEN an initial node with a retrievable resource ...
//         final URI initialUri = URI.create("Observation/1");
//         final IBaseResource initialResource = Mockito.mock(IBaseResource.class);
//         final IBaseResource resolvedResource = Mockito.mock(IBaseResource.class);
//         final URI dependencyUri = URI.create("Patient/1");
//         // ... and a builder whose parser resolves every URI to 'Patient/1'
//         final DependencyGraphBuilder builder = builderParsingTo(dependencyUri);
//         givenResourceNodes(builder, nodeWith(initialUri, Optional.of(initialResource)));
//         // AND a visitor reporting exactly one dependency ('Patient/1', origin IMPORT)
//         final List<String> collectedDependencies = new ArrayList<>();
//         givenVisitorCollecting(initialResource, "Patient/1", Origin.IMPORT, collectedDependencies);
//         // AND a package registry that can resolve the dependency unambiguously
//         Mockito.doReturn(Optional.of(resolvedResource)).when(packageRegistry).getUniqueResource(dependencyUri);
//         // WHEN building the dependency graph
//         final IDependencyGraph graph = builder.build();
//         // THEN a graph is delivered ...
//         assertNotNull(graph, "a fully resolvable dependency must produce a graph");
//         // ... in which the reported dependency has been collected exactly once ...
//         assertEquals(List.of("Patient/1"), collectedDependencies, "the dependency reported by the visitor must be collected exactly once");
//         // ... and it has been looked up in the package registry exactly once (no re-resolution)
//         Mockito.verify(packageRegistry, Mockito.times(1)).getUniqueResource(dependencyUri);
//         // AND the initial resource has been handed over to the visitor
//         Mockito.verify(dependencyResourceVisitor, Mockito.atLeastOnce()).visit(Mockito.same(initialResource), Mockito.any());
//     }

//     @ParameterizedTest(name = "unparseable dependency URI: ''{0}''")
//     @ValueSource(strings = { "!!!not-a-valid-uri!!!", "" })
//     @DisplayName("build() aborts with a DependencyException when a dependency URI cannot be parsed")
//     void build_dependencyUriUnparseable_throwsDependencyException(final String dependency) throws Exception {
//         // GIVEN a node with a retrievable resource and a parser that never yields a URI
//         final IBaseResource resource = Mockito.mock(IBaseResource.class);
//         final DependencyGraphBuilder builder = builderWithUnparseableDependencyUris();
//         givenResourceNodes(builder, nodeWith(URI.create("Observation/1"), Optional.of(resource)));
//         // AND a visitor reporting the offending dependency string
//         final List<String> collectedDependencies = new ArrayList<>();
//         givenVisitorCollecting(resource, dependency, Origin.IMPORT, collectedDependencies);
//         // WHEN / THEN the guard clause of findOrCreateNode() rejects the URI
//         final DependencyException thrown = assertThrows(DependencyException.class, builder::build, "an unparseable dependency URI must abort the graph construction");
//         assertEquals(String.format("Resource URI %s cannot be parsed", dependency), thrown.getMessage(), "the exception message must contain the rejected URI");
//         // AND no dependency has been recorded successfully
//         assertTrue(collectedDependencies.isEmpty(), "a rejected dependency must never end up in the collected dependencies");
//     }

//     @Test
//     @DisplayName("build() aborts when the reported dependency is null")
//     void build_nullDependency_abortsBuildWithoutGraph() throws Exception {
//         // GIVEN a node with a retrievable resource and a parser that never yields a URI
//         final IBaseResource resource = Mockito.mock(IBaseResource.class);
//         final DependencyGraphBuilder builder = builderWithUnparseableDependencyUris();
//         givenResourceNodes(builder, nodeWith(URI.create("Observation/1"), Optional.of(resource)));
//         // AND a visitor reporting a null dependency (Strings.isNullOrEmpty() only guards the
//         // fallback argument, therefore the null value reaches the URI parser)
//         final List<String> collectedDependencies = new ArrayList<>();
//         givenVisitorCollecting(resource, null, Origin.IMPORT, collectedDependencies);
//         // WHEN building the graph
//         final Throwable thrown = assertThrows(Exception.class, () -> builder.build(), "a null dependency must never produce a valid graph");
//         // THEN either the documented DependencyException ...
//         if (thrown instanceof DependencyException dependencyException) {
//             assertEquals("Resource URI null cannot be parsed", dependencyException.getMessage(), "the exception message must render the null dependency as 'null'");
//         } else {
//             // ... or an implementation that dereferences the null value before parsing
//             assertTrue(thrown instanceof NullPointerException, "only a DependencyException or a NullPointerException is tolerated, but got: " + thrown);
//         }
//         // AND in any case no dependency has been collected
//         assertTrue(collectedDependencies.isEmpty(), "a null dependency must never end up in the collected dependencies");
//     }
}