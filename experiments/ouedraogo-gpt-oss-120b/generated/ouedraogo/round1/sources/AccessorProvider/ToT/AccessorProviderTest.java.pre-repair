package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4b.model.CodeSystem as CodeSystemR4B;
import org.hl7.fhir.r4b.model.StructureDefinition as StructureDefinitionR4B;
import org.hl7.fhir.r4b.model.ValueSet as ValueSetR4B;
import org.hl7.fhir.r5.model.CodeSystem as CodeSystemR5;
import org.hl7.fhir.r5.model.StructureDefinition as StructureDefinitionR5;
import org.hl7.fhir.r5.model.ValueSet as ValueSetR5;
import org.hl7.fhir.r4.model.Enumerations.FhirVersionEnum;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class AccessorProviderTest {

    /* -------------------------------------------------------------
     * Simple test doubles for the two required collaborators.
     * ------------------------------------------------------------- */
    private static class SimpleContextProvider implements IContextProvider {
        private final FhirVersionEnum version;

        SimpleContextProvider(FhirVersionEnum version) {
            this.version = version;
        }

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.ofNullable(version);
        }

        // The remaining methods are not used by AccessorProvider;
        // they throw to make any accidental usage obvious.
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    private static class SimplePackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();
        private final Map<URI, Boolean> ambiguous = new HashMap<>();

        /** Register a single resource for a given URI. */
        void register(URI uri, IBaseResource resource) {
            resources.put(uri, resource);
        }

        /** Mark a URI as ambiguous – the next call will throw AmbiguousResourceURIException. */
        void markAmbiguous(URI uri) {
            ambiguous.put(uri, true);
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (Boolean.TRUE.equals(ambiguous.get(resourceURI))) {
                ambiguous.remove(resourceURI); // only the first call throws
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return Optional.ofNullable(resources.get(resourceURI));
        }

        // The remaining methods are not needed for the tests.
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public Optional<IBaseResource> getUniqueResource(de.fhlintstone.packages.FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(URI resourceURI) { throw new UnsupportedOperationException(); }
    }

    private SimplePackageRegistry packageRegistry;
    private AccessorProvider provider;

    @Before
    public void setUp() {
        // each test creates its own provider with the needed version
        packageRegistry = new SimplePackageRegistry();
    }

    /* -------------------------------------------------------------
     * Helper to build the provider for a specific FHIR version.
     * ------------------------------------------------------------- */
    private void buildProvider(FhirVersionEnum version) {
        IContextProvider context = new SimpleContextProvider(version);
        provider = new AccessorProvider(context, packageRegistry);
    }

    /* -------------------------------------------------------------
     *  StructureDefinition tests
     * ------------------------------------------------------------- */
    @Test
    public void provideStructureDefinitionAccessor_R4_success() {
        buildProvider(FhirVersionEnum.R4);
        StructureDefinition sd = new StructureDefinition();
        IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(sd);
        assertNotNull(accessor);
    }

    @Test
    public void provideStructureDefinitionAccessor_R4_wrongType() {
        buildProvider(FhirVersionEnum.R4);
        ValueSet wrong = new ValueSet();
        try {
            provider.provideStructureDefinitionAccessor(wrong);
            fail("Expected IllegalArgumentException for wrong resource type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void provideStructureDefinitionAccessor_URI_resolves() throws Exception {
        buildProvider(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:sd");
        StructureDefinition sd = new StructureDefinition();
        packageRegistry.register(uri, sd);

        IStructureDefinitionAccessor accessor = provider.provideStructureDefinitionAccessor(uri);
        assertNotNull(accessor);
    }

    @Test
    public void provideStructureDefinitionAccessor_URI_unresolvable() throws Exception {
        buildProvider(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:missing");
        try {
            provider.provideStructureDefinitionAccessor(uri);
            fail("Expected UnresolvableURIException");
        } catch (UnresolvableURIException e) {
            assertTrue(e.getMessage().contains(uri.toString()));
        }
    }

    @Test
    public void provideStructureDefinitionAccessor_URI_ambiguous() throws Exception {
        buildProvider(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:ambiguous");
        packageRegistry.markAmbiguous(uri);
        try {
            provider.provideStructureDefinitionAccessor(uri);
            fail("Expected UnresolvableURIException caused by AmbiguousResourceURIException");
        } catch (UnresolvableURIException e) {
            assertTrue(e.getMessage().contains(uri.toString()));
            assertTrue(e.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    /* -------------------------------------------------------------
     *  ValueSet tests
     * ------------------------------------------------------------- */
    @Test
    public void provideValueSetAccessor_R4_success() {
        buildProvider(FhirVersionEnum.R4);
        ValueSet vs = new ValueSet();
        IValueSetAccessor accessor = provider.provideValueSetAccessor(vs);
        assertNotNull(accessor);
    }

    @Test
    public void provideValueSetAccessor_R4_wrongType() {
        buildProvider(FhirVersionEnum.R4);
        StructureDefinition wrong = new StructureDefinition();
        try {
            provider.provideValueSetAccessor(wrong);
            fail("Expected IllegalArgumentException for wrong resource type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("org.hl7.fhir.r4.model.ValueSet"));
        }
    }

    @Test
    public void provideValueSetAccessor_URI_resolves() throws Exception {
        buildProvider(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:vs");
        ValueSet vs = new ValueSet();
        packageRegistry.register(uri, vs);
        IValueSetAccessor accessor = provider.provideValueSetAccessor(uri);
        assertNotNull(accessor);
    }

    /* -------------------------------------------------------------
     *  CodeSystem tests
     * ------------------------------------------------------------- */
    @Test
    public void provideCodeSystemAccessor_R4_success() {
        buildProvider(FhirVersionEnum.R4);
        CodeSystem cs = new CodeSystem();
        ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(cs);
        assertNotNull(accessor);
    }

    @Test
    public void provideCodeSystemAccessor_R4_wrongType() {
        buildProvider(FhirVersionEnum.R4);
        ValueSet wrong = new ValueSet();
        try {
            provider.provideCodeSystemAccessor(wrong);
            fail("Expected IllegalArgumentException for wrong resource type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("org.hl7.fhir.r4.model.CodeSystem"));
        }
    }

    @Test
    public void provideCodeSystemAccessor_URI_resolves() throws Exception {
        buildProvider(FhirVersionEnum.R4);
        URI uri = new URI("urn:test:cs");
        CodeSystem cs = new CodeSystem();
        packageRegistry.register(uri, cs);
        ICodeSystemAccessor accessor = provider.provideCodeSystemAccessor(uri);
        assertNotNull(accessor);
    }

    /* -------------------------------------------------------------
     *  Unsupported version handling
     * ------------------------------------------------------------- */
    @Test
    public void provideStructureDefinitionAccessor_unsupportedVersion() {
        // Use a version that is not covered by the switch (e.g., DSTU3)
        buildProvider(FhirVersionEnum.DSTU3);
        StructureDefinition sd = new StructureDefinition(); // type does not matter – we hit the default case first
        try {
            provider.provideStructureDefinitionAccessor(sd);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (RuntimeException e) {
            // The provider wraps the UnsupportedFHIRVersionException via logger.throwing,
            // so we only know that a RuntimeException of that type was thrown.
            assertTrue(e.getClass().getSimpleName().contains("UnsupportedFHIRVersionException"));
        }
    }

    @Test
    public void providerFailsWhenContextVersionAbsent() {
        // Context that returns empty Optional
        IContextProvider emptyContext = new IContextProvider() {
            @Override public java.util.Optional<FhirVersionEnum> getFhirVersion() { return java.util.Optional.empty(); }
            @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
            @Override public org.hl7.fhir.instance.model.api.IParser newJsonParser() { throw new UnsupportedOperationException(); }
            @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
            @Override public java.util.Optional<org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends org.hl7.fhir.instance.model.api.IBase> theElementType) { throw new UnsupportedOperationException(); }
            @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
            @Override public java.util.Optional<org.hl7.fhir.instance.model.api.RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { throw new UnsupportedOperationException(); }
        };
        provider = new AccessorProvider(emptyContext, packageRegistry);
        StructureDefinition sd = new StructureDefinition();
        try {
            provider.provideStructureDefinitionAccessor(sd);
            fail("Expected NoSuchElementException from orElseThrow");
        } catch (java.util.NoSuchElementException e) {
            // expected
        }
    }
}
