package de.fhlintstone.fhir.dependencies;

import com.google.common.base.Strings;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.IResourceUtilities.ResourceURIContents;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IFhirPackage;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class DependencyGraphBuilderTest {

    /* --------------------------------------------------------------------- */
    /* Helper / stub implementations                                           */
    /* --------------------------------------------------------------------- */

    /** Minimal implementation of {@link ResourceURIContents}. */
    private static class SimpleResourceURIContents implements ResourceURIContents {
        private final Optional<URI> uri;

        SimpleResourceURIContents(Optional<URI> uri) {
            this.uri = uri;
        }

        @Override
        public Optional<URI> uri() {
            return uri;
        }
    }

    /** Stub for {@link IResourceUtilities}. */
    private static class StubResourceUtilities implements IResourceUtilities {
        private final URI fixedUri;
        private final boolean returnEmptyUri; // used to simulate missing URI

        StubResourceUtilities(URI fixedUri) {
            this(fixedUri, false);
        }

        StubResourceUtilities(URI fixedUri, boolean returnEmptyUri) {
            this.fixedUri = fixedUri;
            this.returnEmptyUri = returnEmptyUri;
        }

        @Override
        public ResourceURIContents readResourceURI(IBaseResource resource) {
            return returnEmptyUri
                    ? new SimpleResourceURIContents(Optional.empty())
                    : new SimpleResourceURIContents(Optional.ofNullable(fixedUri));
        }

        @Override
        public ResourceURIContents parseResourceURI(String resourceURL) {
            try {
                URI u = new URI(resourceURL);
                return new SimpleResourceURIContents(Optional.of(u));
            } catch (Exception e) {
                return new SimpleResourceURIContents(Optional.empty());
            }
        }

        @Override
        public Optional<String> readResourceURL(IBaseResource resource) {
            return Optional.empty();
        }

        @Override
        public URI determineURIFromTypeCode(String typeCode) {
            return null;
        }
    }

    /** Stub for {@link IFrameworkTypeLocator}. Returns an empty Optional for every URI. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override
        public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.empty();
        }

        // The remaining methods are not needed for the tests – they simply throw.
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
        @Override public Optional<TypeName> determinePrimitiveType(Optional<TypeName> frameworkType) { throw new UnsupportedOperationException(); }
    }

    /** Stub for {@link IDependencyResourceVisitor}. */
    private static class StubVisitor implements IDependencyResourceVisitor {
        private final boolean addFallback;

        StubVisitor(boolean addFallback) {
            this.addFallback = addFallback;
        }

        @Override
        public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException {
            // Simulate a single dependency collection.
            if (addFallback) {
                collector.collect(
                        "http://example.org/fhir/StructureDefinition/Observation",
                        Origin.TYPE_CODE,
                        "http://example.org/fhir/StructureDefinition/ObservationFallback");
            } else {
                collector.collect(
                        "http://example.org/fhir/StructureDefinition/Observation",
                        Origin.TYPE_CODE);
            }
        }
    }

    /** Stub for {@link IPackageRegistry}. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final boolean throwAmbiguous;
        private final Optional<IBaseResource> uniqueResource;

        StubPackageRegistry(Optional<IBaseResource> uniqueResource, boolean throwAmbiguous) {
            this.uniqueResource = uniqueResource;
            this.throwAmbiguous = throwAmbiguous;
        }

        StubPackageRegistry(Optional<IBaseResource> uniqueResource) {
            this(uniqueResource, false);
        }

        @Override
        public void clear() {}

        @Override
        public IFhirPackage register(java.io.File packageFile) { return null; }

        @Override
        public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }

        @Override
        public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }

        @Override
        public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }

        @Override
        public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return uniqueResource;
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }

        @Override
        public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }

        @Override
        public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /* --------------------------------------------------------------------- */
    /* Helper method to build a DependencyGraphBuilder with controllable stubs */
    /* --------------------------------------------------------------------- */

    private DependencyGraphBuilder createBuilder(URI resourceUri,
                                                  boolean uriEmpty,
                                                  Optional<IBaseResource> registryResult,
                                                  boolean ambiguous,
                                                  boolean visitorAddsFallback) {
        IResourceUtilities ru = new StubResourceUtilities(resourceUri, uriEmpty);
        IFrameworkTypeLocator ft = new StubFrameworkTypeLocator();
        IPackageRegistry pr = new StubPackageRegistry(registryResult, ambiguous);
        IDependencyResourceVisitor visitor = new StubVisitor(visitorAddsFallback);
        return new DependencyGraphBuilder(pr, ru, ft, visitor);
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic successful addition and graph building                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddResourceAndBuild_successful() throws Exception {
        URI patientUri = new URI("http://example.org/fhir/StructureDefinition/Patient");
        DependencyGraphBuilder builder = createBuilder(patientUri,
                false,
                Optional.empty(),
                false,
                false);

        Patient patient = new Patient();
        builder.addResource(patient);

        IDependencyGraph graph = builder.build();

        // Verify that the graph contains exactly one node with the expected URI.
        assertEquals(1, graph.getNodes().size());
        assertTrue(graph.getNode(patientUri).isPresent());

        // No dependencies should have been collected because the stub visitor does not add any.
        assertEquals(0, graph.getDependencies().size());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Duplicate resource addition must raise DependencyException          */
    /* --------------------------------------------------------------------- */

    @Test(expected = DependencyException.class)
    public void testAddResource_duplicate_throwsException() throws Exception {
        URI patientUri = new URI("http://example.org/fhir/StructureDefinition/Patient");
        DependencyGraphBuilder builder = createBuilder(patientUri,
                false,
                Optional.empty(),
                false,
                false);

        Patient patient = new Patient();
        builder.addResource(patient);
        // Adding the same instance again should trigger the duplicate‑check.
        builder.addResource(patient);
    }

    /* --------------------------------------------------------------------- */
    /* 3. Resource without a determinable URI must cause DependencyException  */
    /* --------------------------------------------------------------------- */

    @Test(expected = DependencyException.class)
    public void testAddResource_missingUri_throwsException() throws Exception {
        // StubResourceUtilities is configured to return an empty Optional for the URI.
        URI dummy = new URI("http://example.org/fhir/StructureDefinition/Dummy");
        DependencyGraphBuilder builder = createBuilder(dummy,
                true,               // returnEmptyUri = true
                Optional.empty(),
                false,
                false);

        Patient patient = new Patient();
        builder.addResource(patient);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Visitor collects a dependency – verify that the graph records it   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testVisitor_collectsDependency_successful() throws Exception {
        URI patientUri = new URI("http://example.org/fhir/StructureDefinition/Patient");
        DependencyGraphBuilder builder = createBuilder(patientUri,
                false,
                Optional.empty(),
                false,
                false); // visitor without fallback

        Patient patient = new Patient();
        builder.addResource(patient);
        IDependencyGraph graph = builder.build();

        // One dependency should have been recorded (the stub visitor always adds one).
        assertEquals(1, graph.getDependencies().size());

        // Verify that the dependent node is the Patient node we added.
        IDependency dep = graph.getDependencies().get(0);
        assertTrue(dep.getDependent().getResourceURI().equals(patientUri));

        // Verify that the dependency node URI matches the one the visitor reported.
        assertEquals(new URI("http://example.org/fhir/StructureDefinition/Observation"),
                dep.getDependency().getResourceURI());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Visitor collects a dependency with a fallback node                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testVisitor_collectsDependencyWithFallback() throws Exception {
        URI patientUri = new URI("http://example.org/fhir/StructureDefinition/Patient");
        DependencyGraphBuilder builder = createBuilder(patientUri,
                false,
                Optional.empty(),
                false,
                true); // visitor adds fallback

        Patient patient = new Patient();
        builder.addResource(patient);
        IDependencyGraph graph = builder.build();

        // Still only one dependency, but it should have a fallback attached.
        assertEquals(1, graph.getDependencies().size());
        IDependency dep = graph.getDependencies().get(0);
        assertTrue(dep.getFallback().isPresent());

        // Verify fallback URI.
        assertEquals(new URI("http://example.org/fhir/StructureDefinition/ObservationFallback"),
                dep.getFallback().get().getResourceURI());
    }

    /* --------------------------------------------------------------------- */
    /* 6. AmbiguousResourceURIException handling – builder should still work  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAmbiguousResourceUriHandledGracefully() throws Exception {
        // The registry will throw AmbiguousResourceURIException when asked for the dependency.
        URI patientUri = new URI("http://example.org/fhir/StructureDefinition/Patient");
        DependencyGraphBuilder builder = createBuilder(patientUri,
                false,
                Optional.empty(),
                true,    // trigger ambiguous exception
                false);

        Patient patient = new Patient();
        builder.addResource(patient);
        IDependencyGraph graph = builder.build();

        // The graph should still contain the patient node and the dependency node (created via URI only).
        assertEquals(1, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());

        IDependency dep = graph.getDependencies().get(0);
        // The dependency node’s framework type will be empty (as per StubFrameworkTypeLocator) but the node exists.
        assertNotNull(dep.getDependency());
    }
}
