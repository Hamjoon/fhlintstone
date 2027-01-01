package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.accessors.implementations.TypeLocatorException;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

public class TypeInformationBuilderTest {

    /*** ----------------------------------------------------------------------
     *  Minimal stub implementations for the many interfaces used by
     *  TypeInformationBuilder.  They return fixed values that allow the
     *  public method buildTypeInformation() to exercise the different
     *  branches without needing the full FHIR implementation.
     *  -------------------------------------------------------------------*/

    /** Stub for IBaseResource – no behaviour required. */
    private static class StubBaseResource implements de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource {}

    /** Stub for IStructureDefinitionAccessor. */
    private static class StubStructureDefinitionAccessor implements de.fhlintstone.accessors.model.IStructureDefinitionAccessor {
        private final Optional<String> name;
        private final Optional<String> url;
        private final Optional<String> description;
        private final Optional<String> baseDefinition;
        private final Optional<de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor> snapshot;

        StubStructureDefinitionAccessor(Optional<String> name,
                                        Optional<String> url,
                                        Optional<String> description,
                                        Optional<String> baseDefinition,
                                        Optional<de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor> snapshot) {
            this.name = name;
            this.url = url;
            this.description = description;
            this.baseDefinition = baseDefinition;
            this.snapshot = snapshot;
        }

        @Override public Optional<String> getName() { return name; }
        @Override public Optional<String> getUrl() { return url; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return baseDefinition; }
        @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return snapshot; }
        @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public java.util.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getExtensions() { return java.util.ImmutableList.of(); }
        @Override public java.util.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getModifierExtensions() { return java.util.ImmutableList.of(); }
        // IMetadataResourceAccessor methods (inherited)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public java.util.ImmutableList<de.fhlintstone.accessors.model.IContactDetailAccessor> getContact() { return java.util.ImmutableList.of(); }
        @Override public Optional<String> getDescription() { return description; }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public Optional<String> getFhirVersion() { return Optional.empty(); }
        @Override public Optional<String> getKind() { return Optional.empty(); }
        @Override public Optional<String> getAbstract() { return Optional.empty(); }
        @Override public Optional<String> getContextType() { return Optional.empty(); }
        @Override public java.util.ImmutableList<String> getContext() { return java.util.ImmutableList.of(); }
        @Override public Optional<String> getBaseDefinition() { return baseDefinition; }
        @Override public Optional<String> getDerivation() { return Optional.empty(); }
        @Override public java.util.ImmutableList<de.fhlintstone.accessors.model.IElementDefinitionAccessor> getDifferentialElement() { return java.util.ImmutableList.of(); }
        @Override public java.util.ImmutableList<de.fhlintstone.accessors.model.IElementDefinitionAccessor> getSnapshotElement() { return java.util.ImmutableList.of(); }
    }

    /** Stub for IDependencyNode. */
    private static class StubDependencyNode implements IDependencyNode {
        private final URI uri;
        private final Optional<StubBaseResource> resource;
        private final Optional<FhirResourceType> resourceType;
        private final Optional<com.palantir.javapoet.TypeName> frameworkType;

        StubDependencyNode(URI uri,
                           Optional<StubBaseResource> resource,
                           Optional<FhirResourceType> resourceType,
                           Optional<com.palantir.javapoet.TypeName> frameworkType) {
            this.uri = uri;
            this.resource = resource;
            this.resourceType = resourceType;
            this.frameworkType = frameworkType;
        }

        @Override public URI getResourceURI() { return uri; }
        @Override public Optional<de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource> getResource() { return resource.map(r -> r); }
        @Override public Optional<FhirResourceType> getResourceType() { return resourceType; }
        @Override public Optional<com.palantir.javapoet.TypeName> getFrameworkType() { return frameworkType; }
    }

    /** Stub for IPackageRegistry – only getUniqueResource(URI) is needed. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Optional<StubBaseResource> resourceToReturn;

        StubPackageRegistry(Optional<StubBaseResource> resourceToReturn) {
            this.resourceToReturn = resourceToReturn;
        }

        @Override public void clear() {}
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource> getResources(FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource> getResources(URI resourceURI) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return com.google.common.collect.ImmutableList.of(); }
        @Override public Optional<de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return resourceToReturn.map(r -> r);
        }
        @Override public Optional<de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return com.google.common.collect.ImmutableList.of(); }
        @Override public Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /** Stub for IAccessorProvider – only provideStructureDefinitionAccessor(resource) is needed. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final StubStructureDefinitionAccessor accessorToReturn;

        StubAccessorProvider(StubStructureDefinitionAccessor accessorToReturn) {
            this.accessorToReturn = accessorToReturn;
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource resource) {
            return accessorToReturn;
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException {
            return accessorToReturn;
        }

        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(de.fhlintstone.generator.structuredefinition.intermediate.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws de.fhlintstone.accessors.UnresolvableURIException { return null; }
    }

    /** Stub for IStructureDefinitionIntrospector – only getExtensionType is required for the tests. */
    private static class StubStructureDefinitionIntrospector implements IStructureDefinitionIntrospector {
        private final ExtensionType extensionTypeToReturn;

        StubStructureDefinitionIntrospector(ExtensionType extensionTypeToReturn) {
            this.extensionTypeToReturn = extensionTypeToReturn;
        }

        @Override public ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException {
            return extensionTypeToReturn;
        }

        @Override public java.util.Optional<ClassAnnotation> getClassAnnotationForFrameworkType(com.palantir.javapoet.TypeName frameworkType) { return java.util.Optional.empty(); }
        @Override public java.util.Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition) throws GeneratorException { return java.util.Optional.empty(); }
        @Override public boolean isDerivedFromPrimitiveType(de.fhlintstone.accessors.model.IElementDefinitionAccessor elementDefinition) throws GeneratorException { return false; }
    }

    /** Stub for IGeneratedTypeNameRegistry – not used in the three tests, return empty. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        @Override public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException {}
        @Override public java.util.Optional<com.palantir.javapoet.ClassName> getEnumName(URI valueSetURI) { return java.util.Optional.empty(); }
        @Override public java.util.Optional<com.palantir.javapoet.ClassName> getClassName(URI structureDefinitionURI) { return java.util.Optional.empty(); }
        @Override public java.util.Optional<com.palantir.javapoet.ClassName> getNestedClassName(URI parentURI, String elementId) { return java.util.Optional.empty(); }
    }

    /** Stub for IFrameworkTypeLocator – not used in the three tests, return defaults. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public java.util.Optional<com.palantir.javapoet.TypeName> determineType(URI resourceURI) { return java.util.Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element) throws TypeLocatorException { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(de.fhlintstone.accessors.model.IElementDefinitionAccessor element, java.util.function.Function<URI, java.util.Optional<com.palantir.javapoet.TypeName>> preferredTypeMapper) throws TypeLocatorException { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.palantir.javapoet.TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { return null; }
        @Override public com.palantir.javapoet.TypeName getConfigurationType() { return null; }
        @Override public com.palantir.javapoet.TypeName getBackboneElementType() { return null; }
        @Override public com.palantir.javapoet.TypeName getExtensionType() { return null; }
        @Override public com.palantir.javapoet.TypeName getBaseType() { return null; }
        @Override public com.palantir.javapoet.TypeName getGenericType() { return null; }
        @Override public com.palantir.javapoet.TypeName getCodingType() { return null; }
        @Override public com.palantir.javapoet.TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(com.palantir.javapoet.TypeName type) { return false; }
        @Override public java.util.Optional<String> getBaseCastingMethod(com.palantir.javapoet.TypeName targetType) { return java.util.Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws java.net.URISyntaxException { return new URI(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws java.net.URISyntaxException { return new URI(reference); }
        @Override public java.util.Optional<com.palantir.javapoet.TypeName> determinePrimitiveType(com.palantir.javapoet.TypeName frameworkType) { return java.util.Optional.empty(); }
    }

    /** Stub for IElementTreeBuilder – not used in these tests. */
    private static class StubElementTreeBuilder implements IElementTreeBuilder {
        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition) { return null; }
        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure) { return null; }
    }

    /** Stub for ProcessConfiguration – only getStructureDefinition(URI) is used. */
    private static class StubProcessConfiguration extends ProcessConfiguration {
        private final java.util.Optional<StructureDefinitionClassConfiguration> configToReturn;

        StubProcessConfiguration(java.util.Optional<StructureDefinitionClassConfiguration> configToReturn) {
            this.configToReturn = configToReturn;
        }

        @Override public java.util.Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI) {
            return configToReturn;
        }
    }

    /*** ----------------------------------------------------------------------
     *  1. Constructor test – simple instantiation.
     *  -------------------------------------------------------------------*/

    @Test
    public void testConstructorCreatesInstance() {
        TypeInformationBuilder builder = new TypeInformationBuilder(
                new StubPackageRegistry(Optional.empty()),
                new StubAccessorProvider(null),
                new StubFrameworkTypeLocator(),
                new StubGeneratedTypeNameRegistry(),
                new StubStructureDefinitionIntrospector(ExtensionType.NONE),
                new StubElementTreeBuilder()
        );
        assertNotNull(builder);
    }

    /*** ----------------------------------------------------------------------
     *  2. Resource cannot be resolved – should throw GeneratorException.
     *  -------------------------------------------------------------------*/

    @Test
    public void testBuildTypeInformation_UnresolvableResource_ThrowsException() {
        // PackageRegistry will return empty → resource unresolved.
        IPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty());

        // Minimal stubs – they will never be invoked because resolution fails first.
        IAccessorProvider accessorProvider = new StubAccessorProvider(null);
        IFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        IGeneratedTypeNameRegistry generatedTypeNameRegistry = new StubGeneratedTypeNameRegistry();
        IStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector(ExtensionType.NONE);
        IElementTreeBuilder elementTreeBuilder = new StubElementTreeBuilder();

        TypeInformationBuilder builder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                introspector,
                elementTreeBuilder
        );

        URI uri = URI.create("urn:test:nonexistent");
        IDependencyNode node = new StubDependencyNode(uri, Optional.empty(),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.empty());

        ProcessConfiguration config = new StubProcessConfiguration(java.util.Optional.empty());

        try {
            builder.buildTypeInformation(config, node);
            fail("Expected GeneratorException to be thrown");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("Resource " + uri + " can not be resolved"));
        }
    }

    /*** ----------------------------------------------------------------------
     *  3. Resource resolved but type is not StructureDefinition – should throw.
     *  -------------------------------------------------------------------*/

    @Test
    public void testBuildTypeInformation_UnsupportedResourceType_ThrowsException() throws Exception {
        // Create a stub resource that will be returned by the package registry.
        StubBaseResource resource = new StubBaseResource();

        // Package registry returns the stub resource.
        IPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource));

        // Accessor that returns a minimal StructureDefinitionAccessor (snapshot empty – not used here).
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                Optional.of("TestSD"), Optional.of("http://example.org/TestSD"),
                Optional.empty(), Optional.empty(), Optional.empty());

        IAccessorProvider accessorProvider = new StubAccessorProvider(accessor);
        IFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        IGeneratedTypeNameRegistry generatedTypeNameRegistry = new StubGeneratedTypeNameRegistry();
        IStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector(ExtensionType.NONE);
        IElementTreeBuilder elementTreeBuilder = new StubElementTreeBuilder();

        TypeInformationBuilder builder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                introspector,
                elementTreeBuilder
        );

        // Dependency node reports a different resource type (e.g., VALUE_SET)
        IDependencyNode node = new StubDependencyNode(
                URI.create("urn:test:sd"),
                Optional.of(resource),
                Optional.of(FhirResourceType.VALUE_SET),   // NOT STRUCTURE_DEFINITION
                Optional.empty()
        );

        ProcessConfiguration config = new StubProcessConfiguration(java.util.Optional.empty());

        try {
            builder.buildTypeInformation(config, node);
            fail("Expected GeneratorException due to unsupported resource type");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("unsupported resource type"));
        }
    }

    /*** ----------------------------------------------------------------------
     *  4. Resource resolved, correct type, but no configuration entry – should
     *     return Optional.empty (no class generated).
     *  -------------------------------------------------------------------*/

    @Test
    public void testBuildTypeInformation_NoConfiguration_ReturnsEmpty() throws Exception {
        // Stub resource.
        StubBaseResource resource = new StubBaseResource();

        // Package registry returns the resource.
        IPackageRegistry packageRegistry = new StubPackageRegistry(Optional.of(resource));

        // Stub accessor – snapshot empty is fine because we never reach framework‑type handling.
        StubStructureDefinitionAccessor accessor = new StubStructureDefinitionAccessor(
                Optional.of("TestSD"), Optional.of("http://example.org/TestSD"),
                Optional.empty(), Optional.empty(), Optional.empty());

        IAccessorProvider accessorProvider = new StubAccessorProvider(accessor);
        IFrameworkTypeLocator frameworkTypeLocator = new StubFrameworkTypeLocator();
        IGeneratedTypeNameRegistry generatedTypeNameRegistry = new StubGeneratedTypeNameRegistry();

        // Introspector reports that this is not an extension.
        IStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector(ExtensionType.NONE);

        IElementTreeBuilder elementTreeBuilder = new StubElementTreeBuilder();

        TypeInformationBuilder builder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                introspector,
                elementTreeBuilder
        );

        IDependencyNode node = new StubDependencyNode(
                URI.create("urn:test:sd"),
                Optional.of(resource),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.empty()
        );

        // ProcessConfiguration returns empty → no class configuration.
        ProcessConfiguration config = new StubProcessConfiguration(java.util.Optional.empty());

        Optional<ITypeInformation> result = builder.buildTypeInformation(config, node);
        assertNotNull(result);
        assertFalse("Expected empty Optional when no configuration is present", result.isPresent());
    }
}
