package de.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.packages.PackageFileException;
import java.io.File;
import java.net.URI;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link DependencyGraphBuilder}.
 *
 * The tests use lightweight stub implementations for the library interfaces
 * (IPackageRegistry, IFrameworkTypeLocator, IResourceUtilities,
 * IDependencyResourceVisitor) instead of mocks, as required by the
 * specification.  Mockito is used only for the {@link IBaseResource}
 * instances, which belong to the external HL7 FHIR model and are not part of
 * the library under test.
 */
public class DependencyGraphBuilderTest {

    private static final URI RESOURCE_URI_1 = URI.create("urn:test:resource1");
    private static final URI RESOURCE_URI_2 = URI.create("urn:test:resource2");
    private static final URI RESOURCE_URI_3 = URI.create("urn:test:resource3");
    private static final URI RESOURCE_URI_FALLBACK = URI.create("urn:test:fallback");

    private DependencyGraphBuilder builder;
    private StubPackageRegistry packageRegistry;
    private StubResourceUtilities resourceUtilities;
    private StubFrameworkTypeLocator frameworkTypeLocator;
    private StubDependencyResourceVisitor visitor;

    @Before
    public void setUp() {
        packageRegistry = new StubPackageRegistry();
        resourceUtilities = new StubResourceUtilities();
        frameworkTypeLocator = new StubFrameworkTypeLocator();
        visitor = new StubDependencyResourceVisitor();

        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                visitor);
    }

    /**
     * Helper to create a mock {@link IBaseResource} that the {@link StubResourceUtilities}
     * can recognise.
     */
    private IBaseResource mockResource(URI uri) {
        IBaseResource mock = Mockito.mock(IBaseResource.class);
        // store the uri inside the mock using a simple map (the stub utilities will look it up)
        resourceUtilities.registerMockResource(mock, uri);
        return mock;
    }

    /** --------------------------------------------------------------------- **/
    /**  Test addResource – successful addition                               **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testAddResourceSuccess() throws Exception {
        IBaseResource resource = mockResource(RESOURCE_URI_1);
        builder.addResource(resource);

        IDependencyGraph graph = builder.build();

        // exactly one node, matching the URI we supplied
        assertThat(graph.getNodes(), hasSize(1));
        IDependencyNode node = graph.getNodes().get(0);
        assertThat(node.getResourceURI(), is(RESOURCE_URI_1));
        assertTrue(node.getResource().isPresent());
        assertThat(node.getResource().get(), sameInstance(resource));
        // framework type is empty because our stub locator returns empty
        assertFalse(node.getFrameworkType().isPresent());
    }

    /** --------------------------------------------------------------------- **/
    /**  Test addResource – duplicate detection throws DependencyException   **/
    /** --------------------------------------------------------------------- **/
    @Test(expected = DependencyException.class)
    public void testAddResourceDuplicateThrows() throws Exception {
        IBaseResource resource = mockResource(RESOURCE_URI_1);
        builder.addResource(resource);
        // second addition of the *same* instance must fail
        builder.addResource(resource);
    }

    /** --------------------------------------------------------------------- **/
    /**  Test addResource – missing URI leads to DependencyException          **/
    /** --------------------------------------------------------------------- **/
    @Test(expected = DependencyException.class)
    public void testAddResourceMissingUriThrows() throws Exception {
        // Create a mock resource whose URI is deliberately not registered
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        // No registration in StubResourceUtilities → uri() will be empty
        builder.addResource(resource);
    }

    /** --------------------------------------------------------------------- **/
    /**  Test that the visitor can add dependencies (including fallback)      **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testBuildCollectsDependencies() throws Exception {
        // primary resource
        IBaseResource primary = mockResource(RESOURCE_URI_1);
        // dependency resources that will be resolved via the stub package registry
        IBaseResource dep2 = mockResource(RESOURCE_URI_2);
        IBaseResource dep3 = mockResource(RESOURCE_URI_3);
        IBaseResource fallback = mockResource(RESOURCE_URI_FALLBACK);

        // Register the resources in the package registry so that they can be
        // retrieved by URI during findOrCreateNode().
        packageRegistry.registerUniqueResource(RESOURCE_URI_2, dep2);
        packageRegistry.registerUniqueResource(RESOURCE_URI_3, dep3);
        packageRegistry.registerUniqueResource(RESOURCE_URI_FALLBACK, fallback);

        // Configure the visitor to emit two dependencies when visiting the primary resource:
        //   1) a simple dependency without fallback
        //   2) a dependency with a fallback URI
        visitor.addPlannedDependency(RESOURCE_URI_1, "urn:test:dep2", IDependency.Origin.BASE_DEFINITION, null);
        visitor.addPlannedDependency(RESOURCE_URI_1, "urn:test:dep3", IDependency.Origin.TYPE_CODE, "urn:test:fallback");

        // Add the primary resource and build the graph
        builder.addResource(primary);
        IDependencyGraph graph = builder.build();

        // -----------------------------------------------------------------
        // Verify node count (primary + 3 dependency nodes + fallback)
        // -----------------------------------------------------------------
        assertThat(graph.getNodes(), hasSize(5));

        // -----------------------------------------------------------------
        // Verify that the dependencies are present with correct origins
        // -----------------------------------------------------------------
        assertThat(graph.getDependencies(), hasSize(2));

        // Helper to locate a dependency by its dependent node URI
        IDependency depTo2 = graph.getDependencies().stream()
                .filter(d -> d.getDependent().getResourceURI().equals(RESOURCE_URI_1)
                        && d.getDependency().getResourceURI().equals(URI.create("urn:test:dep2")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Dependency to dep2 not found"));
        assertThat(depTo2.getOrigin(), is(IDependency.Origin.BASE_DEFINITION));
        assertFalse(depTo2.getFallback().isPresent());

        IDependency depTo3 = graph.getDependencies().stream()
                .filter(d -> d.getDependent().getResourceURI().equals(RESOURCE_URI_1)
                        && d.getDependency().getResourceURI().equals(URI.create("urn:test:dep3")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Dependency to dep3 not found"));
        assertThat(depTo3.getOrigin(), is(IDependency.Origin.TYPE_CODE));
        assertTrue(depTo3.getFallback().isPresent());
        assertThat(depTo3.getFallback().get().getResourceURI(), is(RESOURCE_URI_FALLBACK));
    }

    /** --------------------------------------------------------------------- **/
    /**  Test that an ambiguous URI exception does not abort graph building      **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testFindOrCreateNodeHandlesAmbiguousException() throws Exception {
        // Primary resource
        IBaseResource primary = mockResource(RESOURCE_URI_1);
        // Dependency URI that will cause an AmbiguousResourceURIException
        String ambiguousUri = "urn:test:ambiguous";

        // Visitor will request the ambiguous dependency
        visitor.addPlannedDependency(RESOURCE_URI_1, ambiguousUri, IDependency.Origin.TYPE_PROFILE, null);

        // Configure package registry to throw the exception for that URI
        packageRegistry.registerAmbiguousUri(URI.create(ambiguousUri));

        // Build graph – should succeed despite the exception
        builder.addResource(primary);
        IDependencyGraph graph = builder.build();

        // Graph must contain the ambiguous node (framework type empty)
        IDependencyNode ambiguousNode = graph.getNode(URI.create(ambiguousUri))
                .orElseThrow(() -> new AssertionError("Ambiguous node missing"));
        assertFalse(ambiguousNode.getFrameworkType().isPresent());

        // Dependency must be recorded
        assertThat(graph.getDependencies(), hasSize(1));
        IDependency dep = graph.getDependencies().get(0);
        assertThat(dep.getDependency().getResourceURI(), is(URI.create(ambiguousUri)));
    }

    /** --------------------------------------------------------------------- **/
    /**  Test that framework type determination works when a type is present **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testFrameworkTypeIsRecordedWhenLocatorReturnsValue() throws Exception {
        // Create a locator that returns a concrete TypeName for a specific URI
        frameworkTypeLocator = new StubFrameworkTypeLocator() {
            @Override
            public Optional<TypeName> determineType(URI resourceURI) {
                if (resourceURI.equals(RESOURCE_URI_1)) {
                    return Optional.of(TypeName.get(String.class));
                }
                return Optional.empty();
            }
        };
        // Re‑create builder with the new locator
        builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                visitor);

        IBaseResource resource = mockResource(RESOURCE_URI_1);
        builder.addResource(resource);
        IDependencyGraph graph = builder.build();

        IDependencyNode node = graph.getNode(RESOURCE_URI_1)
                .orElseThrow(() -> new AssertionError("Node missing"));
        assertTrue(node.getFrameworkType().isPresent());
        assertThat(node.getFrameworkType().get(), is(TypeName.get(String.class)));
    }

    /** --------------------------------------------------------------------- **/
    /**  Stub implementation of IPackageRegistry used in the tests            **/
    /** --------------------------------------------------------------------- **/
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> uniqueResources = new HashMap<>();
        private final Map<URI, AmbiguousResourceURIException> ambiguousUris = new HashMap<>();

        void registerUniqueResource(URI uri, IBaseResource resource) {
            uniqueResources.put(uri, resource);
        }

        void registerAmbiguousUri(URI uri) {
            ambiguousUris.put(uri, new AmbiguousResourceURIException(uri));
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (ambiguousUris.containsKey(resourceURI)) {
                throw ambiguousUris.get(resourceURI);
            }
            return Optional.ofNullable(uniqueResources.get(resourceURI));
        }

        // The remaining methods are not used by the builder – they throw
        // UnsupportedOperationException to keep the stub minimal.
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public IFhirPackage register(File packageFile) throws PackageFileException { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { throw new UnsupportedOperationException(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { throw new UnsupportedOperationException(); }
    }

    /** --------------------------------------------------------------------- **/
    /**  Stub implementation of IFrameworkTypeLocator used in the tests       **/
    /** --------------------------------------------------------------------- **/
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<de.fhlintstone.accessors.implementations.IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableCollection<de.fhlintstone.accessors.implementations.IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { throw new UnsupportedOperationException(); }
        @Override public TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { throw new UnsupportedOperationException(); }
        @Override public TypeName getConfigurationType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBackboneElementType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getExtensionType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBaseType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getGenericType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getCodingType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getPropertyType() { throw new UnsupportedOperationException(); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { throw new UnsupportedOperationException(); }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { throw new UnsupportedOperationException(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { throw new UnsupportedOperationException(); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { throw new UnsupportedOperationException(); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { throw new UnsupportedOperationException(); }
    }

    /** --------------------------------------------------------------------- **/
    /**  Stub implementation of IResourceUtilities used in the tests           **/
    /** --------------------------------------------------------------------- **/
    private static class StubResourceUtilities implements IResourceUtilities {
        // Keeps a mapping from mock IBaseResource instances to the URIs we want them to report.
        private final Map<IBaseResource, URI> resourceToUri = new HashMap<>();

        void registerMockResource(IBaseResource resource, URI uri) {
            resourceToUri.put(resource, uri);
        }

        @Override
        public ResourceURIContents readResourceURI(IBaseResource resource) {
            URI uri = resourceToUri.get(resource);
            return new SimpleResourceURIContents(Optional.ofNullable(uri));
        }

        @Override
        public ResourceURIContents parseResourceURI(String resourceURL) {
            try {
                URI uri = URI.create(resourceURL);
                return new SimpleResourceURIContents(Optional.of(uri));
            } catch (IllegalArgumentException e) {
                return new SimpleResourceURIContents(Optional.empty());
            }
        }

        @Override public Optional<String> readResourceURL(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public URI determineURIFromTypeCode(String typeCode) { throw new UnsupportedOperationException(); }

        /** Simple stand‑in for the real ResourceURIContents type. */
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

    /** --------------------------------------------------------------------- **/
    /**  Stub implementation of IDependencyResourceVisitor used in the tests   **/
    /** --------------------------------------------------------------------- **/
    private static class StubDependencyResourceVisitor implements IDependencyResourceVisitor {
        /** Map of dependent‑node‑URI → list of dependency specifications to emit. */
        private final Map<URI, java.util.List<DependencySpec>> plans = new HashMap<>();

        void addPlannedDependency(URI dependentUri, String dependencyUri, IDependency.Origin origin, String fallback) {
            plans.computeIfAbsent(dependentUri, k -> new java.util.ArrayList<>())
                 .add(new DependencySpec(dependencyUri, origin, fallback));
        }

        @Override
        public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException {
            // Resolve the resource's URI via the same utilities that the builder uses.
            // For simplicity we ask the stub utilities directly (they are static in the test).
            // In real code the visitor would not need to know the URI, but our test
            // needs to map the resource to the planned list.
            URI resourceUri = ((StubResourceUtilities) ((DependencyGraphBuilderTest) null).resourceUtilities)
                    .resourceToUri.get(resource);
            if (resourceUri == null) {
                throw new DependencyException("Resource URI not known to visitor stub");
            }

            java.util.List<DependencySpec> specs = plans.getOrDefault(resourceUri, Collections.emptyList());
            for (DependencySpec spec : specs) {
                if (spec.fallback == null) {
                    collector.collect(spec.dependencyUri, spec.origin);
                } else {
                    collector.collect(spec.dependencyUri, spec.origin, spec.fallback);
                }
            }
        }

        private static class DependencySpec {
            final String dependencyUri;
            final IDependency.Origin origin;
            final String fallback;

            DependencySpec(String dependencyUri, IDependency.Origin origin, String fallback) {
                this.dependencyUri = dependencyUri;
                this.origin = origin;
                this.fallback = fallback;
            }
        }
    }
}
