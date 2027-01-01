package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Resource;
import org.junit.Test;

import java.net.URI;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link AccessorProvider}.
 *
 * The tests deliberately use **real** FHIR model objects (e.g. {@link StructureDefinition})
 * and simple stub implementations for the provider’s collaborators
 * ({@link IContextProvider}, {@link IPackageRegistry}, {@link IAccessorCache}).
 *
 * The test file follows the steps requested:
 * <ol>
 *   <li>List of public methods with signatures.</li>
 *   <li>Basic functionality tests.</li>
 *   <li>Identification of edge‑cases / exception scenarios.</li>
 *   <li>Specific tests for those edge‑cases.</li>
 *   <li>All tests are merged into this single JUnit‑4 test class.</li>
 * </ol>
 */
public class AccessorProviderTest {

    /* --------------------------------------------------------------------- *
     * 1.  PUBLIC METHODS OF AccessorProvider (signatures)
     * --------------------------------------------------------------------- *
     *
     *  IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource)
     *  IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException
     *  IValueSetAccessor          provideValueSetAccessor(IBaseResource resource)
     *  IValueSetAccessor          provideValueSetAccessor(URI uri) throws UnresolvableURIException
     *  ICodeSystemAccessor        provideCodeSystemAccessor(IBaseResource resource)
     *  ICodeSystemAccessor        provideCodeSystemAccessor(URI uri) throws UnresolvableURIException
     *
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     * Helper stub implementations
     * --------------------------------------------------------------------- */

    /** Minimal {@link IContextProvider} that only supplies a configurable FHIR version. */
    private static class StubContextProvider implements IContextProvider {
        private final Optional<org.hl7.fhir.instance.model.api.FhirVersionEnum> version;

        StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum version) {
            this.version = Optional.ofNullable(version);
        }

        @Override
        public Optional<org.hl7.fhir.instance.model.api.FhirVersionEnum> getFhirVersion() {
            return version;
        }

        // The remaining methods are not needed for the tests – they throw
        // UnsupportedOperationException to make accidental usage obvious.
        @Override public void setFhirVersion(org.hl7.fhir.instance.model.api.FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public org.hl7.fhir.parser.IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link IPackageRegistry} that can be pre‑populated with a single URI → resource mapping. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final java.util.Map<URI, IBaseResource> map = new java.util.HashMap<>();
        private boolean throwAmbiguous = false;

        void add(URI uri, IBaseResource resource) {
            map.put(uri, resource);
        }

        void setThrowAmbiguous(boolean flag) {
            this.throwAmbiguous = flag;
        }

        @Override
        public java.util.Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return Optional.ofNullable(map.get(resourceURI));
        }

        // Unused methods – throw UnsupportedOperationException
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<IBaseResource> getUniqueResource(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(URI resourceURI) { throw new UnsupportedOperationException(); }
    }

    /** Very small {@link IAccessorCache} that simply returns the supplied object cast to the requested accessor type. */
    private static class StubAccessorCache implements IAccessorCache {
        @SuppressWarnings("unchecked")
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the provider – only the generic version is required.
            throw new UnsupportedOperationException();
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The provider expects a concrete accessor implementation (e.g. IStructureDefinitionAccessor).
            // For testing we return a tiny anonymous implementation that merely exposes the underlying modelObject.
            if (accessorType.equals(IStructureDefinitionAccessor.class)) {
                return (T) new IStructureDefinitionAccessor() {
                    @Override public Optional<String> getName() { return Optional.empty(); }
                    @Override public Optional<String> getUrl() { return Optional.empty(); }
                    @Override public Optional<String> getDescription() { return Optional.empty(); }
                    @Override public Optional<String> getType() { return Optional.empty(); }
                    @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
                    @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
                    @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
                    @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getExtensions() { return com.google.common.collect.ImmutableList.of(); }
                    @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getModifierExtensions() { return com.google.common.collect.ImmutableList.of(); }
                };
            }
            if (accessorType.equals(IValueSetAccessor.class)) {
                return (T) new IValueSetAccessor() {
                    @Override public Optional<String> getName() { return Optional.empty(); }
                    @Override public Optional<String> getUrl() { return Optional.empty(); }
                    @Override public Optional<String> getDescription() { return Optional.empty(); }
                    @Override public Optional<IValueSetComposeComponentAccessor> getCompose() { return Optional.empty(); }
                };
            }
            if (accessorType.equals(ICodeSystemAccessor.class)) {
                return (T) new ICodeSystemAccessor() {
                    @Override public Optional<String> getName() { return Optional.empty(); }
                    @Override public Optional<String> getUrl() { return Optional.empty(); }
                    @Override public Optional<String> getDescription() { return Optional.empty(); }
                    @Override public com.google.common.collect.ImmutableList<IConceptDefinitionComponentAccessor> getConcept() { return com.google.common.collect.ImmutableList.of(); }
                };
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /**
     * Utility that creates an {@link AccessorProvider} but replaces its private
     * {@code cacheSupplier} with a supplier that returns our {@link StubAccessorCache}.
     * The replacement is performed via reflection.
     */
    private static AccessorProvider createProvider(IContextProvider ctx, IPackageRegistry registry) throws Exception {
        AccessorProvider provider = new AccessorProvider(ctx, registry);

        // Replace the final field 'cacheSupplier' with a supplier that returns StubAccessorCache.
        java.lang.reflect.Field field = AccessorProvider.class.getDeclaredField("cacheSupplier");
        field.setAccessible(true);

        // Remove final modifier (required for Java 8+)
        java.lang.reflect.Field modifiersField = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        // Set the new supplier
        com.google.common.base.Supplier<IAccessorCache> stubSupplier = () -> new StubAccessorCache();
        field.set(provider, stubSupplier);
        return provider;
    }

    /* --------------------------------------------------------------------- *
     * 2.  BASIC FUNCTIONALITY TESTS
     * --------------------------------------------------------------------- */

    @Test
    public void testProvideStructureDefinitionAccessor_success_R4() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        IPackageRegistry registry = new StubPackageRegistry(); // not used for the direct‑resource overload
        AccessorProvider provider = createProvider(ctx, registry);
        StructureDefinition sd = new StructureDefinition(); // valid R4 type

        // Act
        IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(sd);

        // Assert
        assertNotNull("Accessor must not be null for correct R4 StructureDefinition", accessor);
    }

    @Test
    public void testProvideValueSetAccessor_success_R4() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        IPackageRegistry registry = new StubPackageRegistry();
        AccessorProvider provider = createProvider(ctx, registry);
        ValueSet vs = new ValueSet(); // valid R4 type

        // Act
        IValueSetAccessor accessor = provider.provideValueSetAccessor(vs);

        // Assert
        assertNotNull(accessor);
    }

    @Test
    public void testProvideCodeSystemAccessor_success_R4() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        IPackageRegistry registry = new StubPackageRegistry();
        AccessorProvider provider = createProvider(ctx, registry);
        CodeSystem cs = new CodeSystem(); // valid R4 type

        // Act
        ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(cs);

        // Assert
        assertNotNull(accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessor_viaUri_success() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        StubPackageRegistry registry = new StubPackageRegistry();
        StructureDefinition sd = new StructureDefinition();
        URI uri = new URI("urn:test:sd");
        registry.add(uri, sd);
        AccessorProvider provider = createProvider(ctx, registry);

        // Act
        IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(uri);

        // Assert
        assertNotNull(accessor);
    }

    /* --------------------------------------------------------------------- *
     * 3.  EDGE CASES & EXCEPTION SCENARIOS IDENTIFIED
     * --------------------------------------------------------------------- *
     *
     * a) Wrong Java type for the configured FHIR version → IllegalArgumentException.
     * b) No FHIR version configured (Optional.empty()) → NoSuchElementException from orElseThrow().
     * c) Unsupported FHIR version (future enum value) → UnsupportedFHIRVersionException.
     * d) resolveResource: URI not present → UnresolvableURIException.
     * e) resolveResource: AmbiguousResourceURIException → UnresolvableURIException (wrapped).
     */

    /* --------------------------------------------------------------------- *
     * 4.  SPECIFIC TESTS FOR EDGE CASES
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testProvideStructureDefinitionAccessor_wrongType() throws Exception {
        // Arrange: correct version R4 but supply a ValueSet (wrong type)
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        AccessorProvider provider = createProvider(ctx, new StubPackageRegistry());
        ValueSet vs = new ValueSet();

        // Act
        provider.provideStructureDefinitionAccessor(vs);
        // Expect IllegalArgumentException
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void testProvideValueSetAccessor_noVersionConfigured() throws Exception {
        // Arrange: context returns empty Optional
        IContextProvider ctx = new StubContextProvider(null);
        AccessorProvider provider = createProvider(ctx, new StubPackageRegistry());
        ValueSet vs = new ValueSet();

        // Act
        provider.provideValueSetAccessor(vs);
        // Expect NoSuchElementException from orElseThrow()
    }

    @Test
    public void testProvideStructureDefinitionAccessor_unsupportedVersion() throws Exception {
        // Simulate an unknown enum constant by creating a subclass of the enum is impossible.
        // Instead we test the default branch by mocking a context that returns a version
        // that is present but we force the provider to hit the default case via reflection.
        // We'll achieve this by temporarily setting the internal cacheSupplier to a supplier
        // that throws UnsupportedFHIRVersionException when accessed.

        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        AccessorProvider provider = new AccessorProvider(ctx, new StubPackageRegistry());

        // Replace the cacheSupplier with one that throws UnsupportedFHIRVersionException
        java.lang.reflect.Field field = AccessorProvider.class.getDeclaredField("cacheSupplier");
        field.setAccessible(true);
        java.lang.reflect.Field modifiersField = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        com.google.common.base.Supplier<IAccessorCache> explodingSupplier = () -> {
            throw new UnsupportedFHIRVersionException(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        };
        field.set(provider, explodingSupplier);

        StructureDefinition sd = new StructureDefinition();

        // Act / Assert
        try {
            provider.provideStructureDefinitionAccessor(sd);
            fail("Expected UnsupportedFHIRVersionException to be thrown");
        } catch (UnsupportedFHIRVersionException ex) {
            assertThat(ex.getMessage(), containsString("R4"));
        }
    }

    @Test(expected = UnresolvableURIException.class)
    public void testProvideStructureDefinitionAccessor_uriNotFound() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        StubPackageRegistry registry = new StubPackageRegistry(); // no mapping added
        AccessorProvider provider = createProvider(ctx, registry);
        URI uri = new URI("urn:nonexistent");

        // Act
        provider.provideStructureDefinitionAccessor(uri);
        // Expect UnresolvableURIException
    }

    @Test
    public void testProvideStructureDefinitionAccessor_uriAmbiguous() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        StubPackageRegistry registry = new StubPackageRegistry();
        registry.setThrowAmbiguous(true); // force AmbiguousResourceURIException
        AccessorProvider provider = createProvider(ctx, registry);
        URI uri = new URI("urn:ambiguous");

        // Act / Assert
        try {
            provider.provideStructureDefinitionAccessor(uri);
            fail("Expected UnresolvableURIException due to ambiguous URI");
        } catch (UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("not unique"));
            assertThat(e.getCause(), instanceOf(AmbiguousResourceURIException.class));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testProvideCodeSystemAccessor_wrongType() throws Exception {
        // Arrange: version R4, but supply a StructureDefinition (wrong type)
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        AccessorProvider provider = createProvider(ctx, new StubPackageRegistry());
        StructureDefinition sd = new StructureDefinition();

        // Act
        provider.provideCodeSystemAccessor(sd);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testProvideValueSetAccessor_wrongType() throws Exception {
        // Arrange: version R4, but supply a CodeSystem (wrong type)
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        AccessorProvider provider = createProvider(ctx, new StubPackageRegistry());
        CodeSystem cs = new CodeSystem();

        // Act
        provider.provideValueSetAccessor(cs);
    }

    @Test
    public void testProvideCodeSystemAccessor_uriSuccess() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        StubPackageRegistry registry = new StubPackageRegistry();
        CodeSystem cs = new CodeSystem();
        URI uri = new URI("urn:test:cs");
        registry.add(uri, cs);
        AccessorProvider provider = createProvider(ctx, registry);

        // Act
        ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(uri);

        // Assert
        assertNotNull(accessor);
    }

    @Test
    public void testProvideValueSetAccessor_uriSuccess() throws Exception {
        // Arrange
        IContextProvider ctx = new StubContextProvider(org.hl7.fhir.instance.model.api.FhirVersionEnum.R4);
        StubPackageRegistry registry = new StubPackageRegistry();
        ValueSet vs = new ValueSet();
        URI uri = new URI("urn:test:vs");
        registry.add(uri, vs);
        AccessorProvider provider = createProvider(ctx, registry);

        // Act
        IValueSetAccessor accessor = provider.provideValueSetAccessor(uri);

        // Assert
        assertNotNull(accessor);
    }
}
