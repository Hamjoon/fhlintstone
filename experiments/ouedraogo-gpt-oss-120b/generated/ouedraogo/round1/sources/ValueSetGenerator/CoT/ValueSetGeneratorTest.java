package de.fhlintstone.generator.valueset;
import org.junit.jupiter.api.ClassOrderer.ClassName;
import de.fhlintstone.packages.IFhirPackage;


import ca.uhn.fhir.context.FhirVersionEnum;
import com.squareup.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.valueset.IConstantGenerator;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IBaseResource;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetGeneratorTest {

    /* -------------------------------------------------
     *  Stub implementations for all collaborator interfaces
     * ------------------------------------------------- */

    /** Simple stub for IBaseResource exposing only the method used by the generator. */
    private static class StubBaseResource implements IBaseResource {
        private final FhirVersionEnum version;

        StubBaseResource(FhirVersionEnum version) {
            this.version = version;
        }

        // The real IBaseResource interface contains many methods; we only need this one.
        public FhirVersionEnum getStructureFhirVersionEnum() {
            return version;
        }
    }

    /** Stub for IValueSetAccessor – returns the values supplied via constructor. */
    private static class StubValueSetAccessor implements IValueSetAccessor {
        private final String name;
        private final String url;
        private final String description;

        StubValueSetAccessor(String name, String url, String description) {
            this.name = name;
            this.url = url;
            this.description = description;
        }

        @Override
        public Optional<String> getName() {
            return Optional.ofNullable(name);
        }

        @Override
        public Optional<String> getUrl() {
            return Optional.ofNullable(url);
        }

        @Override
        public Optional<String> getDescription() {
            return Optional.ofNullable(description);
        }

        @Override
        public Optional<Object> getCompose() {
            return Optional.empty();
        }

        // IMetadataResourceAccessor methods – not used by the generator, provide defaults
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public Optional<String> getContact() { return Optional.empty(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
    }

    /** Stub for IAccessorProvider – only the method used by the generator is implemented. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final IValueSetAccessor accessorToReturn;

        StubAccessorProvider(IValueSetAccessor accessorToReturn) {
            this.accessorToReturn = accessorToReturn;
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
            return accessorToReturn;
        }

        // Unused methods – return null or throw UnsupportedOperationException
        @Override public Object provideStructureDefinitionAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public Object provideStructureDefinitionAccessor(URI uri) { throw new UnsupportedOperationException(); }
        @Override public Object provideValueSetAccessor(URI uri) { throw new UnsupportedOperationException(); }
        @Override public Object provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public Object provideCodeSystemAccessor(URI uri) { throw new UnsupportedOperationException(); }
    }

    /** Stub for IFrameworkTypeLocator – only the method required by the generator is implemented. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public com.squareup.javapoet.TypeName getCodingType() {
            // Return a dummy TypeName; its actual content is irrelevant for the tests.
            return com.squareup.javapoet.TypeName.INT;
        }

        // All other methods throw UnsupportedOperationException because they are never called.
        @Override public java.util.Optional<com.squareup.javapoet.TypeName> determineType(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableCollection<Object> determineModelTypes(Object element) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableCollection<Object> determineModelTypes(Object element, java.util.function.Function<URI, java.util.Optional<com.squareup.javapoet.TypeName>> preferredTypeMapper) { throw new UnsupportedOperationException(); }
        @Override public com.squareup.javapoet.TypeName getPrimitiveType(Object type) { throw new UnsupportedOperationException(); }
        @Override public com.squareup.javapoet.TypeName getConfigurationType() { throw new UnsupportedOperationException(); }
        @Override public com.squareup.javapoet.TypeName getBackboneElementType() { throw new UnsupportedOperationException(); }
        @Override public com.squareup.javapoet.TypeName getExtensionType() { throw new UnsupportedOperationException(); }
        @Override public com.squareup.javapoet.TypeName getBaseType() { throw new UnsupportedOperationException(); }
        @Override public com.squareup.javapoet.TypeName getGenericType() { throw new UnsupportedOperationException(); }
        @Override public com.squareup.javapoet.TypeName getPropertyType() { throw new UnsupportedOperationException(); }
        @Override public boolean isDerivedFromPrimitiveType(com.squareup.javapoet.TypeName type) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<String> getBaseCastingMethod(com.squareup.javapoet.TypeName targetType) { throw new UnsupportedOperationException(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { throw new UnsupportedOperationException(); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { throw new UnsupportedOperationException(); }
        @Override public java.util.Optional<com.squareup.javapoet.TypeName> determinePrimitiveType(com.squareup.javapoet.TypeName frameworkType) { throw new UnsupportedOperationException(); }
    }

    /** Stub for IGeneratedTypeNameRegistry – can be configured to return a name or empty. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private final Optional<ClassName> enumNameToReturn;

        StubGeneratedTypeNameRegistry(Optional<ClassName> enumNameToReturn) {
            this.enumNameToReturn = enumNameToReturn;
        }

        @Override public void setConfiguration(ProcessConfiguration configuration) { /* no‑op */ }

        @Override public Optional<ClassName> getEnumName(URI valueSetURI) {
            return enumNameToReturn;
        }

        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }

        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
    }

    /** Stub for IConstantGenerator – returns a predefined list of constants. */
    private static class StubConstantGenerator implements IConstantGenerator {
        private final com.google.common.collect.ImmutableList<EnumConstant> constants;

        StubConstantGenerator(com.google.common.collect.ImmutableList<EnumConstant> constants) {
            this.constants = constants;
        }

        @Override
        public com.google.common.collect.ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor) {
            return constants;
        }
    }

    /** Stub for ICodeEmitter – records whether generate(..) was called and with which EnumData. */
    private static class StubCodeEmitter implements ICodeEmitter {
        private boolean called = false;
        private EnumData capturedEnumData = null;

        @Override
        public void generate(EnumData enumData) {
            this.called = true;
            this.capturedEnumData = enumData;
        }

        public boolean wasCalled() {
            return called;
        }

        public EnumData getCapturedEnumData() {
            return capturedEnumData;
        }
    }

    /** Stub for IPackageRegistry – controlled via constructor arguments. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Optional<IBaseResource> resourceToReturn;
        private final boolean throwAmbiguous;

        StubPackageRegistry(Optional<IBaseResource> resourceToReturn, boolean throwAmbiguous) {
            this.resourceToReturn = resourceToReturn;
            this.throwAmbiguous = throwAmbiguous;
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public java.util.Optional<IFhirPackage> getPackageOfResource(URI resourceURI) { return null; }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return resourceToReturn;
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return resourceToReturn;
        }
    }

    /** Minimal stub for ProcessConfiguration – only the method required by the generator is used. */
    private static class StubProcessConfiguration extends ProcessConfiguration {
        @Override
        public Optional<Object> getStructureDefinition(URI structureDefinitionURI) {
            return Optional.empty();
        }
    }

    /** Minimal stub for ValueSetEnumConfiguration – the generator only reads the value‑set URI. */
    private static class StubValueSetEnumConfiguration extends ValueSetEnumConfiguration {
        private final URI valueSetUri;

        StubValueSetEnumConfiguration(URI valueSetUri) {
            this.valueSetUri = valueSetUri;
        }

        public URI getValueSet() {
            return valueSetUri;
        }
    }

    // -------------------------------------------------------------------------
    //  Test fixtures
    // -------------------------------------------------------------------------

    private static final URI TEST_URI = URI.create("http://example.org/fhir/ValueSet/test");

    private ValueSetGenerator generator;
    private StubCodeEmitter codeEmitter;

    @Before
    public void setUp() {
        // common objects used by several tests
        codeEmitter = new StubCodeEmitter();
    }

    // -------------------------------------------------------------------------
    //  1. Normal successful generation
    // -------------------------------------------------------------------------

    @Test
    public void generate_normalCase_generatesEnum() throws Exception {
        // Arrange
        ClassName enumClassName = ClassName.get("com.example", "TestEnum");
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(enumClassName));

        StubBaseResource resource = new StubBaseResource(FhirVersionEnum.R4);
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource), false);

        StubValueSetAccessor valueSetAccessor = new StubValueSetAccessor("TestName", "http://example.org/fhir/ValueSet/test", "A test VS");
        StubAccessorProvider accessorProvider = new StubAccessorProvider(valueSetAccessor);

        StubConstantGenerator constantGenerator = new StubConstantGenerator(com.google.common.collect.ImmutableList.of());

        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                new StubFrameworkTypeLocator(),
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new StubProcessConfiguration();
        ValueSetEnumConfiguration vsConfig = new StubValueSetEnumConfiguration(TEST_URI);

        // Act
        generator.generate(globalConfig, vsConfig);

        // Assert
        assertTrue("CodeEmitter should have been called", codeEmitter.wasCalled());
        EnumData captured = codeEmitter.getCapturedEnumData();
        assertNotNull("EnumData must not be null", captured);
        assertEquals("ClassName must match the one supplied by the registry",
                enumClassName, captured.getClassName());
        assertEquals("ValueSet name must be propagated", "TestName", captured.getValueSetName());
        assertEquals("ValueSet URL must be propagated", "http://example.org/fhir/ValueSet/test", captured.getValueSetURL());
        assertEquals("Coding type must be the one returned by FrameworkTypeLocator",
                com.squareup.javapoet.TypeName.INT, captured.getCodingType());
    }

    // -------------------------------------------------------------------------
    //  2. No enum name configured – generator should silently skip generation
    // -------------------------------------------------------------------------

    @Test
    public void generate_noEnumNameConfigured_skipsGeneration() throws Exception {
        // Arrange – registry returns empty, everything else could be normal but should never be used
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());

        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubConstantGenerator constantGenerator = new StubConstantGenerator(com.google.common.collect.ImmutableList.of());

        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                new StubFrameworkTypeLocator(),
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new StubProcessConfiguration();
        ValueSetEnumConfiguration vsConfig = new StubValueSetEnumConfiguration(TEST_URI);

        // Act
        generator.generate(globalConfig, vsConfig);

        // Assert – code emitter must not have been called
        assertFalse("CodeEmitter must not be called when no enum name is configured", codeEmitter.wasCalled());
    }

    // -------------------------------------------------------------------------
    //  3. Resource not found – expect GeneratorException
    // -------------------------------------------------------------------------

    @Test(expected = GeneratorException.class)
    public void generate_resourceNotFound_throwsGeneratorException() throws Exception {
        // Arrange – registry returns empty Optional, name registry provides a name so we reach the accessor creation
        ClassName enumClassName = ClassName.get("com.example", "MissingResourceEnum");
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(enumClassName));

        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubConstantGenerator constantGenerator = new StubConstantGenerator(com.google.common.collect.ImmutableList.of());

        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                new StubFrameworkTypeLocator(),
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new StubProcessConfiguration();
        ValueSetEnumConfiguration vsConfig = new StubValueSetEnumConfiguration(TEST_URI);

        // Act – should throw
        generator.generate(globalConfig, vsConfig);
    }

    // -------------------------------------------------------------------------
    //  4. FHIR version mismatch – expect GeneratorException
    // -------------------------------------------------------------------------

    @Test(expected = GeneratorException.class)
    public void generate_fhirVersionMismatch_throwsGeneratorException() throws Exception {
        // Arrange – resource version is DSTU3, but global configuration will be R4 (the generator uses the version passed in the call)
        ClassName enumClassName = ClassName.get("com.example", "VersionMismatchEnum");
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(enumClassName));

        StubBaseResource resource = new StubBaseResource(FhirVersionEnum.DSTU3);
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource), false);

        StubValueSetAccessor valueSetAccessor = new StubValueSetAccessor("Name", "http://example.org/fhir/ValueSet/test", null);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(valueSetAccessor);
        StubConstantGenerator constantGenerator = new StubConstantGenerator(com.google.common.collect.ImmutableList.of());

        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                new StubFrameworkTypeLocator(),
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        // The global configuration does not expose the version directly; the generator receives it
        // via ProcessConfiguration#getStructureDefinition – not needed for this test because the version
        // is taken from the method argument (we pass R4 manually in the call below).
        ProcessConfiguration globalConfig = new StubProcessConfiguration();
        ValueSetEnumConfiguration vsConfig = new StubValueSetEnumConfiguration(TEST_URI);

        // Act – invoke generate with R4 version (the code uses the version from the ProcessConfiguration
        // only to build the accessor; we simulate the mismatch by ensuring the stub resource reports DSTU3)
        generator.generate(globalConfig, vsConfig);
    }

    // -------------------------------------------------------------------------
    //  5. Ambiguous URI – expect GeneratorException wrapping the cause
    // -------------------------------------------------------------------------

    @Test
    public void generate_ambiguousUri_throwsGeneratorExceptionWithCause() {
        // Arrange – package registry will throw AmbiguousResourceURIException
        ClassName enumClassName = ClassName.get("com.example", "AmbiguousEnum");
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(enumClassName));

        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), true); // true → throw

        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubConstantGenerator constantGenerator = new StubConstantGenerator(com.google.common.collect.ImmutableList.of());

        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                new StubFrameworkTypeLocator(),
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new StubProcessConfiguration();
        ValueSetEnumConfiguration vsConfig = new StubValueSetEnumConfiguration(TEST_URI);

        // Act & Assert
        try {
            generator.generate(globalConfig, vsConfig);
            fail("Expected GeneratorException to be thrown");
        } catch (GeneratorException ex) {
            assertNotNull("Cause must be present", ex.getCause());
            assertTrue("Cause must be AmbiguousResourceURIException",
                    ex.getCause() instanceof AmbiguousResourceURIException);
            assertEquals("URI in cause must match the test URI",
                    TEST_URI, ((AmbiguousResourceURIException) ex.getCause()).getURI());
        }
    }
}
