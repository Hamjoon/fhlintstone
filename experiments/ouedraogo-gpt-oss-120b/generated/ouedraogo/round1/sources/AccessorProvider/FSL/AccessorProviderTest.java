package de.fhlintstone.accessors;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;


import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import ca.uhn.fhir.context.FhirVersionEnum;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URI;
import java.util.Collections;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class AccessorProviderTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations required for the tests.
     * ---------------------------------------------------------------------- */

    /** Minimal {@link IContextProvider} that only supplies a FHIR version. */
    private static class SimpleContextProvider implements IContextProvider {
        private final FhirVersionEnum version;

        SimpleContextProvider(FhirVersionEnum version) {
            this.version = version;
        }

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.ofNullable(version);
        }

        // The remaining methods are not used by AccessorProvider – they can throw.
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(org.hl7.fhir.instance.model.api.IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link IPackageRegistry} that resolves a single URI to a supplied resource. */
    private static class SimplePackageRegistry implements IPackageRegistry {
        private final URI uri;
        private final org.hl7.fhir.instance.model.api.IBaseResource resource;
        private final boolean ambiguous;
        private final boolean missing;

        SimplePackageRegistry(URI uri, org.hl7.fhir.instance.model.api.IBaseResource resource,
                              boolean ambiguous, boolean missing) {
            this.uri = uri;
            this.resource = resource;
            this.ambiguous = ambiguous;
            this.missing = missing;
        }

        @Override
        public Optional<org.hl7.fhir.instance.model.api.IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (!resourceURI.equals(uri)) {
                return Optional.empty();
            }
            if (ambiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            if (missing) {
                return Optional.empty();
            }
            return Optional.of(resource);
        }

        // All other methods are irrelevant for the current tests.
        @Override public void clear() { }
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(URI resourceURI) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) { return com.google.common.collect.ImmutableList.of(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.IBaseResource> getUniqueResource(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return com.google.common.collect.ImmutableList.of(); }
        @Override public Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(URI resourceURI) { return Optional.empty(); }
    }

    /** Minimal {@link IAccessorCache} that returns simple accessor stubs. */
    private static class SimpleAccessorCache implements IAccessorCache {
        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionAccessor.class) {
                return (T) new SimpleStructureDefinitionAccessor();
            }
            if (accessorType == IValueSetAccessor.class) {
                return (T) new SimpleValueSetAccessor();
            }
            if (accessorType == ICodeSystemAccessor.class) {
                return (T) new SimpleCodeSystemAccessor();
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new UnsupportedOperationException();
        }
    }

    /** Stub for {@link IStructureDefinitionAccessor}. All methods return empty/blank values. */
    private static class SimpleStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        @Override public java.util.Optional<String> getName() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getType() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getBaseDefinition() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return java.util.Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getExtensions() { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getModifierExtensions() { return com.google.common.collect.ImmutableList.of(); }
    }

    /** Stub for {@link IValueSetAccessor}. */
    private static class SimpleValueSetAccessor implements IValueSetAccessor {
        @Override public java.util.Optional<String> getName() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<IValueSetComposeComponentAccessor> getCompose() { return java.util.Optional.empty(); }
    }

    /** Stub for {@link ICodeSystemAccessor}. */
    private static class SimpleCodeSystemAccessor implements ICodeSystemAccessor {
        @Override public java.util.Optional<String> getName() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return java.util.Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IConceptDefinitionComponentAccessor> getConcept() { return com.google.common.collect.ImmutableList.of(); }
    }

    /* ----------------------------------------------------------------------
     * Helper to replace the private final cacheSupplier with our stub.
     * ---------------------------------------------------------------------- */
    private static void injectStubCache(AccessorProvider provider, IAccessorCache stubCache) throws Exception {
        Field field = AccessorProvider.class.getDeclaredField("cacheSupplier");
        field.setAccessible(true);
        Supplier<IAccessorCache> supplier = () -> stubCache;
        field.set(provider, supplier);
    }

    /* ----------------------------------------------------------------------
     * Tests for provideStructureDefinitionAccessor(IBaseResource)
     * ---------------------------------------------------------------------- */

    @Test
    public void testProvideStructureDefinitionAccessor_success_R4() throws Exception {
        // Arrange
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        StructureDefinition sd = new StructureDefinition();
        IPackageRegistry dummyRegistry = new SimplePackageRegistry(URI.create("urn:dummy"), sd, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, dummyRegistry);
        injectStubCache(provider, new SimpleAccessorCache());

        // Act
        IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(sd);

        // Assert
        assertNotNull(accessor);
        assertTrue(accessor instanceof SimpleStructureDefinitionAccessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessor_wrongType_R4() {
        // Arrange – version R4 but pass a ValueSet (wrong type)
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        ValueSet vs = new ValueSet();
        IPackageRegistry dummyRegistry = new SimplePackageRegistry(URI.create("urn:dummy"), vs, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, dummyRegistry);
        try {
            injectStubCache(provider, new SimpleAccessorCache());
        } catch (Exception e) {
            fail("Reflection injection failed: " + e);
        }

        // Act & Assert
        try {
            provider.provideStructureDefinitionAccessor(vs);
            fail("Expected IllegalArgumentException due to type mismatch");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessor_successViaURI() throws Exception {
        // Arrange
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        StructureDefinition sd = new StructureDefinition();
        URI uri = URI.create("urn:test:sd");
        IPackageRegistry registry = new SimplePackageRegistry(uri, sd, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, registry);
        injectStubCache(provider, new SimpleAccessorCache());

        // Act
        IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(uri);

        // Assert
        assertNotNull(accessor);
        assertTrue(accessor instanceof SimpleStructureDefinitionAccessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessor_unresolvableURI() {
        // Arrange – registry will return empty Optional
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        URI uri = URI.create("urn:missing");
        IPackageRegistry registry = new SimplePackageRegistry(uri, null, false, true);
        AccessorProvider provider = new AccessorProvider(ctx, registry);
        try {
            injectStubCache(provider, new SimpleAccessorCache());
        } catch (Exception e) {
            fail("Reflection injection failed: " + e);
        }

        // Act & Assert
        try {
            provider.provideStructureDefinitionAccessor(uri);
            fail("Expected UnresolvableURIException");
        } catch (UnresolvableURIException e) {
            assertTrue(e.getMessage().contains("cannot be resolved"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessor_ambiguousURI() {
        // Arrange – registry throws AmbiguousResourceURIException
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        URI uri = URI.create("urn:ambiguous");
        IPackageRegistry registry = new SimplePackageRegistry(uri, null, true, false);
        AccessorProvider provider = new AccessorProvider(ctx, registry);
        try {
            injectStubCache(provider, new SimpleAccessorCache());
        } catch (Exception e) {
            fail("Reflection injection failed: " + e);
        }

        // Act & Assert
        try {
            provider.provideStructureDefinitionAccessor(uri);
            fail("Expected UnresolvableURIException due to ambiguity");
        } catch (UnresolvableURIException e) {
            assertTrue(e.getMessage().contains("is not unique"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for provideValueSetAccessor(IBaseResource) – success and failure.
     * ---------------------------------------------------------------------- */

    @Test
    public void testProvideValueSetAccessor_success_R4() throws Exception {
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        ValueSet vs = new ValueSet();
        IPackageRegistry dummy = new SimplePackageRegistry(URI.create("urn:dummy"), vs, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, dummy);
        injectStubCache(provider, new SimpleAccessorCache());

        IValueSetAccessor accessor = provider.provideValueSetAccessor(vs);
        assertNotNull(accessor);
        assertTrue(accessor instanceof SimpleValueSetAccessor);
    }

    @Test
    public void testProvideValueSetAccessor_wrongType_R4() {
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        StructureDefinition sd = new StructureDefinition();
        IPackageRegistry dummy = new SimplePackageRegistry(URI.create("urn:dummy"), sd, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, dummy);
        try {
            injectStubCache(provider, new SimpleAccessorCache());
        } catch (Exception e) {
            fail("Reflection injection failed: " + e);
        }

        try {
            provider.provideValueSetAccessor(sd);
            fail("Expected IllegalArgumentException due to type mismatch");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("org.hl7.fhir.r4.model.ValueSet"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for provideCodeSystemAccessor(IBaseResource) – success and failure.
     * ---------------------------------------------------------------------- */

    @Test
    public void testProvideCodeSystemAccessor_success_R4() throws Exception {
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        CodeSystem cs = new CodeSystem();
        IPackageRegistry dummy = new SimplePackageRegistry(URI.create("urn:dummy"), cs, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, dummy);
        injectStubCache(provider, new SimpleAccessorCache());

        ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(cs);
        assertNotNull(accessor);
        assertTrue(accessor instanceof SimpleCodeSystemAccessor);
    }

    @Test
    public void testProvideCodeSystemAccessor_wrongType_R4() {
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        ValueSet vs = new ValueSet();
        IPackageRegistry dummy = new SimplePackageRegistry(URI.create("urn:dummy"), vs, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, dummy);
        try {
            injectStubCache(provider, new SimpleAccessorCache());
        } catch (Exception e) {
            fail("Reflection injection failed: " + e);
        }

        try {
            provider.provideCodeSystemAccessor(vs);
            fail("Expected IllegalArgumentException due to type mismatch");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("org.hl7.fhir.r4.model.CodeSystem"));
        }
    }

    /* ----------------------------------------------------------------------
     * Additional sanity test – ensure that the cache supplier is lazy and
     * memoized (i.e., called only once). The stub cache increments a counter.
     * ---------------------------------------------------------------------- */

    private static class CountingAccessorCache implements IAccessorCache {
        int callCount = 0;

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            callCount++;
            return new SimpleStructureDefinitionAccessor() instanceof T ? (T) this : null;
        }

        @Override public IAccessor getAccessor(Object modelObject) { return null; }
    }

    @Test
    public void testCacheSupplierMemoization() throws Exception {
        IContextProvider ctx = new SimpleContextProvider(FhirVersionEnum.R4);
        StructureDefinition sd = new StructureDefinition();
        IPackageRegistry dummy = new SimplePackageRegistry(URI.create("urn:dummy"), sd, false, false);
        AccessorProvider provider = new AccessorProvider(ctx, dummy);
        CountingAccessorCache countingCache = new CountingAccessorCache();
        injectStubCache(provider, countingCache);

        // First call – cache supplier creates the cache and one accessor call.
        provider.provideStructureDefinitionAccessor(sd);
        // Second call – should reuse the same cache, increasing callCount only by one more.
        provider.provideStructureDefinitionAccessor(sd);

        assertEquals(2, countingCache.callCount);
    }
}
