package de.fhlintstone.generator.valueset;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.implementations.TypeLocatorException;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.IConstantGenerator;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Collections;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ValueSetGenerator}.
 *
 * <p>All collaborators are provided as tiny concrete stub implementations
 * (no external libraries are used for mocking the library interfaces).  The
 * only use of Mockito is for the final configuration classes {@link ProcessConfiguration}
 * and {@link ValueSetEnumConfiguration}, which are not part of the library's
 * public interfaces.</p>
 */
public class ValueSetGeneratorTest {

    // -------------------------------------------------------------------------
    // Stub implementations for library interfaces
    // -------------------------------------------------------------------------

    /** Very small {@link ClassName} stub – only the method used in the SUT. */
    private static final class ClassName {
        private final String canonicalName;

        ClassName(String canonicalName) {
            this.canonicalName = canonicalName;
        }

        public String canonicalName() {
            return canonicalName;
        }
    }

    /** Stub for {@link IBaseResource} – only the FHIR version getter is needed. */
    private static final class StubBaseResource implements de.fhlintstone.packages.IBaseResource {
        private final FhirVersionEnum version;

        StubBaseResource(FhirVersionEnum version) {
            this.version = version;
        }

        @Override
        public FhirVersionEnum getStructureFhirVersionEnum() {
            return version;
        }

        // The remaining methods of IBaseResource are not used by the SUT.
    }

    /** Stub for {@link IValueSetAccessor}. */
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

        // IMetadataResourceAccessor methods – not needed for the tests.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public Optional<String> getContact() { return Optional.empty(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
    }

    /** Stub for {@link IPackageRegistry}. */
    private static final class StubPackageRegistry implements IPackageRegistry {

        private final Optional<de.fhlintstone.packages.IBaseResource> resourceToReturn;
        private final boolean throwAmbiguous;

        StubPackageRegistry(Optional<de.fhlintstone.packages.IBaseResource> resourceToReturn,
                            boolean throwAmbiguous) {
            this.resourceToReturn = resourceToReturn;
            this.throwAmbiguous = throwAmbiguous;
        }

        @Override
        public Optional<de.fhlintstone.packages.IBaseResource> getUniqueResource(URI resourceURI)
                throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return resourceToReturn;
        }

        @Override
        public Optional<de.fhlintstone.packages.IBaseResource> getUniqueResource(FhirResourceType resourceType,
                                                                                URI resourceURI) throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }

        // The rest of the methods are irrelevant for the tests.
        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws de.fhlintstone.packages.PackageFileException { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return null; }
    }

    /** Stub for {@link IAccessorProvider}. */
    private static final class StubAccessorProvider implements IAccessorProvider {

        private final IValueSetAccessor accessorToReturn;

        StubAccessorProvider(IValueSetAccessor accessorToReturn) {
            this.accessorToReturn = accessorToReturn;
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(de.fhlintstone.packages.IBaseResource resource) {
            return accessorToReturn;
        }

        // Unused methods – return null or throw UnsupportedOperationException.
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(de.fhlintstone.packages.IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(de.fhlintstone.packages.IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    /** Stub for {@link IFrameworkTypeLocator}. */
    private static final class StubFrameworkTypeLocator implements IFrameworkTypeLocator {

        private final TypeName codingType;

        StubFrameworkTypeLocator(TypeName codingType) {
            this.codingType = codingType;
        }

        @Override
        public TypeName getCodingType() {
            return codingType;
        }

        // All other methods are not required for the current tests.
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) throws TypeLocatorException { return null; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element,
                                                                                                   java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException { return null; }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return null; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return null; }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return null; }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub for {@link IGeneratedTypeNameRegistry}. */
    private static final class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {

        private final Optional<ClassName> enumNameToReturn;

        StubGeneratedTypeNameRegistry(Optional<ClassName> enumNameToReturn) {
            this.enumNameToReturn = enumNameToReturn;
        }

        @Override
        public Optional<ClassName> getEnumName(URI valueSetURI) {
            return enumNameToReturn;
        }

        // Unused methods – no‑op.
        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {}
        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
    }

    /** Stub for {@link IConstantGenerator}. */
    private static final class StubConstantGenerator implements IConstantGenerator {

        private final ImmutableList<EnumConstant> constants;

        StubConstantGenerator(ImmutableList<EnumConstant> constants) {
            this.constants = constants;
        }

        @Override
        public ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor) {
            return constants;
        }
    }

    /** Stub for {@link ICodeEmitter} that captures the passed {@link EnumData}. */
    private static final class CapturingCodeEmitter implements ICodeEmitter {

        private EnumData capturedEnumData = null;

        @Override
        public void generate(EnumData enumData) {
            this.capturedEnumData = enumData;
        }

        public EnumData getCapturedEnumData() {
            return capturedEnumData;
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private static final URI TEST_VALUESET_URI = URI.create("http://example.org/fhir/ValueSet/test");

    private ValueSetGenerator generator;
    private StubPackageRegistry packageRegistry;
    private StubAccessorProvider accessorProvider;
    private StubFrameworkTypeLocator frameworkTypeLocator;
    private StubGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private StubConstantGenerator constantGenerator;
    private CapturingCodeEmitter codeEmitter;

    @Before
    public void setUp() {
        // default stubs – each test can replace them as needed
        packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        accessorProvider = new StubAccessorProvider(null);
        frameworkTypeLocator = new StubFrameworkTypeLocator(new TypeName("Coding"));
        generatedTypeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());
        constantGenerator = new StubConstantGenerator(ImmutableList.of());
        codeEmitter = new CapturingCodeEmitter();

        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                constantGenerator,
                codeEmitter);
    }

    // -------------------------------------------------------------------------
    // Tests for the public generate(...) method
    // -------------------------------------------------------------------------

    @Test
    public void generate_WithEnumNamePresent_ProducesEnumData() throws Exception {
        // Arrange – all collaborators return sensible data
        ClassName enumClassName = new ClassName("com.example.TestEnum");
        generatedTypeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(enumClassName));

        StubBaseResource baseResource = new StubBaseResource(FhirVersionEnum.R4);
        packageRegistry = new StubPackageRegistry(Optional.of(baseResource), false);

        StubValueSetAccessor valueSetAccessor = new StubValueSetAccessor(
                "TestValueSet", "http://example.org/fhir/ValueSet/test", "A test value set");
        accessorProvider = new StubAccessorProvider(valueSetAccessor);

        ImmutableList<EnumConstant> enumConstants = ImmutableList.of(new EnumConstant("CODE_A"));
        constantGenerator = new StubConstantGenerator(enumConstants);

        // Re‑create the generator with the new stubs
        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Mock the final configuration classes
        ProcessConfiguration mockGlobalConfig = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(mockGlobalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        Mockito.when(mockGlobalConfig.getOutputPath()).thenReturn(java.nio.file.Paths.get("target/generated-sources"));
        // ValueSetEnumConfiguration – only getValueSet() is needed
        ValueSetEnumConfiguration mockVsConfig = Mockito.mock(ValueSetEnumConfiguration.class);
        Mockito.when(mockVsConfig.getValueSet()).thenReturn(TEST_VALUESET_URI);

        // Act
        generator.generate(mockGlobalConfig, mockVsConfig);

        // Assert – the code emitter received an EnumData with the expected fields
        EnumData captured = codeEmitter.getCapturedEnumData();
        assertNotNull("EnumData should have been generated", captured);
        // Use reflection to read fields (the real EnumData class provides getters, but we guard against both)
        Method getClassName = captured.getClass().getMethod("getClassName");
        Method getValueSetName = captured.getClass().getMethod("getValueSetName");
        Method getValueSetURL = captured.getClass().getMethod("getValueSetURL");
        Method getDescription = captured.getClass().getMethod("getDescription");
        Method getCodingType = captured.getClass().getMethod("getCodingType");
        Method getOutputPath = captured.getClass().getMethod("getOutputPath");
        Method getEnumConstants = captured.getClass().getMethod("getEnumConstants");

        assertThat(getClassName.invoke(captured), is(enumClassName));
        assertThat(getValueSetName.invoke(captured), is("TestValueSet"));
        assertThat(getValueSetURL.invoke(captured), is("http://example.org/fhir/ValueSet/test"));
        assertThat(getDescription.invoke(captured), is("A test value set"));
        assertThat(getCodingType.invoke(captured).toString(), is("Coding"));
        assertThat(getOutputPath.invoke(captured).toString(),
                is(java.nio.file.Paths.get("target/generated-sources").toString()));
        assertThat((Iterable<?>) getEnumConstants.invoke(captured), containsInAnyOrder(enumConstants.toArray()));
    }

    @Test
    public void generate_WithEnumNameAbsent_DoesNotCallCodeEmitter() throws Exception {
        // Arrange – registry returns empty → generator should skip emission
        generatedTypeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());

        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                constantGenerator,
                codeEmitter);

        ProcessConfiguration mockGlobal = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(mockGlobal.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        Mockito.when(mockGlobal.getOutputPath()).thenReturn(java.nio.file.Paths.get("irrelevant"));

        ValueSetEnumConfiguration mockVsConfig = Mockito.mock(ValueSetEnumConfiguration.class);
        Mockito.when(mockVsConfig.getValueSet()).thenReturn(TEST_VALUESET_URI);

        // Act
        generator.generate(mockGlobal, mockVsConfig);

        // Assert – no EnumData was captured
        assertNull("CodeEmitter should not have been invoked", codeEmitter.getCapturedEnumData());
    }

    // -------------------------------------------------------------------------
    // Tests for the private createValueSetAccessor(...) method (via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void createValueSetAccessor_ResourceNotFound_ThrowsGeneratorException() throws Exception {
        // Arrange – registry returns empty
        packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Use reflection to obtain the private method
        Method privateMethod = ValueSetGenerator.class.getDeclaredMethod(
                "createValueSetAccessor", FhirVersionEnum.class, URI.class);
        privateMethod.setAccessible(true);

        // Act & Assert
        try {
            privateMethod.invoke(generator, FhirVersionEnum.R4, TEST_VALUESET_URI);
            fail("Expected GeneratorException to be thrown");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getCause(), instanceOf(GeneratorException.class));
            assertThat(e.getCause().getMessage(),
                    containsString("Unable to locate resource for ValueSet URI"));
        }
    }

    @Test
    public void createValueSetAccessor_VersionMismatch_ThrowsGeneratorException() throws Exception {
        // Arrange – registry returns a resource with a different FHIR version
        StubBaseResource mismatched = new StubBaseResource(FhirVersionEnum.DSTU3);
        packageRegistry = new StubPackageRegistry(Optional.of(mismatched), false);
        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                constantGenerator,
                codeEmitter);

        Method privateMethod = ValueSetGenerator.class.getDeclaredMethod(
                "createValueSetAccessor", FhirVersionEnum.class, URI.class);
        privateMethod.setAccessible(true);

        // Act & Assert
        try {
            privateMethod.invoke(generator, FhirVersionEnum.R4, TEST_VALUESET_URI);
            fail("Expected GeneratorException due to version mismatch");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getCause(), instanceOf(GeneratorException.class));
            assertThat(e.getCause().getMessage(),
                    containsString("FHIR version mismatch for ValueSet URI"));
        }
    }

    @Test
    public void createValueSetAccessor_AmbiguousUri_ThrowsGeneratorException() throws Exception {
        // Arrange – registry throws AmbiguousResourceURIException
        packageRegistry = new StubPackageRegistry(Optional.empty(), true);
        generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                constantGenerator,
                codeEmitter);

        Method privateMethod = ValueSetGenerator.class.getDeclaredMethod(
                "createValueSetAccessor", FhirVersionEnum.class, URI.class);
        privateMethod.setAccessible(true);

        // Act & Assert
        try {
            privateMethod.invoke(generator, FhirVersionEnum.R4, TEST_VALUESET_URI);
            fail("Expected GeneratorException due to ambiguous URI");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getCause(), instanceOf(GeneratorException.class));
            assertThat(e.getCause().getMessage(),
                    containsString("The ValueSet URI"));
            assertThat(e.getCause().getMessage(), containsString("is ambiguous"));
        }
    }

    // -------------------------------------------------------------------------
    // Helper stub for TypeName (used by IFrameworkTypeLocator)
    // -------------------------------------------------------------------------

    /** Minimal stub for the library's {@code TypeName}. */
    private static final class TypeName {
        private final String name;

        TypeName(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
