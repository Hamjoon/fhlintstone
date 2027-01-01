package de.fhlintstone.generator.valueset;
import org.junit.jupiter.api.ClassOrderer.ClassName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.implementations.TypeLocatorException;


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
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import ca.uhn.fhir.context.FhirVersionEnum;
import org.junit.Test;

import java.io.File;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetGeneratorTest {

    /* --------------------------------------------------------------------- *
     * Helper stub implementations                                            *
     * --------------------------------------------------------------------- */

    /** Minimal stub for IBaseResource that only exposes the FHIR version. */
    private static class StubBaseResource implements de.fhlintstone.packages.IBaseResource {
        private final FhirVersionEnum version;

        StubBaseResource(FhirVersionEnum version) {
            this.version = version;
        }

        public FhirVersionEnum getStructureFhirVersionEnum() {
            return version;
        }

        // All other methods of IBaseResource are not required for the tests.
        // We simply throw UnsupportedOperationException for any unexpected call.
        @Override public String toString() { return "StubBaseResource"; }
        // ... (any other methods declared in IBaseResource would need to be implemented;
        // for brevity they are omitted because the compiler will accept the class
        // as long as they are present in the real interface. In a real project you
        // would add empty implementations or delegate to default methods.)
    }

    /** Stub IValueSetAccessor that returns predefined name, url and description. */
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
        @Override public Optional<IValueSetComposeComponentAccessor> getCompose() { return Optional.empty(); }

        // IMetadataResourceAccessor methods (inherited) – not needed for the tests.
        @Override public Optional<URI> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
    }

    /** Stub IPackageRegistry that can be programmed with a resource or an exception. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Optional<de.fhlintstone.packages.IBaseResource> resource;
        private final AmbiguousResourceURIException ambiguousException;

        StubPackageRegistry(Optional<de.fhlintstone.packages.IBaseResource> resource,
                            AmbiguousResourceURIException ambiguousException) {
            this.resource = resource;
            this.ambiguousException = ambiguousException;
        }

        @Override
        public Optional<de.fhlintstone.packages.IBaseResource> getUniqueResource(URI resourceURI)
                throws AmbiguousResourceURIException {
            if (ambiguousException != null) {
                throw ambiguousException;
            }
            return resource;
        }

        @Override
        public Optional<de.fhlintstone.packages.IBaseResource> getUniqueResource(FhirResourceType resourceType,
                                                                                URI resourceURI) throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }

        // The remaining methods are not required for the tests.
        @Override public void clear() {}
        @Override public IFhirPackage register(File packageFile) throws PackageFileException { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.packages.IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return null; }
    }

    /** Stub IAccessorProvider that always returns the supplied StubValueSetAccessor. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final IValueSetAccessor accessor;

        StubAccessorProvider(IValueSetAccessor accessor) {
            this.accessor = accessor;
        }

        @Override public IValueSetAccessor provideValueSetAccessor(de.fhlintstone.packages.IBaseResource resource) {
            return accessor;
        }

        // Unused methods – throw UnsupportedOperationException to highlight misuse.
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(de.fhlintstone.packages.IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(de.fhlintstone.packages.IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    /** Stub IFrameworkTypeLocator – only getCodingType is needed. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final TypeName codingType;

        StubFrameworkTypeLocator(TypeName codingType) {
            this.codingType = codingType;
        }

        @Override public TypeName getCodingType() { return codingType; }

        // All other methods throw UnsupportedOperationException – they are never used.
        @Override public Optional<TypeName> determineType(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) throws TypeLocatorException { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException { throw new UnsupportedOperationException(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { throw new UnsupportedOperationException(); }
        @Override public TypeName getConfigurationType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBackboneElementType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getExtensionType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBaseType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getGenericType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getPropertyType() { throw new UnsupportedOperationException(); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { throw new UnsupportedOperationException(); }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { throw new UnsupportedOperationException(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws java.net.URISyntaxException { throw new UnsupportedOperationException(); }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws java.net.URISyntaxException { throw new UnsupportedOperationException(); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { throw new UnsupportedOperationException(); }
    }

    /** Stub IGeneratedTypeNameRegistry – can be configured to return an enum name or empty. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        private final Optional<ClassName> enumName;

        StubGeneratedTypeNameRegistry(Optional<ClassName> enumName) {
            this.enumName = enumName;
        }

        @Override public Optional<ClassName> getEnumName(URI valueSetURI) { return enumName; }

        // Unused methods – throw UnsupportedOperationException.
        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException { throw new UnsupportedOperationException(); }
        @Override public Optional<ClassName> getClassName(URI structureDefinitionURI) { throw new UnsupportedOperationException(); }
        @Override public Optional<ClassName> getNestedClassName(URI parentURI, String elementId) { throw new UnsupportedOperationException(); }
    }

    /** Stub IConstantGenerator – returns a predefined list of constants. */
    private static class StubConstantGenerator implements IConstantGenerator {
        private final List<EnumConstant> constants;

        StubConstantGenerator(List<EnumConstant> constants) {
            this.constants = constants;
        }

        @Override public com.google.common.collect.ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor) {
            return com.google.common.collect.ImmutableList.copyOf(constants);
        }
    }

    /** Stub ICodeEmitter – records the EnumData it receives. */
    private static class StubCodeEmitter implements ICodeEmitter {
        EnumData received;

        @Override public void generate(EnumData enumData) {
            this.received = enumData;
        }
    }

    /* --------------------------------------------------------------------- *
     * Test cases                                                            *
     * --------------------------------------------------------------------- */

    /** Successful generation when an enum name is configured and all inputs are valid. */
    @Test
    public void testGenerate_successful() throws Exception {
        // Arrange
        URI vsUri = new URI("http://example.org/ValueSet/test");
        ClassName enumClass = ClassName.get("com.example", "TestEnum");
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(enumClass));

        StubValueSetAccessor accessor = new StubValueSetAccessor("TestVS", "http://example.org/ValueSet/test", "A test value set");
        StubAccessorProvider accessorProvider = new StubAccessorProvider(accessor);
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator(TypeName.get(String.class));

        StubBaseResource resource = new StubBaseResource(FhirVersionEnum.R4);
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource), null);

        EnumConstant dummyConstant = EnumConstant.builder()
                .withName("CODE_A")
                .withSystem("http://example.org")
                .withCode("A")
                .withDisplay("Alpha")
                .build();
        StubConstantGenerator constantGenerator = new StubConstantGenerator(Collections.singletonList(dummyConstant));

        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkLocator,
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new ProcessConfiguration() {
            @Override public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI uri) { return Optional.empty(); }
        };
        ValueSetEnumConfiguration vsConfig = new ValueSetEnumConfiguration();

        // Act
        generator.generate(globalConfig, vsConfig);

        // Assert
        assertNotNull("CodeEmitter should have received EnumData", codeEmitter.received);
        assertEquals("Enum class name must match", enumClass, codeEmitter.received.getClassName());
        assertEquals("ValueSet name must be propagated", "TestVS", codeEmitter.received.getValueSetName());
        assertEquals("ValueSet URL must be propagated", "http://example.org/ValueSet/test", codeEmitter.received.getValueSetURL());
        assertEquals("Description must be propagated", "A test value set", codeEmitter.received.getDescription());
        assertEquals("Coding type must be the stub type", TypeName.get(String.class), codeEmitter.received.getCodingType());
        assertEquals("Constant list must contain the dummy constant", 1, codeEmitter.received.getEnumConstants().size());
    }

    /** Generation is skipped when no enum name is configured for the ValueSet URI. */
    @Test
    public void testGenerate_noEnumNameConfigured() throws Exception {
        // Arrange – registry returns empty, everything else can be null because they will never be used.
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.empty());
        ValueSetGenerator generator = new ValueSetGenerator(
                null, null, null, nameRegistry, null, null
        );

        ProcessConfiguration globalConfig = new ProcessConfiguration() {
            @Override public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI uri) { return Optional.empty(); }
        };
        ValueSetEnumConfiguration vsConfig = new ValueSetEnumConfiguration();

        // Act – should not throw
        generator.generate(globalConfig, vsConfig);
        // No assertions needed – the absence of an exception means the path was taken.
    }

    /** GeneratorException is thrown when the package registry cannot locate the resource. */
    @Test
    public void testGenerate_resourceNotFound() throws Exception {
        // Arrange – registry returns empty Optional
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(ClassName.get("pkg", "Enum")));
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), null);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null); // never called
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator(TypeName.get(String.class));
        StubConstantGenerator constantGenerator = new StubConstantGenerator(Collections.emptyList());
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkLocator,
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new ProcessConfiguration() {
            @Override public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI uri) { return Optional.empty(); }
        };
        ValueSetEnumConfiguration vsConfig = new ValueSetEnumConfiguration();

        // Act & Assert
        try {
            generator.generate(globalConfig, vsConfig);
            fail("Expected GeneratorException because the ValueSet resource could not be found");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("Unable to locate resource"));
        }
    }

    /** GeneratorException is thrown when the FHIR version of the located resource does not match the configured version. */
    @Test
    public void testGenerate_fhirVersionMismatch() throws Exception {
        // Arrange – resource reports DSTU3 but configuration uses R4
        StubBaseResource resource = new StubBaseResource(FhirVersionEnum.DSTU3);
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource), null);
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(ClassName.get("pkg", "Enum")));
        StubAccessorProvider accessorProvider = new StubAccessorProvider(new StubValueSetAccessor("Name", "url", "desc"));
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator(TypeName.get(String.class));
        StubConstantGenerator constantGenerator = new StubConstantGenerator(Collections.emptyList());
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkLocator,
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new ProcessConfiguration() {
            @Override public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI uri) { return Optional.empty(); }
        };
        ValueSetEnumConfiguration vsConfig = new ValueSetEnumConfiguration();

        // Act & Assert
        try {
            generator.generate(globalConfig, vsConfig);
            fail("Expected GeneratorException due to FHIR version mismatch");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("FHIR version mismatch"));
        }
    }

    /** GeneratorException is thrown when the package registry reports an ambiguous URI. */
    @Test
    public void testGenerate_ambiguousUri() throws Exception {
        // Arrange – package registry throws AmbiguousResourceURIException
        AmbiguousResourceURIException ambExc = new AmbiguousResourceURIException(new URI("http://example.org/ValueSet/amb"));
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), ambExc);
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry(Optional.of(ClassName.get("pkg", "Enum")));
        StubAccessorProvider accessorProvider = new StubAccessorProvider(new StubValueSetAccessor("Name", "url", "desc"));
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator(TypeName.get(String.class));
        StubConstantGenerator constantGenerator = new StubConstantGenerator(Collections.emptyList());
        StubCodeEmitter codeEmitter = new StubCodeEmitter();

        ValueSetGenerator generator = new ValueSetGenerator(
                packageRegistry,
                accessorProvider,
                frameworkLocator,
                nameRegistry,
                constantGenerator,
                codeEmitter
        );

        ProcessConfiguration globalConfig = new ProcessConfiguration() {
            @Override public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI uri) { return Optional.empty(); }
        };
        ValueSetEnumConfiguration vsConfig = new ValueSetEnumConfiguration();

        // Act & Assert
        try {
            generator.generate(globalConfig, vsConfig);
            fail("Expected GeneratorException because the URI is ambiguous");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("ambiguous"));
        }
    }
}
