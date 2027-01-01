package de.fhlintstone.generator.structuredefinition.intermediate;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class TypeInformationBuilderTest {

    private TypeInformationBuilder builder;
    private StubPackageRegistry packageRegistry;
    private StubAccessorProvider accessorProvider;
    private StubFrameworkTypeLocator frameworkTypeLocator;
    private StubGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private StubStructureDefinitionIntrospector introspector;
    private StubElementTreeBuilder elementTreeBuilder;

    @Before
    public void setUp() {
        packageRegistry = new StubPackageRegistry();
        accessorProvider = new StubAccessorProvider();
        frameworkTypeLocator = new StubFrameworkTypeLocator();
        generatedTypeNameRegistry = new StubGeneratedTypeNameRegistry();
        introspector = new StubStructureDefinitionIntrospector();
        elementTreeBuilder = new StubElementTreeBuilder();

        builder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                generatedTypeNameRegistry,
                introspector,
                elementTreeBuilder);
    }

    /*** PUBLIC METHOD TESTS ***/

    /**
     * If the dependency node reports a resource type other than STRUCTURE_DEFINITION,
     * buildTypeInformation must throw a GeneratorException.
     */
    @Test(expected = GeneratorException.class)
    public void testBuildTypeInformationUnsupportedResourceType() throws Exception {
        StubDependencyNode node = new StubDependencyNode(
                URI.create("urn:example:unknown"),
                Optional.empty(),
                Optional.of(FhirResourceType.CODE_SYSTEM), // not STRUCTURE_DEFINITION
                Optional.empty());

        builder.buildTypeInformation(new StubProcessConfiguration(), node);
    }

    /**
     * If the resource cannot be resolved (package registry returns empty) the method
     * must throw a GeneratorException.
     */
    @Test(expected = GeneratorException.class)
    public void testBuildTypeInformationResourceNotResolved() throws Exception {
        StubDependencyNode node = new StubDependencyNode(
                URI.create("urn:example:unresolvable"),
                Optional.empty(),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.empty());

        // packageRegistry will return empty for this URI
        builder.buildTypeInformation(new StubProcessConfiguration(), node);
    }

    /**
     * Happy‑path test: a resolvable StructureDefinition with resource type
     * STRUCTURE_DEFINITION. The stubbed accessors return enough data for the
     * builder to reach the “simple extension” branch (which does not generate a
     * class). The method should return a non‑empty Optional.
     */
    @Test
    public void testBuildTypeInformationSimpleExtension() throws Exception {
        // Prepare a dummy resource that the package registry will return
        DummyBaseResource dummyResource = new DummyBaseResource();
        packageRegistry.registerResource(URI.create("urn:example:simple"), dummyResource);

        // Dependency node points to the URI we just registered
        StubDependencyNode node = new StubDependencyNode(
                URI.create("urn:example:simple"),
                Optional.empty(),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                Optional.empty());

        // The introspector will declare the StructureDefinition as a SIMPLE extension
        introspector.setNextExtensionType(ExtensionType.SIMPLE);

        Optional<ITypeInformation> result = builder.buildTypeInformation(new StubProcessConfiguration(), node);
        assertTrue("Result should be present", result.isPresent());
        ITypeInformation info = result.get();
        assertFalse("Simple extensions are not generated", info.isGenerated());
        assertEquals("Extension type name must match the framework's extension type",
                frameworkTypeLocator.getExtensionType(),
                info.getTypeName());
    }

    /*** PRIVATE METHOD EDGE‑CASE TESTS (accessed via reflection) ***/

    /**
     * mapMinCardinality must throw a GeneratorException when the element does not
     * provide a min value.
     */
    @Test(expected = GeneratorException.class)
    public void testMapMinCardinalityMissingMin() throws Exception {
        Method method = TypeInformationBuilder.class.getDeclaredMethod("mapMinCardinality", IElementDefinitionAccessor.class);
        method.setAccessible(true);
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor(Optional.empty(), Optional.of("1"));
        method.invoke(builder, element);
    }

    /**
     * mapMaxCardinality must throw a GeneratorException when the max value is not
     * a number and not "*".
     */
    @Test(expected = GeneratorException.class)
    public void testMapMaxCardinalityInvalidMax() throws Exception {
        Method method = TypeInformationBuilder.class.getDeclaredMethod("mapMaxCardinality", IElementDefinitionAccessor.class);
        method.setAccessible(true);
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor(Optional.of("invalid"), Optional.empty());
        method.invoke(builder, element);
    }

    /**
     * mapFhirNameToAttributeName must correctly handle Java keywords by prefixing
     * an underscore.
     */
    @Test
    public void testMapFhirNameToAttributeNameKeyword() throws Exception {
        Method method = TypeInformationBuilder.class.getDeclaredMethod("mapFhirNameToAttributeName", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(builder, "class");
        assertEquals("_class", result);
    }

    /**
     * mapFhirNameToAttributeName must reject names that cannot be turned into a
     * valid Java identifier.
     */
    @Test(expected = GeneratorException.class)
    public void testMapFhirNameToAttributeNameInvalid() throws Exception {
        Method method = TypeInformationBuilder.class.getDeclaredMethod("mapFhirNameToAttributeName", String.class);
        method.setAccessible(true);
        // "123invalid" cannot be turned into a valid identifier after the conversion steps
        method.invoke(builder, "123invalid");
    }

    /*** STUB IMPLEMENTATIONS ***/

    /** Simple stub for IBaseResource (no methods required for the tests). */
    private static class DummyBaseResource implements org.hl7.fhir.instance.model.api.IBaseResource {
        // No behaviour needed
    }

    /** Stub for IPackageRegistry – only the methods used by the builder are implemented. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();

        void registerResource(URI uri, IBaseResource resource) {
            resources.put(uri, resource);
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            // Not needed for current tests
            return Optional.empty();
        }

        // All other methods throw UnsupportedOperationException – they are never called in the test suite.
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public IFhirPackage register(java.io.File packageFile) throws de.fhlintstone.packages.PackageFileException { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public com.google.common.collect.ImmutableList<String> getUnmetPackageDependencies() { throw new UnsupportedOperationException(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { throw new UnsupportedOperationException(); }
    }

    /** Stub for IAccessorProvider – returns a minimal StructureDefinition accessor. */
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override
        public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            return new StubStructureDefinitionAccessor();
        }

        @Override
        public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) {
            return new StubStructureDefinitionAccessor();
        }

        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(URI uri) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) { throw new UnsupportedOperationException(); }
    }

    /** Minimal StructureDefinition accessor used by the builder. */
    private static class StubStructureDefinitionAccessor implements IStructureDefinitionAccessor {
        @Override public Optional<String> getName() { return Optional.of("TestStructure"); }
        @Override public Optional<String> getUrl() { return Optional.of("http://example.org/StructureDefinition/Test"); }
        @Override public Optional<String> getDescription() { return Optional.of("Test description"); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.of("BaseDefinition"); }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return Optional.empty(); }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getExtensions() { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableList<IExtensionAccessor> getModifierExtensions() { return com.google.common.collect.ImmutableList.of(); }
        // IMetadataResourceAccessor methods (none required for the tests)
    }

    /** Stub for IFrameworkTypeLocator – returns generic values sufficient for the tests. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return com.google.common.collect.ImmutableList.of(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return com.google.common.collect.ImmutableList.of(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return TypeName.bestGuess("java.lang.String"); }
        @Override public TypeName getConfigurationType() { return TypeName.bestGuess("Configuration"); }
        @Override public TypeName getBackboneElementType() { return TypeName.bestGuess("BackboneElement"); }
        @Override public TypeName getExtensionType() { return TypeName.bestGuess("Extension"); }
        @Override public TypeName getBaseType() { return TypeName.bestGuess("Base"); }
        @Override public TypeName getGenericType() { return TypeName.bestGuess("Object"); }
        @Override public TypeName getCodingType() { return TypeName.bestGuess("Coding"); }
        @Override public TypeName getPropertyType() { return TypeName.bestGuess("Property"); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws java.net.URISyntaxException { return new URI(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws java.net.URISyntaxException { return new URI(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub for IGeneratedTypeNameRegistry – returns dummy class names. */
    private static class StubGeneratedTypeNameRegistry implements IGeneratedTypeNameRegistry {
        @Override public void setConfiguration(ProcessConfiguration configuration) { }
        @Override public Optional<com.palantir.javapoet.ClassName> getEnumName(URI valueSetURI) { return Optional.empty(); }
        @Override public Optional<com.palantir.javapoet.ClassName> getClassName(URI structureDefinitionURI) { return Optional.of(com.palantir.javapoet.ClassName.bestGuess("GeneratedClass")); }
        @Override public Optional<com.palantir.javapoet.ClassName> getNestedClassName(URI parentURI, String elementId) { return Optional.of(com.palantir.javapoet.ClassName.bestGuess("Nested"+elementId)); }
    }

    /** Stub for IStructureDefinitionIntrospector – configurable ExtensionType. */
    private static class StubStructureDefinitionIntrospector implements IStructureDefinitionIntrospector {
        private ExtensionType nextExtensionType = ExtensionType.NONE;

        void setNextExtensionType(ExtensionType type) {
            this.nextExtensionType = type;
        }

        @Override public ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) { return nextExtensionType; }
        @Override public Optional<ClassAnnotation> getClassAnnotationForFrameworkType(TypeName frameworkType) { return Optional.of(ClassAnnotation.DATATYPE); }
        @Override public Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition) { return Optional.of(ClassAnnotation.RESOURCE); }
        @Override public boolean isDerivedFromPrimitiveType(IElementDefinitionAccessor elementDefinition) { return false; }
    }

    /** Stub for IElementTreeBuilder – returns an empty element tree (not used in the current tests). */
    private static class StubElementTreeBuilder implements IElementTreeBuilder {
        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition) {
            return new StubElementTree();
        }
        @Override public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure) {
            return new StubElementTree();
        }
    }

    /** Very small element tree implementation – only the methods required by the builder are present. */
    private static class StubElementTree implements IElementTree {
        @Override public IStructureDefinitionAccessor getStructureDefinition() { return new StubStructureDefinitionAccessor(); }
        @Override public Optional<IStructureDefinitionAccessor> getBaseStructureDefinition() { return Optional.empty(); }
        @Override public IElementTreeNode getRootNode() { return new StubElementTreeNode("root", null); }
        @Override public IElementTreeNode getNode(IElementDefinitionAccessor element) { throw new IllegalArgumentException(); }
        @Override public Optional<IElementTreeNode> getNode(String id) { return Optional.empty(); }
        @Override public java.util.Iterator<IElementTreeNode> iterator() { return Collections.emptyIterator(); }
    }

    /** Simple node implementation – only the fields used by the builder are needed. */
    private static class StubElementTreeNode implements IElementTreeNode {
        private final String id;
        private final IElementTreeNode parent;
        StubElementTreeNode(String id, IElementTreeNode parent) { this.id = id; this.parent = parent; }

        @Override public IElementTree getTree() { return new StubElementTree(); }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return id; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return new StubElementDefinitionAccessor(Optional.of("0"), Optional.of("1")); }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return ElementBaseRelationship.ADDED; }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.ofNullable(parent); }
        @Override public boolean hasChildren() { return false; }
        @Override public com.google.common.collect.ImmutableList<IElementTreeNode> getChildren() { return com.google.common.collect.ImmutableList.of(); }
        @Override public Optional<IElementTreeNode> getChild(String localName) { return Optional.empty(); }
        @Override public boolean hasSlices() { return false; }
        @Override public com.google.common.collect.ImmutableList<IElementTreeNode> getSlices() { return com.google.common.collect.ImmutableList.of(); }
        @Override public Optional<IElementTreeNode> getSlice(String name) { return Optional.empty(); }
    }

    /** Stub element definition accessor – allows us to control min / max values for the private tests. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final Optional<String> max;
        private final Optional<Integer> min;

        StubElementDefinitionAccessor(Optional<String> max, Optional<Integer> min) {
            this.max = max;
            this.min = min;
        }

        @Override public Optional<String> getMax() { return max; }
        @Override public Optional<Integer> getMin() { return min; }

        // The remaining methods are not required for the tests and therefore return empty / defaults.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IElementTypeRefComponentAccessor> getType() { return com.google.common.collect.ImmutableList.of(); }
    }

    /** Stub dependency node – all fields are configurable via constructor. */
    private static class StubDependencyNode implements IDependencyNode {
        private final URI uri;
        private final Optional<org.hl7.fhir.instance.model.api.IBaseResource> resource;
        private final Optional<FhirResourceType> resourceType;
        private final Optional<TypeName> frameworkType;

        StubDependencyNode(URI uri,
                           Optional<org.hl7.fhir.instance.model.api.IBaseResource> resource,
                           Optional<FhirResourceType> resourceType,
                           Optional<TypeName> frameworkType) {
            this.uri = uri;
            this.resource = resource;
            this.resourceType = resourceType;
            this.frameworkType = frameworkType;
        }

        @Override public URI getResourceURI() { return uri; }
        @Override public Optional<org.hl7.fhir.instance.model.api.IBaseResource> getResource() { return resource; }
        @Override public Optional<FhirResourceType> getResourceType() { return resourceType; }
        @Override public Optional<TypeName> getFrameworkType() { return frameworkType; }
    }

    /** Stub process configuration – returns empty for any URI (no class configuration). */
    private static class StubProcessConfiguration extends ProcessConfiguration {
        @Override public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI) {
            return Optional.empty();
        }
    }
}
