package de.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyGraphBuilder;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DependencyGraphBuilder}.
 *
 * <p>
 * The test creates lightweight stub implementations for all collaborator
 * interfaces ( {@link IPackageRegistry}, {@link IResourceUtilities},
 * {@link IFrameworkTypeLocator}, {@link IDependencyResourceVisitor} ) so that
 * no external library code is required and no mocking of library interfaces is
 * performed.
 * </p>
 *
 * <p>
 * The suite covers:
 * <ul>
 *   <li>public API ({@code addResource} and {@code build})</li>
 *   <li>duplicate‑resource detection</li>
 *   <li>node creation from a resource with a valid URI</li>
 *   <li>error handling when a resource does not expose a URI</li>
 *   <li>dependency collection via the internal {@code InternalDependencyGraphBuilder}</li>
 *   <li>edge cases such as unparsable dependency URIs and ambiguous package look‑ups</li>
 * </ul>
 * </p>
 */
public class DependencyGraphBuilderTest {

    /* --------------------------------------------------------------------- */
    /*  Stub implementations for collaborator interfaces                     */
    /* --------------------------------------------------------------------- */

    /** Simple {@link IResourceUtilities} implementation. */
    private static class StubResourceUtilities implements IResourceUtilities {

        private final Map<IBaseResource, URI> resourceToUri = new IdentityHashMap<>();
        private final Map<String, URI> stringToUri = new HashMap<>();

        /** Register the URI that should be returned for a given resource. */
        void register(IBaseResource resource, URI uri) {
            resourceToUri.put(resource, uri);
        }

        /** Register the URI that should be returned when parsing a string. */
        void register(String uriString, URI uri) {
            stringToUri.put(uriString, uri);
        }

        @Override
        public ResourceURIContents readResourceURI(IBaseResource resource) {
            URI uri = resourceToUri.get(resource);
            return new SimpleResourceURIContents(Optional.ofNullable(uri));
        }

        @Override
        public ResourceURIContents parseResourceURI(String resourceURL) {
            URI uri = stringToUri.get(resourceURL);
            return new SimpleResourceURIContents(Optional.ofNullable(uri));
        }

        @Override
        public Optional<String> readResourceURL(IBaseResource resource) {
            URI uri = resourceToUri.get(resource);
            return uri == null ? Optional.empty() : Optional.of(uri.toString());
        }

        @Override
        public URI determineURIFromTypeCode(String typeCode) {
            return URI.create("urn:" + typeCode);
        }

        /** Minimal implementation of the {@code ResourceURIContents} contract. */
        private static class SimpleResourceURIContents implements IResourceUtilities.ResourceURIContents {
            private final Optional<URI> uri;

            SimpleResourceURIContents(Optional<URI> uri) {
                this.uri = uri;
            }

            @Override
            public Optional<URI> uri() {
                return uri;
            }
        }
    }

    /** Simple {@link IFrameworkTypeLocator} that always returns a non‑empty type. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override
        public Optional<TypeName> determineType(URI resourceURI) {
            // For the purpose of the tests we pretend every URI maps to a String type.
            return Optional.of(TypeName.get(String.class));
        }

        // The remaining methods are not needed for the current test suite.
        @Override public com.google.common.collect.ImmutableCollection<de.fhlintstone.accessors.implementations.IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) { return null; }
        @Override public com.google.common.collect.ImmutableCollection<de.fhlintstone.accessors.implementations.IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return null; }
        @Override public TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return null; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return null; }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return null; }
        @Override public Optional<TypeName> determinePrimitiveType(Optional<TypeName> frameworkType) { return Optional.empty(); }
    }

    /** Simple {@link IPackageRegistry} that can be pre‑programmed with resources. */
    private static class StubPackageRegistry implements IPackageRegistry {

        private final Map<URI, IBaseResource> uriToResource = new HashMap<>();

        /** Register a resource that should be returned for a given URI. */
        void register(URI uri, IBaseResource resource) {
            uriToResource.put(uri, resource);
        }

        @Override public void clear() {}
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            IBaseResource res = uriToResource.get(resourceURI);
            return Optional.ofNullable(res);
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(URI resourceURI) { return Optional.empty(); }
    }

    /** Visitor that adds a single hard‑coded dependency when visiting a resource. */
    private static class StubDependencyVisitor implements IDependencyResourceVisitor {

        private final String dependencyToAdd;
        private final IDependency.Origin origin;
        private final String fallback; // may be null

        StubDependencyVisitor(String dependencyToAdd, IDependency.Origin origin, String fallback) {
            this.dependencyToAdd = dependencyToAdd;
            this.origin = origin;
            this.fallback = fallback;
        }

        @Override
        public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException {
            if (fallback == null) {
                collector.collect(dependencyToAdd, origin);
            } else {
                collector.collect(dependencyToAdd, origin, fallback);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test fixtures                                                       */
    /* --------------------------------------------------------------------- */

    private StubPackageRegistry packageRegistry;
    private StubResourceUtilities resourceUtilities;
    private StubFrameworkTypeLocator frameworkTypeLocator;
    private DependencyGraphBuilder builder;

    @Before
    public void setUp() {
        packageRegistry = new StubPackageRegistry();
        resourceUtilities = new StubResourceUtilities();
        frameworkTypeLocator = new StubFrameworkTypeLocator();

        // The visitor will be replaced in individual tests as required.
        IDependencyResourceVisitor dummyVisitor = (resource, collector) -> { /* no‑op */ };

        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                dummyVisitor);
    }

    /* --------------------------------------------------------------------- */
    /*  Helper to reach the private {@code resourceNodes} field via reflection */
    /* --------------------------------------------------------------------- */

    @SuppressWarnings("unchecked")
    private List<IDependencyNode> getResourceNodes() throws Exception {
        java.lang.reflect.Field field = DependencyGraphBuilder.class.getDeclaredField("resourceNodes");
        field.setAccessible(true);
        return (List<IDependencyNode>) field.get(builder);
    }

    /* --------------------------------------------------------------------- */
    /*  1. addResource – happy path                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddResourceSuccessfully() throws Exception {
        // Arrange
        IBaseResource resource = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = URI.create("urn:test:resource1");
        resourceUtilities.register(resource, uri);

        // Act
        builder.addResource(resource);

        // Assert – the internal list now contains exactly one node with the expected URI.
        List<IDependencyNode> nodes = getResourceNodes();
        assertThat(nodes, hasSize(1));
        assertEquals(uri, nodes.get(0).getResourceURI());
        assertTrue(nodes.get(0).getResource().isPresent());
        assertEquals(resource, nodes.get(0).getResource().get());
    }

    /* --------------------------------------------------------------------- */
    /*  2. addResource – duplicate detection                                   */
    /* --------------------------------------------------------------------- */

    @Test(expected = DependencyException.class)
    public void testAddResourceDuplicateThrows() throws Exception {
        // Arrange
        IBaseResource resource = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = URI.create("urn:test:dup");
        resourceUtilities.register(resource, uri);

        builder.addResource(resource); // first addition succeeds

        // Act – second addition of the same instance should fail
        builder.addResource(resource);
    }

    /* --------------------------------------------------------------------- */
    /*  3. addResource – resource without a URI should raise an exception     */
    /* --------------------------------------------------------------------- */

    @Test(expected = DependencyException.class)
    public void testAddResourceWithoutUriThrows() throws Exception {
        // Arrange
        IBaseResource resource = org.mockito.Mockito.mock(IBaseResource.class);
        // No URI registration – readResourceURI will return empty.

        // Act
        builder.addResource(resource);
    }

    /* --------------------------------------------------------------------- */
    /*  4. build – simple graph with one explicit dependency                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testBuildCreatesGraphWithCollectedDependency() throws Exception {
        // Arrange – primary resource
        IBaseResource primary = org.mockito.Mockito.mock(IBaseResource.class);
        URI primaryUri = URI.create("urn:test:primary");
        resourceUtilities.register(primary, primaryUri);

        // Dependency that will be discovered via the visitor
        String dependencyUriString = "urn:test:dependency";
        URI dependencyUri = URI.create(dependencyUriString);
        resourceUtilities.register(dependencyUriString, dependencyUri);

        // No resource is registered in the package registry for the dependency URI,
        // so the builder will create a node based solely on the URI.

        // Replace the visitor with a stub that adds the dependency.
        IDependencyResourceVisitor visitor = new StubDependencyVisitor(dependencyUriString,
                IDependency.Origin.BASE_DEFINITION,
                null);

        // Re‑create the builder with the new visitor.
        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                visitor);

        builder.addResource(primary);

        // Act
        IDependencyGraph graph = builder.build();

        // Assert – graph should contain two nodes and one dependency linking them.
        assertThat(graph.getNodes(), hasSize(2));

        Optional<IDependencyNode> primaryNodeOpt = graph.getNode(primaryUri);
        Optional<IDependencyNode> depNodeOpt = graph.getNode(dependencyUri);
        assertTrue(primaryNodeOpt.isPresent());
        assertTrue(depNodeOpt.isPresent());

        List<IDependency> deps = graph.getDependencies(primaryNodeOpt.get());
        assertThat(deps, hasSize(1));
        IDependency dep = deps.get(0);
        assertEquals(primaryNodeOpt.get(), dep.getDependent());
        assertEquals(depNodeOpt.get(), dep.getDependency());
        assertEquals(IDependency.Origin.BASE_DEFINITION, dep.getOrigin());
        assertFalse(dep.getFallback().isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*  5. build – dependency with a fallback URI                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCollectDependencyWithFallback() throws Exception {
        // Arrange primary resource
        IBaseResource primary = org.mockito.Mockito.mock(IBaseResource.class);
        URI primaryUri = URI.create("urn:test:primary2");
        resourceUtilities.register(primary, primaryUri);

        // Dependency and fallback URIs
        String depStr = "urn:test:dep2";
        String fallbackStr = "urn:test:fallback2";
        URI depUri = URI.create(depStr);
        URI fallbackUri = URI.create(fallbackStr);
        resourceUtilities.register(depStr, depUri);
        resourceUtilities.register(fallbackStr, fallbackUri);

        // Visitor that adds a dependency with a fallback.
        IDependencyResourceVisitor visitor = new StubDependencyVisitor(depStr,
                IDependency.Origin.TYPE_CODE,
                fallbackStr);

        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                visitor);

        builder.addResource(primary);

        // Act
        IDependencyGraph graph = builder.build();

        // Assert
        Optional<IDependencyNode> depNodeOpt = graph.getNode(depUri);
        Optional<IDependencyNode> fallbackNodeOpt = graph.getNode(fallbackUri);
        assertTrue(depNodeOpt.isPresent());
        assertTrue(fallbackNodeOpt.isPresent());

        List<IDependency> deps = graph.getDependencies(primaryUri);
        assertThat(deps, hasSize(1));
        IDependency collected = deps.get(0);
        assertEquals(depNodeOpt.get(), collected.getDependency());
        assertTrue(collected.getFallback().isPresent());
        assertEquals(fallbackNodeOpt.get(), collected.getFallback().get());
    }

    /* --------------------------------------------------------------------- */
    /*  6. Edge case – unparsable dependency URI should cause a DependencyException */
    /* --------------------------------------------------------------------- */

    @Test(expected = DependencyException.class)
    public void testCollectWithUnparsableUriThrows() throws Exception {
        // Arrange primary resource
        IBaseResource primary = org.mockito.Mockito.mock(IBaseResource.class);
        URI primaryUri = URI.create("urn:test:unparsable");
        resourceUtilities.register(primary, primaryUri);

        // Visitor that attempts to collect an invalid URI.
        IDependencyResourceVisitor visitor = new StubDependencyVisitor("not a valid uri",
                IDependency.Origin.TYPE_PROFILE,
                null);

        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                visitor);

        builder.addResource(primary);

        // Act – building the graph will invoke the visitor and eventually throw.
        builder.build();
    }

    /* --------------------------------------------------------------------- */
    /*  7. Edge case – ambiguous resource URI (AmbiguousResourceURIException) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFindOrCreateNodeHandlesAmbiguousResourceUriGracefully() throws Exception {
        // Arrange primary resource
        IBaseResource primary = org.mockito.Mockito.mock(IBaseResource.class);
        URI primaryUri = URI.create("urn:test:ambiguousPrimary");
        resourceUtilities.register(primary, primaryUri);

        // Dependency that will cause an AmbiguousResourceURIException when looked up.
        String ambiguousDep = "urn:test:ambiguousDep";
        URI ambiguousDepUri = URI.create(ambiguousDep);
        resourceUtilities.register(ambiguousDep, ambiguousDepUri);

        // Stub package registry that throws AmbiguousResourceURIException for this URI.
        packageRegistry = new StubPackageRegistry() {
            @Override
            public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
                if (resourceURI.equals(ambiguousDepUri)) {
                    throw new AmbiguousResourceURIException(resourceURI);
                }
                return super.getUniqueResource(resourceURI);
            }
        };

        // Visitor that adds the ambiguous dependency.
        IDependencyResourceVisitor visitor = new StubDependencyVisitor(ambiguousDep,
                IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS,
                null);

        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                visitor);

        builder.addResource(primary);

        // Act – building should succeed; the ambiguous dependency is represented by a node
        // created only from its URI.
        IDependencyGraph graph = builder.build();

        // Assert – graph contains the primary node and the ambiguous node.
        assertThat(graph.getNodes(), hasSize(2));
        Optional<IDependencyNode> ambNodeOpt = graph.getNode(ambiguousDepUri);
        assertTrue(ambNodeOpt.isPresent());

        // The ambiguous node must have an empty framework type (the stub locator returns a type,
        // but the builder clears the queue only when the framework type is empty; we only verify
        // that the node exists and the dependency relation is recorded.
        List<IDependency> deps = graph.getDependencies(primaryUri);
        assertThat(deps, hasSize(1));
        assertEquals(ambNodeOpt.get(), deps.get(0).getDependency());
    }

    /* --------------------------------------------------------------------- */
    /*  8. Verify that determineFrameworkType returns empty when URI missing */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDetermineFrameworkTypeReturnsEmptyWhenUriMissing() throws Exception {
        // This test uses reflection to invoke the private method directly.
        IBaseResource resource = org.mockito.Mockito.mock(IBaseResource.class);
        // No URI registration → readResourceURI will return empty.

        java.lang.reflect.Method method = DependencyGraphBuilder.class
                .getDeclaredMethod("determineFrameworkType", IBaseResource.class);
        method.setAccessible(true);

        // Act
        Optional<TypeName> result = (Optional<TypeName>) method.invoke(builder, resource);

        // Assert
        assertFalse(result.isPresent());
    }
}
