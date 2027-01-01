package de.fhlintstone.generator.valueset;
import org.junit.jupiter.api.ClassOrderer.ClassName;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.implementations.TypeLocatorException;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IBaseResource;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import de.fhlintstone.generator.valueset.EnumData;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.IConstantGenerator;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetGeneratorTest {

    // ----- Test doubles -----------------------------------------------------

    /** Simple stub for {@link IPackageRegistry}. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Optional<IBaseResource> resourceToReturn;
        private final boolean throwAmbiguous;

        StubPackageRegistry(Optional<IBaseResource> resourceToReturn, boolean throwAmbiguous) {
            this.resourceToReturn = resourceToReturn;
            this.throwAmbiguous = throwAmbiguous;
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI)
                throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return resourceToReturn;
        }

        // ---- Unused methods – provide empty implementations -----------------
        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /** Simple stub for {@link IAccessorProvider}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final IValueSetAccessor accessorToReturn;

        StubAccessorProvider(IValueSetAccessor accessorToReturn) {
            this.accessorToReturn = accessorToReturn;
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
            return accessorToReturn;
        }

        // ---- Unused methods – provide dummy implementations -----------------
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { return null; }
    }

    /** Simple stub for {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override
        public TypeName getCodingType() {
            // Return a dummy TypeName – the actual value is not inspected in the tests.
            return TypeName.get(Object.class);
        }

        // ---- Unused methods – provide dummy implementations -----------------
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) throws TypeLocatorException { return null; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException { return null; }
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

    /** Simple stub for {@link IGeneratedTypeNameRegistry}. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private final Optional<ClassName> enumNameToReturn;

        StubGeneratedTypeNameRegistry(Optional<ClassName> enumNameToReturn) {
            this.enumNameToReturn = enumNameToReturn;
        }

        @Override
        public Optional<ClassName> getEnumName(URI valueSetURI) {
            return enumNameToReturn;
        }

        // ---- Unused methods – provide dummy implementations -----------------
        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {}
        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
    }

    /** Simple stub for {@link IConstantGenerator}. */
    private static class StubConstantGenerator implements IConstantGenerator {
        @Override
        public ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor) {
            // Return an empty list – the content is not relevant for the tests.
            return ImmutableList.of();
        }
    }

    /** Simple stub for {@link ICodeEmitter}. Captures whether generate() was called and with what data. */
    private static class StubCodeEmitter implements ICodeEmitter {
        private boolean called = false;
        private EnumData receivedEnumData = null;

        @Override
        public void generate(EnumData enumData) {
            this.called = true;
            this.receivedEnumData = enumData;
        }

        boolean wasCalled() {
            return called;
        }

        EnumData getReceivedEnumData() {
            return receivedEnumData;
        }
    }

    /** Simple stub for {@link IValueSetAccessor}. */
    private static class StubValueSetAccessor implements IValueSetAccessor {
        private final String name;
        private final String url;
        private final String description;

        StubValueSetAccessor(String name, String url, String description) {
            this.name = name;
            this.url = url;
            this.description = description;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.ofNullable(description); }
        @Override public Optional<de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor> getCompose() { return Optional.empty(); }

        // ---- Methods from IMetadataResourceAccessor (super‑interface) ------------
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
        @Override public Optional<String> getContent() { return Optional.empty(); }
        @Override public Optional<String> getCount() { return Optional.empty(); }
    }

    /** Helper to create a proxy for {@link IBaseResource} that returns the supplied FHIR version. */
    private static IBaseResource createBaseResource(final FhirVersionEnum version) {
        InvocationHandler handler = (proxy, method, args) -> {
            if ("getStructureFhirVersionEnum".equals(method.getName())) {
                return version;
            }
            // default return value for all other methods
            return null;
        };
        return (IBaseResource) Proxy.newProxyInstance(
                ValueSetGeneratorTest.class.getClassLoader(),
                new Class[]{IBaseResource.class},
                handler);
    }

    // ----- Common test fixtures ----------------------------------------------

    private URI dummyUri;
    private ProcessConfiguration dummyGlobalConfig;
    private ValueSetEnumConfiguration dummyVsConfig;

    @Before
    public void setUp() {
        dummyUri = URI.create("http://example.org/fhir/ValueSet/Dummy");
        dummyGlobalConfig = new ProcessConfiguration(); // no methods needed for our tests
        dummyVsConfig = new ValueSetEnumConfiguration(); // empty placeholder
    }

    // ----- Tests for the public generate(...) method -------------------------

    @Test
    public void testGenerate_WithEnumNamePresent_GeneratesEnum() throws Exception {
        // Arrange
        ClassName enumClassName = ClassName.get("com.example", "DummyEnum");
        StubGeneratedTypeNameRegistry typeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(enumClassName));

        StubValueSetAccessor valueSetAccessor = new StubValueSetAccessor("Dummy", "http://example.org/fhir/ValueSet/Dummy", "A dummy VS");
        StubAccessorProvider accessorProvider = new StubAccessorProvider(valueSetAccessor);

        StubPackageRegistry packageRegistry = new StubPackageRegistry(
                Optional.of(createBaseResource(FhirVersionEnum.DSTU3)),
                false);

        StubFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        StubConstantGenerator constantGenerator = new StubConstantGenerator();
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                typeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Act
        generator.generate(dummyGlobalConfig, dummyVsConfig);

        // Assert
        assertTrue("CodeEmitter should have been called", codeEmitter.wasCalled());
        EnumData data = codeEmitter.getReceivedEnumData();
        assertNotNull("EnumData must not be null", data);
        assertEquals("Class name must match", enumClassName, data.getClassName());
        assertEquals("ValueSet name must match", "Dummy", data.getValueSetName());
        assertEquals("ValueSet URL must match", "http://example.org/fhir/ValueSet/Dummy", data.getValueSetURL());
        assertEquals("Description must match", "A dummy VS", data.getDescription());
        assertEquals("Coding type must be the stubbed one", frameworkTypeLocator.getCodingType(), data.getCodingType());
    }

    @Test
    public void testGenerate_NoEnumNameConfigured_DoesNothing() throws Exception {
        // Arrange: registry returns empty → generate should skip everything
        StubGeneratedTypeNameRegistry typeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());

        // The other collaborators can be simple dummies – they should never be invoked.
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        StubConstantGenerator constantGenerator = new StubConstantGenerator();
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                typeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Act
        generator.generate(dummyGlobalConfig, dummyVsConfig);

        // Assert
        assertFalse("CodeEmitter must not be called when enum name is absent", codeEmitter.wasCalled());
    }

    @Test(expected = GeneratorException.class)
    public void testGenerate_ResourceNotFound_ThrowsGeneratorException() throws Exception {
        // Arrange: registry returns empty → createValueSetAccessor should throw
        StubGeneratedTypeNameRegistry typeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(ClassName.get("com.example","DummyEnum")));

        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        StubConstantGenerator constantGenerator = new StubConstantGenerator();
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                typeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Act – expect exception
        generator.generate(dummyGlobalConfig, dummyVsConfig);
    }

    @Test(expected = GeneratorException.class)
    public void testGenerate_VersionMismatch_ThrowsGeneratorException() throws Exception {
        // Arrange: registry returns a resource with a different FHIR version
        StubGeneratedTypeNameRegistry typeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(ClassName.get("com.example","DummyEnum")));

        StubPackageRegistry packageRegistry = new StubPackageRegistry(
                Optional.of(createBaseResource(FhirVersionEnum.R4)), // R4, while we will ask for DSTU3
                false);

        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        StubConstantGenerator constantGenerator = new StubConstantGenerator();
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                typeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Act – generate will request DSTU3 (default in createValueSetAccessor call)
        // The global configuration does not expose a method to set the version,
        // but the generator uses the version passed from globalConfiguration.getFhirVersion().
        // For the purpose of the test we rely on the default behaviour of the stub:
        // we will simulate the mismatch by using a packageRegistry that returns a different version.
        generator.generate(dummyGlobalConfig, dummyVsConfig);
    }

    @Test
    public void testGenerate_AmbiguousUri_ThrowsWrappedGeneratorException() throws Exception {
        // Arrange: package registry will throw AmbiguousResourceURIException
        StubGeneratedTypeNameRegistry typeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(ClassName.get("com.example","DummyEnum")));

        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), true); // will throw
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        StubConstantGenerator constantGenerator = new StubConstantGenerator();
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                typeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Act & Assert
        try {
            generator.generate(dummyGlobalConfig, dummyVsConfig);
            fail("Expected GeneratorException due to ambiguous URI");
        } catch (GeneratorException ex) {
            assertTrue("Cause must be AmbiguousResourceURIException",
                    ex.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    // ----- Additional test exercising the private createValueSetAccessor via reflection -----
    @Test
    public void testCreateValueSetAccessor_PrivateMethod_Successful() throws Exception {
        // Arrange
        StubGeneratedTypeNameRegistry typeNameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(ClassName.get("com.example","DummyEnum")));

        StubValueSetAccessor valueSetAccessor = new StubValueSetAccessor("Dummy", "http://example.org/fhir/ValueSet/Dummy", null);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(valueSetAccessor);
        StubPackageRegistry packageRegistry = new StubPackageRegistry(
                Optional.of(createBaseResource(FhirVersionEnum.DSTU3)),
                false);
        StubFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        StubConstantGenerator constantGenerator = new StubConstantGenerator();
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                typeNameRegistry,
                constantGenerator,
                codeEmitter);

        // Use reflection to invoke the private method
        java.lang.reflect.Method privateMethod = ValueSetGenerator.class
                .getDeclaredMethod("createValueSetAccessor", FhirVersionEnum.class, URI.class);
        privateMethod.setAccessible(true);

        // Act
        IValueSetAccessor result = (IValueSetAccessor) privateMethod.invoke(generator,
                FhirVersionEnum.DSTU3,
                dummyUri);

        // Assert
        assertNotNull("Resulting accessor must not be null", result);
        assertEquals("Name must be propagated", "Dummy", result.getName().orElse(null));
        assertEquals("URL must be propagated", "http://example.org/fhir/ValueSet/Dummy", result.getUrl().orElse(null));
    }
}
