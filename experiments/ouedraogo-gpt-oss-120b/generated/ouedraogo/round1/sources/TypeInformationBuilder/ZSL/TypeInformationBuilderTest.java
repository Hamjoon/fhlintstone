package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.MappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.utilities.StringUtilities;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Collections;
import java.util.Optional;
import static org.junit.Assert.*;

public class TypeInformationBuilderTest {

    /* -------------------------------------------------------------
     *  Simple stub implementations for the many interfaces used by
     *  TypeInformationBuilder.  They provide only the behaviour needed
     *  for the unit‑tests below.
     *  ------------------------------------------------------------- */

    private static class DummyBaseResource implements IBaseResource {
        // No methods – IBaseResource is a marker interface in the test context.
    }

    private static class StubDependencyNode implements IDependencyNode {
        private final URI uri;
        private final Optional<IBaseResource> resource;
        private final Optional<FhirResourceType> resourceType;
        private final Optional<com.palantir.javapoet.TypeName> frameworkType;

        StubDependencyNode(URI uri,
                           Optional<IBaseResource> resource,
                           Optional<FhirResourceType> resourceType,
                           Optional<com.palantir.javapoet.TypeName> frameworkType) {
            this.uri = uri;
            this.resource = resource;
            this.resourceType = resourceType;
            this.frameworkType = frameworkType;
        }

        @Override public URI getResourceURI() { return uri; }
        @Override public Optional<IBaseResource> getResource() { return resource; }
        @Override public Optional<FhirResourceType> getResourceType() { return resourceType; }
        @Override public Optional<com.palantir.javapoet.TypeName> getFrameworkType() { return frameworkType; }
    }

    private static class StubPackageRegistry implements IPackageRegistry {
        private final Optional<IBaseResource> resourceToReturn;
        private final boolean throwAmbiguous;

        StubPackageRegistry(Optional<IBaseResource> resourceToReturn, boolean throwAmbiguous) {
            this.resourceToReturn = resourceToReturn;
            this.throwAmbiguous = throwAmbiguous;
        }

        @Override public void clear() {}
        @Override public de.fhlintstone.packages.IFhirPackage register(java.io.File packageFile) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(de.fhlintstone.packages.IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, de.fhlintstone.packages.IFhirPackage fhirPackage) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { return null; }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return null; }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return resourceToReturn;
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { return null; }
        @Override public Optional<de.fhlintstone.packages.IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    private static class StubAccessorProvider implements IAccessorProvider {
        private final IStructureDefinitionAccessor accessorToReturn;

        StubAccessorProvider(IStructureDefinitionAccessor accessorToReturn) {
            this.accessorToReturn = accessorToReturn;
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return accessorToReturn; }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) { return accessorToReturn; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(URI uri) { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) { return null; }
    }

    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        private final String name;
        private final String url;
        private final String baseDefinition;

        StubStructureDefinitionAccessor(String name, String url, String baseDefinition) {
            this.name = name;
            this.url = url;
            this.baseDefinition = baseDefinition;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.ofNullable(baseDefinition); }
        @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getExtensions() { return null; }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getModifierExtensions() { return null; }

        // IMetadataResourceAccessor methods (inherited)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IContactDetailAccessor> getContact() { return null; }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public Optional<String> getKeyword() { return Optional.empty(); }
        @Override public Optional<String> getFhirVersion() { return Optional.empty(); }
        @Override public Optional<String> getMapping() { return Optional.empty(); }
    }

    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<com.palantir.javapoet.TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException { return com.google.common.collect.ImmutableSet.of(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<com.palantir.javapoet.TypeName>> preferredTypeMapper) throws TypeLocatorException { return com.google.common.collect.ImmutableSet.of(); }
        @Override public com.palantir.javapoet.TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { return null; }
        @Override public com.palantir.javapoet.TypeName getConfigurationType() { return null; }
        @Override public com.palantir.javapoet.TypeName getBackboneElementType() { return com.palantir.javapoet.TypeName.get(java.lang.Object.class); }
        @Override public com.palantir.javapoet.TypeName getExtensionType() { return com.palantir.javapoet.TypeName.get(java.lang.Object.class); }
        @Override public com.palantir.javapoet.TypeName getBaseType() { return null; }
        @Override public com.palantir.javapoet.TypeName getGenericType() { return com.palantir.javapoet.TypeName.get(java.lang.Object.class); }
        @Override public com.palantir.javapoet.TypeName getCodingType() { return null; }
        @Override public com.palantir.javapoet.TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(com.palantir.javapoet.TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(com.palantir.javapoet.TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return URI.create(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return URI.create(reference); }
        @Override public Optional<com.palantir.javapoet.TypeName> determinePrimitiveType(com.palantir.javapoet.TypeName frameworkType) { return Optional.empty(); }
    }

    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        @Override public void setConfiguration(ProcessConfiguration configuration) {}
        @Override public Optional<com.palantir.javapoet.ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<com.palantir.javapoet.ClassName> getClassName(URI structureDefinitionURI) { return Optional.empty(); }
        @Override public Optional<com.palantir.javapoet.ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.empty(); }
    }

    private static class StubStructureDefinitionIntrospector implements IStructureDefinitionIntrospector {
        @Override public ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) { return ExtensionType.NONE; }
        @Override public Optional<ClassAnnotation> getClassAnnotationForFrameworkType(com.palantir.javapoet.TypeName frameworkType) { return Optional.empty(); }
        @Override public Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition) { return Optional.empty(); }
        @Override public boolean isDerivedFromPrimitiveType(de.fhlintstone.accessors.model.IElementDefinitionAccessor elementDefinition) { return false; }
    }

    private static class StubElementTreeBuilder implements IElementTreeBuilder {
        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition) { return null; }
        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure) { return null; }
    }

    /* -------------------------------------------------------------
     *  Helper to invoke private methods via reflection.
     *  ------------------------------------------------------------- */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* -------------------------------------------------------------
     *  Test cases
     *  ------------------------------------------------------------- */

    @Test
    public void testBuildTypeInformation_WithPresentResource_ReturnsEmptyWhenNoConfiguration() throws Exception {
        // Arrange
        URI sdUri = new URI("http://example.org/StructureDefinition/Test");
        DummyBaseResource dummy = new DummyBaseResource();
        StubDependencyNode node = new StubDependencyNode(
                sdUri,
                Optional.of(dummy),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.empty());

        // Minimal stubs – they will never be consulted because the configuration is empty.
        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubAccessorProvider accessorProvider = new StubAccessorProvider(new StubStructureDefinitionAccessor("Test", sdUri.toString(), null));
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator();
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry();
        StubStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector();
        StubElementTreeBuilder elementTreeBuilder = new StubElementTreeBuilder();

        TypeInformationBuilder builder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkLocator,
                nameRegistry,
                introspector,
                elementTreeBuilder);

        ProcessConfiguration config = new ProcessConfiguration(); // assume default ctor

        // Act
        Optional<ITypeInformation> result = builder.buildTypeInformation(config, node);

        // Assert – because there is no class configuration, the builder should log a warning and return empty.
        assertFalse("Expected empty Optional when no class configuration is present", result.isPresent());
    }

    @Test
    public void testBuildTypeInformation_ResourceCannotBeResolved_ThrowsGeneratorException() throws Exception {
        // Arrange: dependency node without a resource and package registry that throws AmbiguousResourceURIException.
        URI sdUri = new URI("http://example.org/StructureDefinition/Unresolvable");
        StubDependencyNode node = new StubDependencyNode(
                sdUri,
                Optional.empty(),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.empty());

        StubPackageRegistry packageRegistry = new StubPackageRegistry(Optional.empty(), true); // will throw
        StubAccessorProvider accessorProvider = new StubAccessorProvider(null);
        StubFrameworkTypeLocator frameworkLocator = new StubFrameworkTypeLocator();
        StubGeneratedTypeNameRegistry nameRegistry = new StubGeneratedTypeNameRegistry();
        StubStructureDefinitionIntrospector introspector = new StubStructureDefinitionIntrospector();
        StubElementTreeBuilder elementTreeBuilder = new StubElementTreeBuilder();

        TypeInformationBuilder builder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkLocator,
                nameRegistry,
                introspector,
                elementTreeBuilder);

        ProcessConfiguration config = new ProcessConfiguration();

        // Act & Assert
        try {
            builder.buildTypeInformation(config, node);
            fail("Expected GeneratorException because the resource cannot be resolved");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("Resource"));
        }
    }

    @Test
    public void testResolveResource_ResourceAlreadyPresent_ReturnsThatResource() throws Exception {
        // Arrange
        URI uri = new URI("http://example.org/StructureDefinition/AlreadyPresent");
        DummyBaseResource dummy = new DummyBaseResource();
        StubDependencyNode node = new StubDependencyNode(uri, Optional.of(dummy), Optional.empty(), Optional.empty());

        StubPackageRegistry dummyRegistry = new StubPackageRegistry(Optional.empty(), false);
        StubAccessorProvider dummyAccessor = new StubAccessorProvider(null);
        StubFrameworkTypeLocator dummyLocator = new StubFrameworkTypeLocator();
        StubGeneratedTypeNameRegistry dummyNameReg = new StubGeneratedTypeNameRegistry();
        StubStructureDefinitionIntrospector dummyIntrospector = new StubStructureDefinitionIntrospector();
        StubElementTreeBuilder dummyTreeBuilder = new StubElementTreeBuilder();

        TypeInformationBuilder builder = new TypeInformationBuilder(
                dummyRegistry,
                dummyAccessor,
                dummyLocator,
                dummyNameReg,
                dummyIntrospector,
                dummyTreeBuilder);

        // Use reflection to call the private resolveResource method.
        Optional<IBaseResource> result = (Optional<IBaseResource>) invokePrivate(
                builder,
                "resolveResource",
                new Class[]{IDependencyNode.class},
                node);

        assertTrue("Resource should be returned unchanged", result.isPresent());
        assertSame("Returned resource must be the same instance supplied by the node", dummy, result.get());
    }

    @Test
    public void testMapMinCardinality_ValidValue() throws Exception {
        // Arrange – stub element definition accessor with min = 2
        IElementDefinitionAccessor minAccessor = new IElementDefinitionAccessor() {
            @Override public Optional<Integer> getMin() { return Optional.of(2); }
            @Override public Optional<String> getMax() { return Optional.empty(); }
            @Override public Optional<String> getId() { return Optional.empty(); }
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor> getType() { return null; }
            // methods from IBackboneTypeAccessor / IMetadataResourceAccessor are not needed for this test
            @Override public Optional<String> getName() { return Optional.empty(); }
            @Override public Optional<String> getUrl() { return Optional.empty(); }
            @Override public Optional<String> getDescription() { return Optional.empty(); }
            @Override public Optional<String> getType() { return Optional.empty(); }
            @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getExtensions() { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getModifierExtensions() { return null; }
        };

        TypeInformationBuilder builder = new TypeInformationBuilder(
                null, null, null, null, null, null);

        // Act
        int result = (int) invokePrivate(
                builder,
                "mapMinCardinality",
                new Class[]{IElementDefinitionAccessor.class},
                minAccessor);

        // Assert
        assertEquals(2, result);
    }

    @Test
    public void testMapMaxCardinality_UnboundedReturnsChildMaxUnlimited() throws Exception {
        // Arrange – stub with max = "*"
        IElementDefinitionAccessor maxAccessor = new IElementDefinitionAccessor() {
            @Override public Optional<Integer> getMin() { return Optional.empty(); }
            @Override public Optional<String> getMax() { return Optional.of("*"); }
            @Override public Optional<String> getId() { return Optional.empty(); }
            @Override public Optional<String> getPath() { return Optional.empty(); }
            @Override public Optional<String> getDefinition() { return Optional.empty(); }
            @Override public Optional<String> getShort() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor> getType() { return null; }
            // other methods not needed for this test
            @Override public Optional<String> getName() { return Optional.empty(); }
            @Override public Optional<String> getUrl() { return Optional.empty(); }
            @Override public Optional<String> getDescription() { return Optional.empty(); }
            @Override public Optional<String> getType() { return Optional.empty(); }
            @Override public Optional<String> getBaseDefinition() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
            @Override public Optional<de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getExtensions() { return null; }
            @Override public com.google.common.collect.ImmutableList<de.fhlintstone.accessors.model.IExtensionAccessor> getModifierExtensions() { return null; }
        };

        TypeInformationBuilder builder = new TypeInformationBuilder(
                null, null, null, null, null, null);

        // Act
        int result = (int) invokePrivate(
                builder,
                "mapMaxCardinality",
                new Class[]{IElementDefinitionAccessor.class},
                maxAccessor);

        // Assert – Child.MAX_UNLIMITED is defined as -1 in HAPI
        assertEquals(org.hl7.fhir.instance.model.api.Child.MAX_UNLIMITED, result);
    }

    @Test
    public void testMapFhirNameToAttributeName_Conversions() throws Exception {
        TypeInformationBuilder builder = new TypeInformationBuilder(
                null, null, null, null, null, null);

        // simple hyphen conversion
        String result1 = (String) invokePrivate(
                builder,
                "mapFhirNameToAttributeName",
                new Class[]{String.class},
                "some-thing");
        assertEquals("someThing", result1);

        // Java keyword handling – "class" becomes "_class"
        String result2 = (String) invokePrivate(
                builder,
                "mapFhirNameToAttributeName",
                new Class[]{String.class},
                "class");
        assertEquals("_class", result2);
    }
}
