
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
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
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link TypeInformationBuilder}.
 */
public class TypeInformationBuilderTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://example.org/StructureDefinition/TestStructure");

    private static final String BASE_DEFINITION = "StructureDefinition/Resource";
    private static final URI BASE_DEFINITION_URI = URI.create(BASE_DEFINITION);

    private static final com.palantir.javapoet.ClassName GENERATED_CLASS_NAME =
            com.palantir.javapoet.ClassName.bestGuess("org.example.MyGeneratedType");

    private static final com.palantir.javapoet.TypeName FRAMEWORK_TYPE =
            com.palantir.javapoet.ClassName.bestGuess("org.hl7.fhir.instance.model.api.IBaseResource");

    private static final com.palantir.javapoet.TypeName STRING_TYPE =
            com.palantir.javapoet.ClassName.bestGuess("java.lang.String");

    private static final com.palantir.javapoet.TypeName EXTENSION_TYPE =
            com.palantir.javapoet.ClassName.bestGuess("org.hl7.fhir.instance.model.api.IBaseExtension");

    private static final com.palantir.javapoet.TypeName BACKBONE_TYPE =
            com.palantir.javapoet.ClassName.bestGuess("org.hl7.fhir.instance.model.api.IBaseBackboneElement");

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IStructureDefinitionIntrospector structureDefinitionIntrospector;
    private IElementTreeBuilder elementTreeBuilder;
    private TypeInformationBuilder typeInformationBuilder;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        this.structureDefinitionIntrospector = Mockito.mock(IStructureDefinitionIntrospector.class);
        this.elementTreeBuilder = Mockito.mock(IElementTreeBuilder.class);
        this.typeInformationBuilder = new TypeInformationBuilder(
                this.packageRegistry,
                this.accessorProvider,
                this.frameworkTypeLocator,
                this.generatedTypeNameRegistry,
                this.structureDefinitionIntrospector,
                this.elementTreeBuilder);
    }

    // ------------------------------------------------------------------------------------------
    // helper methods
    // ------------------------------------------------------------------------------------------

    private org.hl7.fhir.instance.model.api.IBaseResource mockResource() {
        final var resource = Mockito.mock(org.hl7.fhir.instance.model.api.IBaseResource.class);
        Mockito.when(resource.fhirType()).thenReturn("StructureDefinition");
        return resource;
    }

    private IDependencyNode mockDependencyNode(
            final Optional<org.hl7.fhir.instance.model.api.IBaseResource> resource) {
        final var node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(STRUCTURE_DEFINITION_URI);
        Mockito.when(node.getResource()).thenReturn(resource);
        Mockito.when(node.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        Mockito.when(node.getFrameworkType()).thenReturn(Optional.empty());
        return node;
    }

    private IStructureDefinitionAccessor mockStructureDefinitionAccessor(
            final String name, final String url, final Optional<String> baseDefinition) {
        final var accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of("Test description"));
        Mockito.when(accessor.getType()).thenReturn(Optional.of("TestStructure"));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(baseDefinition);
        Mockito.when(accessor.getSnapshot())
                .thenReturn(Optional.of(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class)));
        return accessor;
    }

    private ProcessConfiguration mockEmptyConfiguration() {
        final var configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(Mockito.any())).thenReturn(Optional.empty());
        return configuration;
    }

    private ProcessConfiguration mockConfigurationWithClassConfiguration() {
        final var configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(Mockito.mock(StructureDefinitionClassConfiguration.class)));
        return configuration;
    }

    private IElementTree mockElementTree(
            final IStructureDefinitionAccessor accessor,
            final org.hl7.fhir.instance.model.api.IBaseResource baseResource,
            final IElementTreeNode rootNode)
            throws AmbiguousResourceURIException {
        final var baseAccessor = Mockito.mock(IStructureDefinitionAccessor.class);
        final var elementTree = Mockito.mock(IElementTree.class);
        Mockito.when(this.packageRegistry.getUniqueResource(BASE_DEFINITION_URI))
                .thenReturn(Optional.of(baseResource));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(baseResource)).thenReturn(baseAccessor);
        Mockito.when(this.elementTreeBuilder.buildElementTree(accessor, baseAccessor)).thenReturn(elementTree);
        Mockito.when(elementTree.getRootNode()).thenReturn(rootNode);
        Mockito.when(elementTree.getStructureDefinition()).thenReturn(accessor);
        return elementTree;
    }

    // ------------------------------------------------------------------------------------------
    // resource resolution
    // ------------------------------------------------------------------------------------------

    @Test
    public void testBuildTypeInformationFailsForUnresolvableResource() throws Exception {
        final var node = mockDependencyNode(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI)).thenReturn(Optional.empty());

        try {
            this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);
            fail("Expected a GeneratorException for an unresolvable resource");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("can not be resolved"));
        }
    }

    @Test
    public void testBuildTypeInformationFailsForAmbiguousResourceURI() throws Exception {
        final var node = mockDependencyNode(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenThrow(new AmbiguousResourceURIException(STRUCTURE_DEFINITION_URI));

        try {
            this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);
            fail("Expected a GeneratorException for an ambiguous resource URI");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("can not be resolved"));
        }
    }

    @Test
    public void testBuildTypeInformationFailsForUnsupportedResourceType() throws Exception {
        final var resource = mockResource();
        final var node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(STRUCTURE_DEFINITION_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.of(resource));
        Mockito.when(node.getResourceType()).thenReturn(Optional.of(FhirResourceType.CODE_SYSTEM));
        Mockito.when(node.getFrameworkType()).thenReturn(Optional.empty());

        try {
            this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);
            fail("Expected a GeneratorException for an unsupported resource type");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("unsupported resource type"));
        }
    }

    // ------------------------------------------------------------------------------------------
    // framework types
    // ------------------------------------------------------------------------------------------

    @Test
    public void testBuildTypeInformationForFrameworkType() throws Exception {
        final var resource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));
        Mockito.when(node.getFrameworkType()).thenReturn(Optional.of(FRAMEWORK_TYPE));

        final var accessor =
                mockStructureDefinitionAccessor("FrameworkType", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        final var result = this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse(information.isGenerated());
        assertEquals("FrameworkType", information.getDefinitionName());
        assertEquals(Optional.of("Test description"), information.getDescription());
        assertEquals(FRAMEWORK_TYPE, information.getTypeName());
        assertEquals(STRUCTURE_DEFINITION_URI, information.getResourceURI());
        assertSame(resource, information.getResource());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), information.getClassAnnotation());
        assertTrue(information.getAttributes().isEmpty());
        assertTrue(information.getFixedValues().isEmpty());
        assertTrue(information.getNestedTypes().isEmpty());
    }

    @Test
    public void testBuildTypeInformationFailsForFrameworkTypeWithoutSnapshot() throws Exception {
        final var resource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));
        Mockito.when(node.getFrameworkType()).thenReturn(Optional.of(FRAMEWORK_TYPE));

        final var accessor =
                mockStructureDefinitionAccessor("FrameworkType", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        try {
            this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);
            fail("Expected a GeneratorException for a framework type without snapshot");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("snapshot"));
        }
    }

    // ------------------------------------------------------------------------------------------
    // extensions
    // ------------------------------------------------------------------------------------------

    @Test
    public void testBuildTypeInformationForSimpleExtension() throws Exception {
        final var resource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor = mockStructureDefinitionAccessor("my-simple-extension",
                STRUCTURE_DEFINITION_URI.toString(), Optional.of("StructureDefinition/Extension"));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.SIMPLE);
        Mockito.when(this.frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);

        final var result = this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse(information.isGenerated());
        assertEquals("my-simple-extension", information.getDefinitionName());
        assertEquals(EXTENSION_TYPE, information.getTypeName());
        assertEquals(STRUCTURE_DEFINITION_URI, information.getResourceURI());
        assertSame(resource, information.getResource());
        assertTrue(information.getAttributes().isEmpty());
    }

    @Test
    public void testBuildTypeInformationAssumesNoExtensionIfExtensionTypeIsUndeterminable() throws Exception {
        final var resource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor =
                mockStructureDefinitionAccessor("MyStructure", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor))
                .thenThrow(new GeneratorException("Unable to determine extension type"));

        final var result = this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);

        assertFalse(result.isPresent());
    }

    @Test
    public void testBuildTypeInformationReturnsEmptyIfNoConfigurationExists() throws Exception {
        final var resource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor =
                mockStructureDefinitionAccessor("MyStructure", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);

        final var result = this.typeInformationBuilder.buildTypeInformation(mockEmptyConfiguration(), node);

        assertFalse(result.isPresent());
    }

    @Test
    public void testBuildTypeInformationFailsForComplexExtensionWithoutExtensionElement() throws Exception {
        final var resource = mockResource();
        final var baseResource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor = mockStructureDefinitionAccessor("MyComplexExtension",
                STRUCTURE_DEFINITION_URI.toString(), Optional.of(BASE_DEFINITION));
        final var rootNode = Mockito.mock(IElementTreeNode.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);
        Mockito.when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_TYPE);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any()))
                .thenReturn(Optional.of(GENERATED_CLASS_NAME));
        mockElementTree(accessor, baseResource, rootNode);
        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.empty());

        try {
            this.typeInformationBuilder
                    .buildTypeInformation(mockConfigurationWithClassConfiguration(), node);
            fail("Expected a GeneratorException for a complex extension without Extension.extension element");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("Extension.extension"));
        }
    }

    @Test
    public void testBuildTypeInformationFailsForComplexExtensionSliceWithoutType() throws Exception {
        final var resource = mockResource();
        final var baseResource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor = mockStructureDefinitionAccessor("MyComplexExtension",
                STRUCTURE_DEFINITION_URI.toString(), Optional.of(BASE_DEFINITION));
        final var rootNode = Mockito.mock(IElementTreeNode.class);
        final var extensionNode = Mockito.mock(IElementTreeNode.class);
        final var sliceNode = Mockito.mock(IElementTreeNode.class);
        final var sliceElement = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);
        Mockito.when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_TYPE);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any()))
                .thenReturn(Optional.of(GENERATED_CLASS_NAME));
        mockElementTree(accessor, baseResource, rootNode);

        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices())
                .thenReturn(com.google.common.collect.ImmutableList.of(sliceNode));
        Mockito.when(extensionNode.getSliceName()).thenReturn(Optional.of("mySlice"));
        Mockito.when(sliceNode.getId()).thenReturn("MyComplexExtension.mySlice");
        Mockito.when(sliceNode.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(sliceElement.getType())
                .thenReturn(com.google.common.collect.ImmutableList.<IElementTypeRefComponentAccessor>of());

        try {
            this.typeInformationBuilder
                    .buildTypeInformation(mockConfigurationWithClassConfiguration(), node);
            fail("Expected a GeneratorException for a slice without a type");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("no or multiple type entries"));
        }
    }

    @Test
    public void testBuildTypeInformationFailsForComplexExtensionSliceWithWrongType() throws Exception {
        final var resource = mockResource();
        final var baseResource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor = mockStructureDefinitionAccessor("MyComplexExtension",
                STRUCTURE_DEFINITION_URI.toString(), Optional.of(BASE_DEFINITION));
        final var rootNode = Mockito.mock(IElementTreeNode.class);
        final var extensionNode = Mockito.mock(IElementTreeNode.class);
        final var sliceNode = Mockito.mock(IElementTreeNode.class);
        final var sliceElement = Mockito.mock(IElementDefinitionAccessor.class);
        final var typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);
        Mockito.when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_TYPE);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any()))
                .thenReturn(Optional.of(GENERATED_CLASS_NAME));
        mockElementTree(accessor, baseResource, rootNode);

        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices())
                .thenReturn(com.google.common.collect.ImmutableList.of(sliceNode));
        Mockito.when(extensionNode.getSliceName()).thenReturn(Optional.of("mySlice"));
        Mockito.when(sliceNode.getId()).thenReturn("MyComplexExtension.mySlice");
        Mockito.when(sliceNode.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("string"));
        Mockito.when(sliceElement.getType()).thenReturn(com.google.common.collect.ImmutableList.of(typeRef));

        try {
            this.typeInformationBuilder
                    .buildTypeInformation(mockConfigurationWithClassConfiguration(), node);
            fail("Expected a GeneratorException for a slice with a type other than Extension");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("expected Extension"));
        }
    }

    @Test
    public void testBuildTypeInformationForComplexExtensionWithInlineExtensionSlice() throws Exception {
        final var resource = mockResource();
        final var baseResource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor = mockStructureDefinitionAccessor("MyComplexExtension",
                STRUCTURE_DEFINITION_URI.toString(), Optional.of(BASE_DEFINITION));
        final var rootNode = Mockito.mock(IElementTreeNode.class);
        final var extensionNode = Mockito.mock(IElementTreeNode.class);
        final var sliceNode = Mockito.mock(IElementTreeNode.class);
        final var sliceElement = Mockito.mock(IElementDefinitionAccessor.class);
        final var typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        final var valueNode = Mockito.mock(IElementTreeNode.class);
        final var valueElement = Mockito.mock(IElementDefinitionAccessor.class);
        final var mappedType = Mockito.mock(IMappedType.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);
        Mockito.when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_TYPE);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any()))
                .thenReturn(Optional.of(GENERATED_CLASS_NAME));
        mockElementTree(accessor, baseResource, rootNode);

        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices())
                .thenReturn(com.google.common.collect.ImmutableList.of(sliceNode));
        Mockito.when(extensionNode.getSliceName()).thenReturn(Optional.of("mySlice"));
        Mockito.when(sliceNode.getId()).thenReturn("MyComplexExtension.mySlice");
        Mockito.when(sliceNode.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(sliceElement.getMin()).thenReturn(Optional.of(0));
        Mockito.when(sliceElement.getMax()).thenReturn(Optional.of("1"));
        Mockito.when(sliceElement.getDefinition()).thenReturn(Optional.of("The slice"));
        Mockito.when(sliceElement.getShort()).thenReturn(Optional.of("a slice"));

        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("Extension"));
        Mockito.when(typeRef.getProfile()).thenReturn(com.google.common.collect.ImmutableList.of());
        Mockito.when(sliceElement.getType()).thenReturn(com.google.common.collect.ImmutableList.of(typeRef));

        Mockito.when(sliceNode.getChild("value[x]")).thenReturn(Optional.of(valueNode));
        Mockito.when(valueNode.getSnapshotElement()).thenReturn(valueElement);
        Mockito.when(valueElement.getId()).thenReturn(Optional.of("MyComplexExtension.mySlice.value[x]"));
        Mockito.when(valueElement.getMin()).thenReturn(Optional.of(0));
        Mockito.when(valueElement.getMax()).thenReturn(Optional.of("1"));

        Mockito.when(mappedType.getType()).thenReturn(Optional.of(STRING_TYPE));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(valueElement), Mockito.any()))
                .thenReturn(com.google.common.collect.ImmutableList.of(mappedType));

        final var result = this.typeInformationBuilder
                .buildTypeInformation(mockConfigurationWithClassConfiguration(), node);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertTrue(information.isGenerated());
        assertEquals(GENERATED_CLASS_NAME, information.getTypeName());
        assertEquals(1, information.getAttributes().size());
        assertTrue(information.getFixedValues().isEmpty());
        assertTrue(information.getNestedTypes().isEmpty());
    }

    // ------------------------------------------------------------------------------------------
    // custom structures
    // ------------------------------------------------------------------------------------------

    @Test
    public void testBuildTypeInformationFailsForStructureWithoutBaseDefinition() throws Exception {
        final var resource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor =
                mockStructureDefinitionAccessor("MyStructure", STRUCTURE_DEFINITION_URI.toString(), Optional.empty());
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);

        try {
            this.typeInformationBuilder.buildTypeInformation(mockConfigurationWithClassConfiguration(), node);
            fail("Expected a GeneratorException for a structure without a baseDefinition");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("baseDefinition"));
        }
    }

    @Test
    public void testBuildTypeInformationFailsForAmbiguousBaseResource() throws Exception {
        final var resource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor =
                mockStructureDefinitionAccessor("MyStructure", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);
        Mockito.when(this.packageRegistry.getUniqueResource(BASE_DEFINITION_URI))
                .thenThrow(new AmbiguousResourceURIException(BASE_DEFINITION_URI));

        try {
            this.typeInformationBuilder.buildTypeInformation(mockConfigurationWithClassConfiguration(), node);
            fail("Expected a GeneratorException for an ambiguous base resource URI");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("not unique"));
        }
    }

    @Test
    public void testBuildTypeInformationFailsForStructureWithoutSnapshot() throws Exception {
        final var resource = mockResource();
        final var baseResource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor =
                mockStructureDefinitionAccessor("MyStructure", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any()))
                .thenReturn(Optional.of(GENERATED_CLASS_NAME));
        mockElementTree(accessor, baseResource, Mockito.mock(IElementTreeNode.class));

        try {
            this.typeInformationBuilder.buildTypeInformation(mockConfigurationWithClassConfiguration(), node);
            fail("Expected a GeneratorException for a structure without a snapshot");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("does not have a snapshot"));
        }
    }

    @Test
    public void testBuildTypeInformationForStructureWithAddedElement() throws Exception {
        final var resource = mockResource();
        final var baseResource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor =
                mockStructureDefinitionAccessor("MyStructure", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        final var rootNode = Mockito.mock(IElementTreeNode.class);
        final var addedNode = Mockito.mock(IElementTreeNode.class);
        final var addedElement = Mockito.mock(IElementDefinitionAccessor.class);
        final var mappedType = Mockito.mock(IMappedType.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotation(accessor))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any()))
                .thenReturn(Optional.of(GENERATED_CLASS_NAME));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(BASE_DEFINITION))
                .thenReturn(BASE_DEFINITION_URI);
        mockElementTree(accessor, baseResource, rootNode);

        Mockito.when(rootNode.getChildren()).thenReturn(com.google.common.collect.ImmutableList.of(addedNode));
        Mockito.when(rootNode.hasSlices()).thenReturn(false);

        Mockito.when(addedNode.getTree()).thenReturn(this.elementTreeBuilder.buildElementTree(accessor,
                Mockito.mock(IStructureDefinitionAccessor.class)) == null ? rootNode.getTree() : rootNode.getTree());
        Mockito.when(addedNode.getLocalName()).thenReturn("myElement");
        Mockito.when(addedNode.getId()).thenReturn("MyStructure.myElement");
        Mockito.when(addedNode.getBaseRelationship()).thenReturn(ElementBaseRelationship.ADDED);
        Mockito.when(addedNode.getSnapshotElement()).thenReturn(addedElement);
        Mockito.when(addedNode.hasChildren()).thenReturn(false);
        Mockito.when(addedNode.hasSlices()).thenReturn(false);

        Mockito.when(addedElement.getId()).thenReturn(Optional.of("MyStructure.myElement"));
        Mockito.when(addedElement.getPath()).thenReturn(Optional.of("MyStructure.myElement"));
        Mockito.when(addedElement.getMin()).thenReturn(Optional.of(0));
        Mockito.when(addedElement.getMax()).thenReturn(Optional.of("1"));
        Mockito.when(addedElement.getDefinition()).thenReturn(Optional.of("The element"));
        Mockito.when(addedElement.getShort()).thenReturn(Optional.of("an element"));
        Mockito.when(addedElement.getBinding()).thenReturn(Optional.empty());

        Mockito.when(mappedType.getType()).thenReturn(Optional.of(STRING_TYPE));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(addedElement), Mockito.any()))
                .thenReturn(com.google.common.collect.ImmutableList.of(mappedType));

        final var result = this.typeInformationBuilder
                .buildTypeInformation(mockConfigurationWithClassConfiguration(), node);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertTrue(information.isGenerated());
        assertEquals("MyStructure", information.getDefinitionName());
        assertEquals(GENERATED_CLASS_NAME, information.getTypeName());
        assertEquals(Optional.of(GENERATED_CLASS_NAME), information.getParentTypeName());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), information.getClassAnnotation());
        assertEquals(1, information.getAttributes().size());
        assertTrue(information.getFixedValues().isEmpty());
        assertTrue(information.getNestedTypes().isEmpty());
    }

    @Test
    public void testBuildTypeInformationForStructureWithoutAddedElements() throws Exception {
        final var resource = mockResource();
        final var baseResource = mockResource();
        final var node = mockDependencyNode(Optional.of(resource));

        final var accessor =
                mockStructureDefinitionAccessor("MyStructure", STRUCTURE_DEFINITION_URI.toString(),
                        Optional.of(BASE_DEFINITION));
        final var rootNode = Mockito.mock(IElementTreeNode.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any()))
                .thenReturn(Optional.of(GENERATED_CLASS_NAME));
        mockElementTree(accessor, baseResource, rootNode);
        Mockito.when(rootNode.getChildren()).thenReturn(com.google.common.collect.ImmutableList.of());
        Mockito.when(rootNode.hasSlices()).thenReturn(false);

        final var result = this.typeInformationBuilder
                .buildTypeInformation(mockConfigurationWithClassConfiguration(), node);

        assertTrue(result.isPresent());
        assertTrue(result.get().isGenerated());
        assertTrue(result.get().getAttributes().isEmpty());
        assertTrue(result.get().getFixedValues().isEmpty());
    }
}

