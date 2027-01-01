package de.fhlintstone.fhir.dependencies;
import de.fhlintstone.accessors.implementations.IMappedType;


import com.google.common.base.Strings;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IFhirPackage;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class DependencyGraphBuilderTest {

    /** Simple stub implementation of {@link IBaseResource}. */
    private static class SimpleResource implements IBaseResource {
        private final String id;

        SimpleResource(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleResource)) return false;
            SimpleResource that = (SimpleResource) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "SimpleResource{id='" + id + "'}";
        }
    }

    /** Minimal {@link IResourceUtilities.ResourceURIContents} implementation. */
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

    /** Stub {@link IResourceUtilities}. */
    private static class StubResourceUtilities implements IResourceUtilities {
        private final Map<IBaseResource, URI> resourceToUri = new HashMap<>();
        private final Map<String, URI> stringToUri = new HashMap<>();

        void mapResource(IBaseResource resource, URI uri) {
            resourceToUri.put(resource, uri);
        }

        void mapString(String uriString, URI uri) {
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
            return null;
        }
    }

    /** Stub {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<URI, Optional<TypeName>> uriToType = new HashMap<>();

        void map(URI uri, Optional<TypeName> type) {
            uriToType.put(uri, type);
        }

        @Override
        public Optional<TypeName> determineType(URI resourceURI) {
            return uriToType.getOrDefault(resourceURI, Optional.empty());
        }

        // The remaining methods are irrelevant for the tests – provide dummy implementations.
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) { return null; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return null; }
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
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub {@link IPackageRegistry}. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> uriToResource = new HashMap<>();

        void register(URI uri, IBaseResource resource) {
            uriToResource.put(uri, resource);
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(File packageFile) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(uriToResource.get(resourceURI));
        }
        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /** Stub {@link IDependencyResourceVisitor}. It adds a single dependency when visiting a resource. */
    private static class StubVisitor implements IDependencyResourceVisitor {
        private final String dependencyUri;
        private final IDependency.Origin origin;

        StubVisitor(String dependencyUri, IDependency.Origin origin) {
            this.dependencyUri = dependencyUri;
            this.origin = origin;
        }

        @Override
        public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException {
            collector.collect(dependencyUri, origin);
        }
    }

    private DependencyGraphBuilder builder;
    private StubPackageRegistry packageRegistry;
    private StubResourceUtilities resourceUtilities;
    private StubFrameworkTypeLocator frameworkLocator;
    private StubVisitor visitor;

    @Before
    public void setUp() {
        packageRegistry = new StubPackageRegistry();
        resourceUtilities = new StubResourceUtilities();
        frameworkLocator = new StubFrameworkTypeLocator();
        // default visitor does nothing – will be overridden per test
        visitor = new StubVisitor("http://example.org/unused", IDependency.Origin.BASE_DEFINITION);
        builder = new DependencyGraphBuilder(packageRegistry, resourceUtilities, frameworkLocator, visitor);
    }

    @Test
    public void testAddResourceAndDuplicateDetection() throws Exception {
        SimpleResource res = new SimpleResource("R1");
        URI uri = new URI("http://example.org/Resource/R1");
        resourceUtilities.mapResource(res, uri);
        frameworkLocator.map(uri, Optional.empty());

        // First addition must succeed
        builder.addResource(res);

        // Adding the same instance again must raise DependencyException
        try {
            builder.addResource(res);
            fail("Expected DependencyException due to duplicate resource");
        } catch (DependencyException ex) {
            assertTrue(ex.getMessage().contains("already been added"));
        }
    }

    @Test
    public void testBuildCreatesGraphWithOneDependency() throws Exception {
        // Primary resource
        SimpleResource primary = new SimpleResource("Primary");
        URI primaryUri = new URI("http://example.org/Primary");
        resourceUtilities.mapResource(primary, primaryUri);
        frameworkLocator.map(primaryUri, Optional.empty());

        // Dependent resource that will be resolved via package registry
        SimpleResource dependent = new SimpleResource("Dependent");
        URI dependentUri = new URI("http://example.org/Dependent");
        resourceUtilities.mapString(dependentUri.toString(), dependentUri);
        packageRegistry.register(dependentUri, dependent);
        frameworkLocator.map(dependentUri, Optional.empty());

        // Visitor will declare a dependency from primary -> dependent
        visitor = new StubVisitor(dependentUri.toString(), IDependency.Origin.BASE_DEFINITION);
        builder = new DependencyGraphBuilder(packageRegistry, resourceUtilities, frameworkLocator, visitor);
        builder.addResource(primary);

        IDependencyGraph graph = builder.build();

        // Verify both nodes are present
        assertEquals(2, graph.getNodes().size());

        // Verify there is exactly one dependency linking the two nodes
        List<IDependency> deps = graph.getDependencies();
        assertEquals(1, deps.size());
        IDependency dep = deps.get(0);
        assertEquals(primaryUri, dep.getDependent().getResourceURI());
        assertEquals(dependentUri, dep.getDependency().getResourceURI());
        assertEquals(IDependency.Origin.BASE_DEFINITION, dep.getOrigin());
    }

    @Test
    public void testFindOrCreateNodeFailsWhenURICannotBeParsed() throws Exception {
        // Set up a visitor that tries to add an unparsable dependency string
        String badUriString = "not-a-valid-uri";
        visitor = new StubVisitor(badUriString, IDependency.Origin.BASE_DEFINITION);
        builder = new DependencyGraphBuilder(packageRegistry, resourceUtilities, frameworkLocator, visitor);

        SimpleResource res = new SimpleResource("Bad");
        URI resUri = new URI("http://example.org/Bad");
        resourceUtilities.mapResource(res, resUri);
        frameworkLocator.map(resUri, Optional.empty());
        builder.addResource(res);

        try {
            builder.build();
            fail("Expected DependencyException due to unparseable URI");
        } catch (DependencyException ex) {
            assertTrue(ex.getMessage().contains("cannot be parsed"));
        }
    }

    @Test
    public void testDetermineFrameworkTypeReturnsEmptyWhenURIMissing() throws Exception {
        // Resource without a URI – readResourceURI will return empty Optional
        SimpleResource noUriRes = new SimpleResource("NoUri");
        resourceUtilities.mapResource(noUriRes, null); // no mapping -> null URI

        // Directly invoke the private method via reflection
        java.lang.reflect.Method method = DependencyGraphBuilder.class.getDeclaredMethod("determineFrameworkType", IBaseResource.class);
        method.setAccessible(true);
        Optional<TypeName> result = (Optional<TypeName>) method.invoke(builder, noUriRes);
        assertFalse("Framework type should be empty when URI is missing", result.isPresent());
    }

    @Test
    public void testCollectWhenCurrentNodeIsNullThrowsIllegalStateException() throws Exception {
        // Use reflection to obtain the inner builder class and instantiate it
        java.lang.reflect.Constructor<?> ctor = DependencyGraphBuilder.InternalDependencyGraphBuilder.class.getDeclaredConstructor(DependencyGraphBuilder.class);
        ctor.setAccessible(true);
        Object internalBuilder = ctor.newInstance(builder);

        // Directly invoke collect without having visited any node first
        java.lang.reflect.Method collectMethod = DependencyGraphBuilder.InternalDependencyGraphBuilder.class
                .getDeclaredMethod("collect", String.class, IDependency.Origin.class, String.class);
        collectMethod.setAccessible(true);

        try {
            collectMethod.invoke(internalBuilder, "http://example.org/any", IDependency.Origin.BASE_DEFINITION, null);
            fail("Expected IllegalStateException because currentNode is not set");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalStateException);
        }
    }
}
