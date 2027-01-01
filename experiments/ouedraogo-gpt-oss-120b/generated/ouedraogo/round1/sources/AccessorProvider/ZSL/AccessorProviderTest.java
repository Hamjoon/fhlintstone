package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorProviderTest {

    private StubContextProvider contextProvider;
    private StubPackageRegistry packageRegistry;
    private AccessorProvider accessorProvider;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        contextProvider = new StubContextProvider();
        packageRegistry = new StubPackageRegistry();
        accessorProvider = new AccessorProvider(contextProvider, packageRegistry);
    }

    /* -------------------------------------------------------
     *  StructureDefinition accessor tests
     * -----------------------------------------------------*/

    @Test
    public void provideStructureDefinitionAccessor_R4_success() {
        contextProvider.setVersion(FhirVersionEnum.R4);
        org.hl7.fhir.r4.model.StructureDefinition sd = new org.hl7.fhir.r4.model.StructureDefinition();
        IStructureDefinitionAccessor accessor = accessorProvider.provideStructureDefinitionAccessor(sd);
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(IStructureDefinitionAccessor.class));
        assertEquals("R4", ((DummyStructureDefinitionAccessor) accessor).origin);
    }

    @Test
    public void provideStructureDefinitionAccessor_R4_wrongType() {
        contextProvider.setVersion(FhirVersionEnum.R4);
        org.hl7.fhir.r4.model.ValueSet vs = new org.hl7.fhir.r4.model.ValueSet();
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Expected type org.hl7.fhir.r4.model.StructureDefinition");
        accessorProvider.provideStructureDefinitionAccessor(vs);
    }

    @Test
    public void provideStructureDefinitionAccessor_R4B_success() {
        contextProvider.setVersion(FhirVersionEnum.R4B);
        org.hl7.fhir.r4b.model.StructureDefinition sd = new org.hl7.fhir.r4b.model.StructureDefinition();
        IStructureDefinitionAccessor accessor = accessorProvider.provideStructureDefinitionAccessor(sd);
        assertNotNull(accessor);
        assertEquals("R4B", ((DummyStructureDefinitionAccessor) accessor).origin);
    }

    @Test
    public void provideStructureDefinitionAccessor_R5_success() {
        contextProvider.setVersion(FhirVersionEnum.R5);
        org.hl7.fhir.r5.model.StructureDefinition sd = new org.hl7.fhir.r5.model.StructureDefinition();
        IStructureDefinitionAccessor accessor = accessorProvider.provideStructureDefinitionAccessor(sd);
        assertNotNull(accessor);
        assertEquals("R5", ((DummyStructureDefinitionAccessor) accessor).origin);
    }

    @Test
    public void provideStructureDefinitionAccessor_URI_success() throws Exception {
        contextProvider.setVersion(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:sd");
        org.hl7.fhir.r4.model.StructureDefinition sd = new org.hl7.fhir.r4.model.StructureDefinition();
        packageRegistry.register(uri, sd);

        IStructureDefinitionAccessor accessor = accessorProvider.provideStructureDefinitionAccessor(uri);
        assertNotNull(accessor);
        assertEquals("R4", ((DummyStructureDefinitionAccessor) accessor).origin);
    }

    @Test
    public void provideStructureDefinitionAccessor_URI_notFound() throws Exception {
        contextProvider.setVersion(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:missing");
        thrown.expect(UnresolvableURIException.class);
        thrown.expectMessage("Resource URI urn:test:missing cannot be resolved");
        accessorProvider.provideStructureDefinitionAccessor(uri);
    }

    @Test
    public void provideStructureDefinitionAccessor_URI_ambiguous() throws Exception {
        contextProvider.setVersion(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:ambiguous");
        packageRegistry.registerAmbiguous(uri);
        thrown.expect(UnresolvableURIException.class);
        thrown.expectMessage("Resource URI urn:test:ambiguous is not unique");
        accessorProvider.provideStructureDefinitionAccessor(uri);
    }

    /* -------------------------------------------------------
     *  ValueSet accessor tests
     * -----------------------------------------------------*/

    @Test
    public void provideValueSetAccessor_R4_success() {
        contextProvider.setVersion(FhirVersionEnum.R4);
        org.hl7.fhir.r4.model.ValueSet vs = new org.hl7.fhir.r4.model.ValueSet();
        IValueSetAccessor accessor = accessorProvider.provideValueSetAccessor(vs);
        assertNotNull(accessor);
        assertEquals("R4", ((DummyValueSetAccessor) accessor).origin);
    }

    @Test
    public void provideValueSetAccessor_R4_wrongType() {
        contextProvider.setVersion(FhirVersionEnum.R4);
        org.hl7.fhir.r4.model.StructureDefinition sd = new org.hl7.fhir.r4.model.StructureDefinition();
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Expected type org.hl7.fhir.r4.model.ValueSet");
        accessorProvider.provideValueSetAccessor(sd);
    }

    @Test
    public void provideValueSetAccessor_URI_success() throws Exception {
        contextProvider.setVersion(FhirVersionEnum.R4B);
        URI uri = new URI("urn:test:vs");
        org.hl7.fhir.r4b.model.ValueSet vs = new org.hl7.fhir.r4b.model.ValueSet();
        packageRegistry.register(uri, vs);

        IValueSetAccessor accessor = accessorProvider.provideValueSetAccessor(uri);
        assertNotNull(accessor);
        assertEquals("R4B", ((DummyValueSetAccessor) accessor).origin);
    }

    /* -------------------------------------------------------
     *  CodeSystem accessor tests
     * -----------------------------------------------------*/

    @Test
    public void provideCodeSystemAccessor_R5_success() {
        contextProvider.setVersion(FhirVersionEnum.R5);
        org.hl7.fhir.r5.model.CodeSystem cs = new org.hl7.fhir.r5.model.CodeSystem();
        ICodeSystemAccessor accessor = accessorProvider.provideCodeSystemAccessor(cs);
        assertNotNull(accessor);
        assertEquals("R5", ((DummyCodeSystemAccessor) accessor).origin);
    }

    @Test
    public void provideCodeSystemAccessor_R5_wrongType() {
        contextProvider.setVersion(FhirVersionEnum.R5);
        org.hl7.fhir.r5.model.ValueSet vs = new org.hl7.fhir.r5.model.ValueSet();
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Expected org.hl7.fhir.r5.model.CodeSystem");
        accessorProvider.provideCodeSystemAccessor(vs);
    }

    @Test
    public void provideCodeSystemAccessor_URI_success() throws Exception {
        contextProvider.setVersion(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:cs");
        org.hl7.fhir.r4.model.CodeSystem cs = new org.hl7.fhir.r4.model.CodeSystem();
        packageRegistry.register(uri, cs);

        ICodeSystemAccessor accessor = accessorProvider.provideCodeSystemAccessor(uri);
        assertNotNull(accessor);
        assertEquals("R4", ((DummyCodeSystemAccessor) accessor).origin);
    }

    /* -------------------------------------------------------
     *  Helper stub implementations
     * -----------------------------------------------------*/

    /** Minimal stub for FhirVersionEnum */
    enum FhirVersionEnum {
        R4, R4B, R5
    }

    /** Minimal stub for IBaseResource */
    interface IBaseResource {}

    /** Stub ContextProvider that returns a configurable version */
    static class StubContextProvider implements IContextProvider {
        private FhirVersionEnum version = FhirVersionEnum.R4;

        void setVersion(FhirVersionEnum version) {
            this.version = version;
        }

        @Override
        public java.util.Optional<FhirVersionEnum> getFhirVersion() {
            return java.util.Optional.ofNullable(version);
        }

        // Unused methods – provide trivial implementations
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {}
        @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() { return null; }
        @Override public java.util.Optional<Object> getElementDefinition(String theElementName) { return java.util.Optional.empty(); }
        @Override public java.util.Optional<Object> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) { return java.util.Optional.empty(); }
        @Override public java.util.Optional<Object> getResourceDefinition(String theResourceName) { return java.util.Optional.empty(); }
        @Override public java.util.Optional<Object> getResourceDefinition(org.hl7.fhir.instance.model.api.IBaseResource theResource) { return java.util.Optional.empty(); }
    }

    /** Stub PackageRegistry that can be pre‑populated with resources */
    static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> map = new HashMap<>();
        private final Map<URI, Boolean> ambiguous = new HashMap<>();

        void register(URI uri, IBaseResource resource) {
            map.put(uri, resource);
        }

        void registerAmbiguous(URI uri) {
            ambiguous.put(uri, true);
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (ambiguous.containsKey(resourceURI)) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return Optional.ofNullable(map.get(resourceURI));
        }

        // Unused methods – trivial stubs
        @Override public void clear() {}
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override public Optional<IBaseResource> getUniqueResource(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /* -------------------------------------------------------
     *  Dummy AccessorCache implementations
     * -----------------------------------------------------*/

    public static class AccessorCacheR4 implements IAccessorCache {
        @Override public IAccessor getAccessor(Object modelObject) { return null; }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionAccessor.class) {
                return (T) new DummyStructureDefinitionAccessor("R4");
            }
            if (accessorType == IValueSetAccessor.class) {
                return (T) new DummyValueSetAccessor("R4");
            }
            if (accessorType == ICodeSystemAccessor.class) {
                return (T) new DummyCodeSystemAccessor("R4");
            }
            throw new IllegalArgumentException("Unsupported accessor type");
        }
    }

    public static class AccessorCacheR4B implements IAccessorCache {
        @Override public IAccessor getAccessor(Object modelObject) { return null; }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionAccessor.class) {
                return (T) new DummyStructureDefinitionAccessor("R4B");
            }
            if (accessorType == IValueSetAccessor.class) {
                return (T) new DummyValueSetAccessor("R4B");
            }
            if (accessorType == ICodeSystemAccessor.class) {
                return (T) new DummyCodeSystemAccessor("R4B");
            }
            throw new IllegalArgumentException("Unsupported accessor type");
        }
    }

    public static class AccessorCacheR5 implements IAccessorCache {
        @Override public IAccessor getAccessor(Object modelObject) { return null; }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionAccessor.class) {
                return (T) new DummyStructureDefinitionAccessor("R5");
            }
            if (accessorType == IValueSetAccessor.class) {
                return (T) new DummyValueSetAccessor("R5");
            }
            if (accessorType == ICodeSystemAccessor.class) {
                return (T) new DummyCodeSystemAccessor("R5");
            }
            throw new IllegalArgumentException("Unsupported accessor type");
        }
    }

    /* -------------------------------------------------------
     *  Dummy accessor implementations
     * -----------------------------------------------------*/

    static class DummyStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        final String origin;
        DummyStructureDefinitionAccessor(String origin) { this.origin = origin; }

        // Minimal stub implementations – not used in tests
        @Override public java.util.Optional<String> getName() { return Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return Optional.empty(); }
        @Override public java.util.Optional<String> getType() { return Optional.empty(); }
        @Override public java.util.Optional<String> getBaseDefinition() { return Optional.empty(); }
        @Override public java.util.Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
        @Override public java.util.Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getExtensions() { return null; }
        @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getModifierExtensions() { return null; }
    }

    static class DummyValueSetAccessor implements IValueSetAccessor {
        final String origin;
        DummyValueSetAccessor(String origin) { this.origin = origin; }

        @Override public java.util.Optional<String> getName() { return Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return Optional.empty(); }
        @Override public java.util.Optional<IValueSetComposeComponentAccessor> getCompose() { return Optional.empty(); }
    }

    static class DummyCodeSystemAccessor implements ICodeSystemAccessor {
        final String origin;
        DummyCodeSystemAccessor(String origin) { this.origin = origin; }

        @Override public java.util.Optional<String> getName() { return Optional.empty(); }
        @Override public java.util.Optional<String> getUrl() { return Optional.empty(); }
        @Override public java.util.Optional<String> getDescription() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IConceptDefinitionComponentAccessor> getConcept() { return null; }
    }
}

/* -------------------------------------------------------
 *  Minimal stub model classes to satisfy instanceof checks
 * -----------------------------------------------------*/

package org.hl7.fhir.r4.model;
import de.fhlintstone.accessors.AccessorProviderTest.IBaseResource;

public class StructureDefinition implements IBaseResource {}
public class ValueSet implements IBaseResource {}
public class CodeSystem implements IBaseResource {}

package org.hl7.fhir.r4b.model;
import de.fhlintstone.accessors.AccessorProviderTest.IBaseResource;

public class StructureDefinition implements IBaseResource {}
public class ValueSet implements IBaseResource {}
public class CodeSystem implements IBaseResource {}

package org.hl7.fhir.r5.model;
import de.fhlintstone.accessors.AccessorProviderTest.IBaseResource;

public class StructureDefinition implements IBaseResource {}
public class ValueSet implements IBaseResource {}
public class CodeSystem implements IBaseResource {}

