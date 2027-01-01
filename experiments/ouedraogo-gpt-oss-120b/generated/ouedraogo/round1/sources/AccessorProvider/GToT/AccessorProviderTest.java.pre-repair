package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import ca.uhn.fhir.context.FhirVersionEnum;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URI;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AccessorProviderTest {

    /* --------------------------------------------------------------------- *
     *  Stubs used throughout the test suite
     * --------------------------------------------------------------------- */

    /** Minimal IContextProvider that returns a configurable FHIR version. */
    private static class StubContextProvider implements IContextProvider {
        private FhirVersionEnum version;

        StubContextProvider(FhirVersionEnum version) {
            this.version = version;
        }

        @Override public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.ofNullable(version);
        }

        // The remaining methods are not used by AccessorProvider – they can stay unimplemented.
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public de.fhir.parser.IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(org.hl7.fhir.instance.model.api.IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    /** Minimal IPackageRegistry that can be configured to return a resource or throw. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private Optional<org.hl7.fhir.instance.model.api.IBaseResource> resourceToReturn = Optional.empty();
        private boolean throwAmbiguous = false;

        void setResource(Optional<org.hl7.fhir.instance.model.api.IBaseResource> resource) {
            this.resourceToReturn = resource;
        }

        void setThrowAmbiguous(boolean flag) {
            this.throwAmbiguous = flag;
        }

        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.IBaseResource> getUniqueResource(java.net.URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return resourceToReturn;
        }

        // The remaining methods are not needed for the tests.
        @Override public void clear() { }
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(java.net.URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<org.hl7.fhir.instance.model.api.IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, java.net.URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(java.net.URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<org.hl7.fhir.instance.model.api.IBaseResource> getUniqueResource(de.fhlintstone.packages.FhirResourceType resourceType, java.net.URI resourceURI) throws AmbiguousResourceURIException { throw new UnsupportedOperationException(); }
    }

    /** Stub IAccessorCache that always returns the supplied dummy accessor. */
    private static class StubAccessorCache implements IAccessorCache {
        private final IAccessor accessor;

        StubAccessorCache(IAccessor accessor) {
            this.accessor = accessor;
        }

        @Override public IAccessor getAccessor(Object modelObject) {
            return accessor;
        }

        @SuppressWarnings("unchecked")
        @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.isInstance(accessor)) {
                return (T) accessor;
            }
            throw new IllegalArgumentException("Unsupported accessor type");
        }
    }

    /** Dummy accessor implementations – they merely identify themselves. */
    private static class DummyStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        @Override public java.util.Optional<String> getName() { return Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return Optional.empty(); }
        @Override public java.util.Optional<String> getType() { return Optional.empty(); }
        @Override public java.util.Optional<String> getBaseDefinition() { return Optional.empty(); }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getExtensions() { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getModifierExtensions() { return com.google.common.collect.ImmutableList.of(); }
    }

    private static class DummyValueSetAccessor implements IValueSetAccessor {
        @Override public java.util.Optional<String> getName() { return Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return Optional.empty(); }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor> getCompose() { return Optional.empty(); }
    }

    private static class DummyCodeSystemAccessor implements ICodeSystemAccessor {
        @Override public java.util.Optional<String> getName() { return Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor> getConcept() { return com.google.common.collect.ImmutableList.of(); }
    }

    /* --------------------------------------------------------------------- *
     *  Test fixtures
     * --------------------------------------------------------------------- */

    private StubContextProvider contextProvider;
    private StubPackageRegistry packageRegistry;
    private AccessorProvider accessorProvider;

    @Before
    public void setUp() throws Exception {
        contextProvider = new StubContextProvider(FhirVersionEnum.R4);
        packageRegistry = new StubPackageRegistry();
        accessorProvider = new AccessorProvider(contextProvider, packageRegistry);

        // Replace the private cacheSupplier with one that returns our stub cache.
        Field cacheSupplierField = AccessorProvider.class.getDeclaredField("cacheSupplier");
        cacheSupplierField.setAccessible(true);
        // We'll set it to a Supplier that returns a StubAccessorCache containing a dummy accessor.
        // The concrete accessor type will be injected per test (see helper method injectCache).
        cacheSupplierField.set(accessorProvider, (Supplier<IAccessorCache>) () -> {
            throw new IllegalStateException("Cache not injected for this test");
        });
    }

    /** Helper that injects a specific dummy accessor into the private cacheSupplier. */
    private void injectCache(IAccessor dummyAccessor) throws Exception {
        Field cacheSupplierField = AccessorProvider.class.getDeclaredField("cacheSupplier");
        cacheSupplierField.setAccessible(true);
        Supplier<IAccessorCache> supplier = () -> new StubAccessorCache(dummyAccessor);
        cacheSupplierField.set(accessorProvider, supplier);
    }

    /* --------------------------------------------------------------------- *
     *  Happy‑path tests
     * --------------------------------------------------------------------- */

    @Test
    public void provideStructureDefinitionAccessor_withValidResource_returnsAccessor() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        DummyStructureDefinitionAccessor dummy = new DummyStructureDefinitionAccessor();
        injectCache(dummy);

        IStructureDefinitionAccessor result = accessorProvider.provideStructureDefinitionAccessor(sd);
        assertSame("Returned accessor should be the dummy one", dummy, result);
    }

    @Test
    public void provideStructureDefinitionAccessor_withValidUri_returnsAccessor() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        URI uri = new URI("urn:test:sd");
        packageRegistry.setResource(Optional.of(sd));

        DummyStructureDefinitionAccessor dummy = new DummyStructureDefinitionAccessor();
        injectCache(dummy);

        IStructureDefinitionAccessor result = accessorProvider.provideStructureDefinitionAccessor(uri);
        assertSame(dummy, result);
    }

    @Test
    public void provideValueSetAccessor_withValidResource_returnsAccessor() throws Exception {
        ValueSet vs = new ValueSet();
        DummyValueSetAccessor dummy = new DummyValueSetAccessor();
        injectCache(dummy);

        IValueSetAccessor result = accessorProvider.provideValueSetAccessor(vs);
        assertSame(dummy, result);
    }

    @Test
    public void provideValueSetAccessor_withValidUri_returnsAccessor() throws Exception {
        ValueSet vs = new ValueSet();
        URI uri = new URI("urn:test:vs");
        packageRegistry.setResource(Optional.of(vs));

        DummyValueSetAccessor dummy = new DummyValueSetAccessor();
        injectCache(dummy);

        IValueSetAccessor result = accessorProvider.provideValueSetAccessor(uri);
        assertSame(dummy, result);
    }

    @Test
    public void provideCodeSystemAccessor_withValidResource_returnsAccessor() throws Exception {
        CodeSystem cs = new CodeSystem();
        DummyCodeSystemAccessor dummy = new DummyCodeSystemAccessor();
        injectCache(dummy);

        ICodeSystemAccessor result = accessorProvider.provideCodeSystemAccessor(cs);
        assertSame(dummy, result);
    }

    @Test
    public void provideCodeSystemAccessor_withValidUri_returnsAccessor() throws Exception {
        CodeSystem cs = new CodeSystem();
        URI uri = new URI("urn:test:cs");
        packageRegistry.setResource(Optional.of(cs));

        DummyCodeSystemAccessor dummy = new DummyCodeSystemAccessor();
        injectCache(dummy);

        ICodeSystemAccessor result = accessorProvider.provideCodeSystemAccessor(uri);
        assertSame(dummy, result);
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / exception tests
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void provideStructureDefinitionAccessor_wrongType_throwsException() throws Exception {
        // Pass a ValueSet where a StructureDefinition is expected.
        ValueSet wrong = new ValueSet();
        accessorProvider.provideStructureDefinitionAccessor(wrong);
    }

    @Test(expected = IllegalArgumentException.class)
    public void provideValueSetAccessor_wrongType_throwsException() throws Exception {
        // Pass a CodeSystem where a ValueSet is expected.
        CodeSystem wrong = new CodeSystem();
        accessorProvider.provideValueSetAccessor(wrong);
    }

    @Test(expected = IllegalArgumentException.class)
    public void provideCodeSystemAccessor_wrongType_throwsException() throws Exception {
        // Pass a StructureDefinition where a CodeSystem is expected.
        StructureDefinition wrong = new StructureDefinition();
        accessorProvider.provideCodeSystemAccessor(wrong);
    }

    @Test(expected = UnresolvableURIException.class)
    public void provideStructureDefinitionAccessor_unresolvableUri_throwsException() throws Exception {
        URI uri = new URI("urn:unknown");
        packageRegistry.setResource(Optional.empty()); // simulate not found
        accessorProvider.provideStructureDefinitionAccessor(uri);
    }

    @Test(expected = UnresolvableURIException.class)
    public void provideStructureDefinitionAccessor_ambiguousUri_throwsException() throws Exception {
        URI uri = new URI("urn:ambiguous");
        packageRegistry.setThrowAmbiguous(true);
        accessorProvider.provideStructureDefinitionAccessor(uri);
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void provideStructureDefinitionAccessor_missingFhirVersion_throwsException() throws Exception {
        // Context provider returns empty → .orElseThrow() triggers NoSuchElementException
        StubContextProvider emptyContext = new StubContextProvider(null);
        AccessorProvider provider = new AccessorProvider(emptyContext, packageRegistry);
        StructureDefinition sd = new StructureDefinition();
        provider.provideStructureDefinitionAccessor(sd);
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks (repeat for the other overloads)
     * --------------------------------------------------------------------- */

    @Test(expected = UnresolvableURIException.class)
    public void provideValueSetAccessor_unresolvableUri_throwsException() throws Exception {
        URI uri = new URI("urn:vs:missing");
        packageRegistry.setResource(Optional.empty());
        accessorProvider.provideValueSetAccessor(uri);
    }

    @Test(expected = UnresolvableURIException.class)
    public void provideCodeSystemAccessor_unresolvableUri_throwsException() throws Exception {
        URI uri = new URI("urn:cs:missing");
        packageRegistry.setResource(Optional.empty());
        accessorProvider.provideCodeSystemAccessor(uri);
    }
}
