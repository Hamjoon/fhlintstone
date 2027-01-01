package de.fhlintstone.generator.valueset;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.accessors.implementations.TypeLocatorException;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.EnumData;
import de.fhlintstone.generator.valueset.IConstantGenerator;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ValueSetGenerator}.
 *
 * The tests use lightweight stub implementations for all collaborators
 * (no external libraries or mocking frameworks).  The stubs provide just enough
 * behaviour to exercise the two public execution paths of {@code generate}
 * and the three error‑handling branches of {@code createValueSetAccessor}.
 */
public class ValueSetGeneratorTest {

    /* --------------------------------------------------------------------- */
    /* Stub implementations – they behave like the real interfaces but are
       deliberately tiny and deterministic.                                   */
    /* --------------------------------------------------------------------- */

    /** Simple {@link ClassName} replacement used by the registry stub. */
    private static final class StubClassName {
        private final String canonicalName;

        StubClassName(String canonicalName) {
            this.canonicalName = canonicalName;
        }

        String canonicalName() {
            return canonicalName;
        }
    }

    /** Minimal {@link IBaseResource} needed for version checks. */
    private static final class StubBaseResource implements de.fhlintstone.packages.IBaseResource {
        private final ca.uhn.fhir.context.FhirVersionEnum version;

        StubBaseResource(ca.uhn.fhir.context.FhirVersionEnum version) {
            this.version = version;
        }

        @Override
        public ca.uhn.fhir.context.FhirVersionEnum getStructureFhirVersionEnum() {
            return version;
        }

        // The real interface contains many other methods – they are irrelevant for
        // the tests and therefore omitted.
    }

    /** Stub for {@link IGeneratedTypeNameRegistry}. */
    private static final class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private final Optional<StubClassName> enumName;

        StubGeneratedTypeNameRegistry(Optional<StubClassName> enumName) {
            this.enumName = enumName;
        }

        @Override
        public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {
            // no‑op for tests
        }

        @Override
        public Optional<StubClassName> getEnumName(URI valueSetURI) {
            return enumName;
        }

        @Override
        public Optional<StubClassName> getClassName(URI structureDefinitionURI) {
            return Optional.empty();
        }

        @Override
        public Optional<StubClassName> getNestedClassName(URI parentURI, String elementId) {
            return Optional.empty();
        }
    }

    /** Stub for {@link IAccessorProvider}. */
    private static final class StubAccessorProvider implements IAccessorProvider {
        private final IValueSetAccessor valueSetAccessor;

        StubAccessorProvider(IValueSetAccessor valueSetAccessor) {
            this.valueSetAccessor = valueSetAccessor;
        }

        @Override
        public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(de.fhlintstone.packages.IBaseResource resource) {
            throw new UnsupportedOperationException();
        }

        @Override
        public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException {
            throw new UnsupportedOperationException();
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(de.fhlintstone.packages.IBaseResource resource) {
            return valueSetAccessor;
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException {
            throw new UnsupportedOperationException();
        }

        @Override
        public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(de.fhlintstone.packages.IBaseResource resource) {
            throw new UnsupportedOperationException();
        }

        @Override
        public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException {
            throw new UnsupportedOperationException();
        }
    }

    /** Stub for {@link IFrameworkTypeLocator}. */
    private static final class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Object codingType;

        StubFrameworkTypeLocator(Object codingType) {
            this.codingType = codingType;
        }

        @Override
        public Optional<Object> determineType(URI resourceURI) {
            return Optional.empty();
        }

        @Override
        public com.google.common.collect.ImmutableCollection<de.fhlintstone.accessors.implementations.IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) throws TypeLocatorException {
            throw new UnsupportedOperationException();
        }

        @Override
        public com.google.common.collect.ImmutableCollection<de.fhlintstone.accessors.implementations.IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element,
                                                                                                                          java.util.function.Function<URI, Optional<Object>> preferredTypeMapper) throws TypeLocatorException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getConfigurationType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getBackboneElementType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getExtensionType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getBaseType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getGenericType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object getCodingType() {
            return codingType;
        }

        @Override
        public Object getPropertyType() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isDerivedFromPrimitiveType(Object type) {
            return false;
        }

        @Override
        public Optional<String> getBaseCastingMethod(Object targetType) {
            return Optional.empty();
        }

        @Override
        public URI makeAbsoluteStructureDefinitionReference(String reference) throws java.net.URISyntaxException {
            throw new UnsupportedOperationException();
        }

        @Override
        public URI makeAbsoluteValueSetReference(String reference) throws java.net.URISyntaxException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Object> determinePrimitiveType(Object frameworkType) {
            return Optional.empty();
        }
    }

    /** Stub for {@link IConstantGenerator}. */
    private static final class StubConstantGenerator implements IConstantGenerator {
        private final List<EnumConstant> constants;

        StubConstantGenerator(List<EnumConstant> constants) {
            this.constants = constants;
        }

        @Override
        public com.google.common.collect.ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor) throws GeneratorException {
            // Return an immutable copy of the supplied list.
            return com.google.common.collect.ImmutableList.copyOf(constants);
        }
    }

    /** Stub for {@link ICodeEmitter}. Captures the EnumData it receives. */
    private static final class StubCodeEmitter implements ICodeEmitter {
        EnumData receivedEnumData = null;

        @Override
        public void generate(EnumData enumData) throws GeneratorException {
            this.receivedEnumData = enumData;
        }
    }

    /** Stub for {@link IPackageRegistry}. */
    private static final class StubPackageRegistry implements IPackageRegistry {
        private final Optional<de.fhlintstone.packages.IBaseResource> uniqueResource;
        private final boolean throwAmbiguous;

        StubPackageRegistry(Optional<de.fhlintstone.packages.IBaseResource> uniqueResource, boolean throwAmbiguous) {
            this.uniqueResource = uniqueResource;
            this.throwAmbiguous = throwAmbiguous;
        }

        @Override
        public void clear() {
        }

        @Override
        public IFhirPackage register(java.io.File packageFile) throws PackageFileException {
            throw new UnsupportedOperationException();
        }

        @Override
        public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(IFhirPackage fhirPackage) {
            throw new UnsupportedOperationException();
        }

        @Override
        public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) {
            throw new UnsupportedOperationException();
        }

        @Override
        public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(URI resourceURI) {
            throw new UnsupportedOperationException();
        }

        @Override
        public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhlintstone.packages.IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return uniqueResource;
        }

        @Override
        public Optional<de.fhlintstone.packages.IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }

        @Override
        public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() {
            return com.google.common.collect.ImmutableList.of();
        }

        @Override
        public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException {
            throw new UnsupportedOperationException();
        }
    }

    /** Minimal {@link IValueSetAccessor} used by the tests. */
    private static final class StubValueSetAccessor implements IValueSetAccessor {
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
        public Optional<IValueSetComposeComponentAccessor> getCompose() {
            return Optional.empty();
        }

        // IMetadataResourceAccessor methods (inherited) are not needed for the tests.
    }

    /** Stub for {@link ProcessConfiguration}. */
    private static final class StubProcessConfiguration extends ProcessConfiguration {
        private final ca.uhn.fhir.context.FhirVersionEnum fhirVersion;
        private final java.nio.file.Path outputPath;

        StubProcessConfiguration(ca.uhn.fhir.context.FhirVersionEnum fhirVersion, java.nio.file.Path outputPath) {
            this.fhirVersion = fhirVersion;
            this.outputPath = outputPath;
        }

        @Override
        public ca.uhn.fhir.context.FhirVersionEnum getFhirVersion() {
            return fhirVersion;
        }

        @Override
        public java.nio.file.Path getOutputPath() {
            return outputPath;
        }

        @Override
        public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI) {
            return Optional.empty();
        }
    }

    /** Stub for {@link ValueSetEnumConfiguration}. */
    private static final class StubValueSetEnumConfiguration extends ValueSetEnumConfiguration {
        private final URI valueSetUri;

        StubValueSetEnumConfiguration(URI valueSetUri) {
            this.valueSetUri = valueSetUri;
        }

        public URI getValueSet() {
            return valueSetUri;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    private static URI uri(String s) {
        return URI.create(s);
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    /**
     * When {@link IGeneratedTypeNameRegistry#getEnumName(URI)} returns an empty
     * {@link Optional}, {@code generate()} must exit quietly without trying to
     * create an accessor, generate constants or invoke the emitter.
     */
    @Test
    public void testGenerate_NoEnumName_NoGeneration() throws Exception {
        // Arrange
        StubGeneratedTypeNameRegistry registry = new StubGeneratedTypeNameRegistry(Optional.empty());
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator(new Object());
        StubConstantGenerator constantGenerator = new StubConstantGenerator(Collections.emptyList());
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                typeLocator,
                registry,
                constantGenerator,
                codeEmitter);

        StubProcessConfiguration globalConfig = new StubProcessConfiguration(
                ca.uhn.fhir.context.FhirVersionEnum.R4,
                java.nio.file.Paths.get("target/output"));
        StubValueSetEnumConfiguration vsConfig = new StubValueSetEnumConfiguration(uri("http://example.org/ValueSet/none"));

        // Act
        generator.generate(globalConfig, vsConfig);

        // Assert – the emitter must not have been called.
        assertNull("CodeEmitter should not have been invoked", codeEmitter.receivedEnumData);
    }

    /**
     * Successful generation path:
     * <ul>
     *   <li>registry returns a ClassName</li>
     *   <li>packageRegistry finds a resource whose version matches the global config</li>
     *   <li>accessor provides name, url and description</li>
     *   <li>constantGenerator supplies a list of constants</li>
     *   <li>codeEmitter receives an {@link EnumData} populated with those values</li>
     * </ul>
     */
    @Test
    public void testGenerate_WithEnumName_ProducesEnumData() throws Exception {
        // --- Arrange ---------------------------------------------------------
        StubClassName enumClassName = new StubClassName("com.example.GeneratedEnum");
        StubGeneratedTypeNameRegistry registry = new StubGeneratedTypeNameRegistry(Optional.of(enumClassName));

        // Resource that matches the expected FHIR version (R4)
        StubBaseResource resource = new StubBaseResource(ca.uhn.fhir.context.FhirVersionEnum.R4);
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource), false);

        StubValueSetAccessor valueSetAccessor = new StubValueSetAccessor(
                "MyValueSet",
                "http://example.org/ValueSet/MyValueSet",
                "A test value set");

        StubAccessorProvider accessorProvider = new StubAccessorProvider(valueSetAccessor);

        Object codingType = new Object(); // placeholder – the real type is irrelevant for the test
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator(codingType);

        List<EnumConstant> constants = new ArrayList<>();
        constants.add(new EnumConstant("CODE_A", "Display A"));
        constants.add(new EnumConstant("CODE_B", "Display B"));
        StubConstantGenerator constantGenerator = new StubConstantGenerator(constants);

        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                typeLocator,
                registry,
                constantGenerator,
                codeEmitter);

        StubProcessConfiguration globalConfig = new StubProcessConfiguration(
                ca.uhn.fhir.context.FhirVersionEnum.R4,
                java.nio.file.Paths.get("/tmp/generated"));

        StubValueSetEnumConfiguration vsConfig = new StubValueSetEnumConfiguration(uri("http://example.org/ValueSet/MyValueSet"));

        // --- Act -------------------------------------------------------------
        generator.generate(globalConfig, vsConfig);

        // --- Assert ----------------------------------------------------------
        assertNotNull("CodeEmitter should have received EnumData", codeEmitter.receivedEnumData);
        EnumData data = codeEmitter.receivedEnumData;

        // Verify that the builder copied the stub values correctly.
        assertEquals("Enum class name mismatch", enumClassName.canonicalName(), data.getClassName().canonicalName());

        assertEquals("ValueSet name mismatch", "MyValueSet", data.getValueSetName());
        assertEquals("ValueSet URL mismatch", "http://example.org/ValueSet/MyValueSet", data.getValueSetURL());
        assertEquals("Description mismatch", "A test value set", data.getDescription().orElse(null));
        assertSame("Coding type must be the stub instance", codingType, data.getCodingType());

        assertEquals("Output path mismatch", java.nio.file.Paths.get("/tmp/generated"), data.getOutputPath());

        // The constant list must be identical (order preserved)
        assertEquals("Enum constants size mismatch", constants.size(), data.getEnumConstants().size());
        for (int i = 0; i < constants.size(); i++) {
            EnumConstant expected = constants.get(i);
            EnumConstant actual = data.getEnumConstants().get(i);
            assertEquals(expected.getName(), actual.getName());
            assertEquals(expected.getDisplay(), actual.getDisplay());
        }
    }

    /**
     * {@code createValueSetAccessor} must throw a {@link GeneratorException}
     * when the package registry cannot locate a resource for the supplied URI.
     */
    @Test
    public void testCreateValueSetAccessor_ResourceNotFound() throws Exception {
        // Arrange – registry returns empty optional.
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubGeneratedTypeNameRegistry dummyRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());
        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                null,
                null,
                dummyRegistry,
                null,
                null);

        // Act & Assert
        try {
            // Use reflection to call the private method.
            java.lang.reflect.Method method = ValueSetGenerator.class.getDeclaredMethod(
                    "createValueSetAccessor",
                    ca.uhn.fhir.context.FhirVersionEnum.class,
                    URI.class);
            method.setAccessible(true);
            method.invoke(generator,
                    ca.uhn.fhir.context.FhirVersionEnum.R4,
                    uri("http://example.org/ValueSet/unknown"));
            fail("Expected GeneratorException due to missing resource");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            assertTrue(e.getCause().getMessage().contains("Unable to locate resource"));
        }
    }

    /**
     * {@code createValueSetAccessor} must throw a {@link GeneratorException}
     * when the version of the located resource does not match the requested FHIR version.
     */
    @Test
    public void testCreateValueSetAccessor_VersionMismatch() throws Exception {
        // Arrange – resource reports DSTU3 while we request R4.
        StubBaseResource resource = new StubBaseResource(ca.uhn.fhir.context.FhirVersionEnum.DSTU3);
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource), false);
        StubGeneratedTypeNameRegistry dummyRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());
        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                null,
                null,
                dummyRegistry,
                null,
                null);

        // Act & Assert
        try {
            java.lang.reflect.Method method = ValueSetGenerator.class.getDeclaredMethod(
                    "createValueSetAccessor",
                    ca.uhn.fhir.context.FhirVersionEnum.class,
                    URI.class);
            method.setAccessible(true);
            method.invoke(generator,
                    ca.uhn.fhir.context.FhirVersionEnum.R4,
                    uri("http://example.org/ValueSet/mismatch"));
            fail("Expected GeneratorException because of version mismatch");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            assertTrue(e.getCause().getMessage().contains("FHIR version mismatch"));
        }
    }

    /**
     * {@code createValueSetAccessor} must wrap an {@link AmbiguousResourceURIException}
     * into a {@link GeneratorException}.
     */
    @Test
    public void testCreateValueSetAccessor_AmbiguousURI() throws Exception {
        // Arrange – package registry throws the ambiguous exception.
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), true);
        StubGeneratedTypeNameRegistry dummyRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());
        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                null,
                null,
                dummyRegistry,
                null,
                null);

        // Act & Assert
        try {
            java.lang.reflect.Method method = ValueSetGenerator.class.getDeclaredMethod(
                    "createValueSetAccessor",
                    ca.uhn.fhir.context.FhirVersionEnum.class,
                    URI.class);
            method.setAccessible(true);
            method.invoke(generator,
                    ca.uhn.fhir.context.FhirVersionEnum.R4,
                    uri("http://example.org/ValueSet/ambiguous"));
            fail("Expected GeneratorException caused by AmbiguousResourceURIException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            assertTrue(e.getCause().getMessage().contains("ambiguous"));
            assertTrue(e.getCause().getCause() instanceof AmbiguousResourceURIException);
        }
    }
}
