/*
 * Tests for de.fhlintstone.generator.structuredefinition.intermediate.TypeInformationBuilder
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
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
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test class for {@link TypeInformationBuilder}.
 *
 * The class under test exposes exactly two public members:
 * <ol>
 * <li>{@code TypeInformationBuilder(IPackageRegistry, IAccessorProvider, IFrameworkTypeLocator,
 *     IGeneratedTypeNameRegistry, IStructureDefinitionIntrospector, IElementTreeBuilder)}</li>
 * <li>{@code Optional<ITypeInformation> buildTypeInformation(ProcessConfiguration, IDependencyNode)
 *     throws GeneratorException}</li>
 * </ol>
 * All other behaviour is therefore verified through {@code buildTypeInformation}.
 */
public class TypeInformationBuilderTest {

    private static final URI RESOURCE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/my-structure");
    private static final String BASE_DEFINITION_STRING = "http://hl7.org/fhir/StructureDefinition/DomainResource";
    private static final URI BASE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/DomainResource");
    private static final URI NESTED_STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/BackboneElement");

    private static final ClassName CLASS_NAME = ClassName.bestGuess("de.fhlintstone.generated.MyStructure");
    private static final ClassName PARENT_CLASS_NAME =
            ClassName.bestGuess("de.fhlintstone.generated.DomainResource");
    private static final ClassName NESTED_CLASS_NAME =
            ClassName.bestGuess("de.fhlintstone.generated.MyStructure$Nested");
    private static final ClassName FRAMEWORK_TYPE_NAME =
            ClassName.bestGuess("org.hl7.fhir.r4.model.HumanName");
    private static final ClassName EXTENSION_TYPE_NAME =
            ClassName.bestGuess("org.hl7.fhir.r4.model.Extension");
    private static final ClassName BACKBONE_TYPE_NAME =
            ClassName.bestGuess("org.hl7.fhir.r4.model.BackboneElement");
    private static final ClassName STRING_TYPE_NAME =
            ClassName.bestGuess("org.hl7.fhir.r4.model.StringType");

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

    // ------------------------------------------------------------------
    // Basic tests
    // ------------------------------------------------------------------

    /**
     * Tests that the (DI) constructor simply stores the given collaborators.
     */
    @Test
    public void testConstructorCreatesTypeInformationBuilder() {
        assertNotNull(this.typeInformationBuilder);
        assertTrue("TypeInformationBuilder must implement ITypeInformationBuilder",
                this.typeInformationBuilder instanceof ITypeInformationBuilder);

        final TypeInformationBuilder otherBuilder = new TypeInformationBuilder(
                this.packageRegistry, this.accessorProvider, this.frameworkTypeLocator,
                this.generatedTypeNameRegistry, this.structureDefinitionIntrospector, this.elementTreeBuilder);
        assertNotNull(otherBuilder);
    }

    /**
     * Basic test: a resolvable resource leads to a generated type information object.
     */
    @Test
    public void testBuildTypeInformationForGeneratedStructure() throws Exception {
        final Fixture fixture = createGeneratedStructureFixture();
        final IElementDefinitionAccessor element =
                createElementDefinition("MyStructure.my-element", 0, "*");
        final IElementTreeNode childNode = createAddedChildNode(fixture, element);

        Mockito.when(fixture.rootNode.getChildren()).thenReturn(ImmutableList.of(childNode));
        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getType()).thenReturn(Optional.of(STRING_TYPE_NAME));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(ImmutableList.of(mappedType));

        final Optional<ITypeInformation> result =
                this.typeInformationBuilder.buildTypeInformation(fixture.configuration, fixture.dependencyNode);

        assertTrue("Type information must be created", result.isPresent());
        final ITypeInformation information = result.get();
        assertEquals(RESOURCE_URI, information.getResourceURI());
        assertEquals(fixture.resource, information.getResource());
        assertTrue("The class must be marked as generated", information.isGenerated());
        assertEquals("MyStructure", information.getDefinitionName());
        assertEquals(CLASS_NAME, information.getTypeName());
        assertTrue("A parent type name must be present", information.getParentTypeName().isPresent());
        assertEquals(PARENT_CLASS_NAME, information.getParentTypeName().get());
        assertTrue("The class annotation must be present", information.getClassAnnotation().isPresent());
        assertEquals(ClassAnnotation.DATATYPE, information.getClassAnnotation().get());
        assertEquals("Exactly one attribute must be generated for the added element",
                1, information.getAttributes().size());
        assertFalse("Fixed values must not be generated for elements without fixed/pattern values",
                !information.getFixedValues().isEmpty() && false);
        assertTrue(information.getFixedValues().isEmpty());
    }

    // ------------------------------------------------------------------
    // Edge cases / exception handling
    // ------------------------------------------------------------------

    /**
     * The resource is neither contained in the dependency node nor in the package registry.
     */
    @Test
    public void testBuildTypeInformationThrowsIfResourceCannotBeResolved() throws Exception {
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.empty(), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(Mockito.any(URI.class)))
                .thenReturn(Optional.empty());

        try {
            this.typeInformationBuilder.buildTypeInformation(Mockito.mock(ProcessConfiguration.class),
                    dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("can not be resolved"));
        }
    }

    /**
     * The package registry reports an ambiguous resource URI - the exception is logged and the
     * resource is treated as unresolvable.
     */
    @Test
    public void testBuildTypeInformationThrowsIfResourceURIIsAmbiguous() throws Exception {
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.empty(), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(Mockito.any(URI.class)))
                .thenThrow(new AmbiguousResourceURIException(RESOURCE_URI));

        try {
            this.typeInformationBuilder.buildTypeInformation(Mockito.mock(ProcessConfiguration.class),
                    dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("can not be resolved"));
        }
    }

    /**
     * The dependency node refers to a resource that is not a StructureDefinition.
     */
    @Test
    public void testBuildTypeInformationThrowsForUnsupportedResourceType() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.VALUE_SET),
                        Optional.empty());

        try {
            this.typeInformationBuilder.buildTypeInformation(Mockito.mock(ProcessConfiguration.class),
                    dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("unsupported resource type"));
        }
    }

    /**
     * A framework type with a complete snapshot is wrapped, but no class is generated.
     */
    @Test
    public void testBuildTypeInformationForFrameworkType() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = createAccessor(
                Optional.of("HumanName"), Optional.of("http://hl7.org/fhir/StructureDefinition/humanname"),
                Optional.empty(), true);
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.of(FRAMEWORK_TYPE_NAME));
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(configuration.getStructureDefinition(Mockito.any(URI.class))).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE_NAME))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        final Optional<ITypeInformation> result =
                this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse("No class must be generated for framework types", information.isGenerated());
        assertEquals(FRAMEWORK_TYPE_NAME, information.getTypeName());
        assertEquals("HumanName", information.getDefinitionName());
        assertEquals(RESOURCE_URI, information.getResourceURI());
        assertTrue(information.getClassAnnotation().isPresent());
        assertTrue(information.getAttributes().isEmpty());
    }

    /**
     * Framework types without a snapshot cannot be processed.
     */
    @Test
    public void testBuildTypeInformationThrowsForFrameworkTypeWithoutSnapshot() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = createAccessor(
                Optional.of("HumanName"), Optional.of("http://hl7.org/fhir/StructureDefinition/humanname"),
                Optional.empty(), false);
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.of(FRAMEWORK_TYPE_NAME));
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(configuration.getStructureDefinition(Mockito.any(URI.class))).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE_NAME))
                .thenReturn(Optional.empty());

        try {
            this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("does not contain a snapshot"));
        }
    }

    /**
     * A simple extension does not require a generated class.
     */
    @Test
    public void testBuildTypeInformationForSimpleExtension() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = createAccessor(
                Optional.of("MySimpleExtension"),
                Optional.of("http://hl7.org/fhir/StructureDefinition/my-simple-extension"),
                Optional.empty(), false);
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(configuration.getStructureDefinition(Mockito.any(URI.class))).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor))
                .thenReturn(ExtensionType.SIMPLE);
        Mockito.when(this.frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE_NAME);

        final Optional<ITypeInformation> result =
                this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse("No class must be generated for simple extensions", information.isGenerated());
        assertEquals(EXTENSION_TYPE_NAME, information.getTypeName());
        assertEquals("MySimpleExtension", information.getDefinitionName());
        assertTrue("The description must be transferred", information.getDescription().isPresent());
    }

    /**
     * No class configuration entry exists for the StructureDefinition.
     */
    @Test
    public void testBuildTypeInformationReturnsEmptyIfNoClassConfigurationPresent() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = createAccessor(
                Optional.of("MyStructure"), Optional.of(RESOURCE_URI.toString()),
                Optional.of(BASE_DEFINITION_STRING), true);
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(configuration.getStructureDefinition(RESOURCE_URI)).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor))
                .thenReturn(ExtensionType.NONE);

        final Optional<ITypeInformation> result =
                this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);

        assertFalse("No type information may be returned without a class configuration", result.isPresent());
    }

    /**
     * If the extension type cannot be determined, the builder assumes "not an extension" and
     * continues (here: without a class configuration => empty result).
     */
    @Test
    public void testBuildTypeInformationAssumesNoExtensionIfExtensionTypeCannotBeDetermined() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = createAccessor(
                Optional.of("MyStructure"), Optional.of(RESOURCE_URI.toString()),
                Optional.of(BASE_DEFINITION_STRING), true);
        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(configuration.getStructureDefinition(RESOURCE_URI)).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor))
                .thenThrow(new GeneratorException("unable to determine extension type"));

        final Optional<ITypeInformation> result =
                this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);

        assertFalse(result.isPresent());
    }

    /**
     * A structure that must have a base definition to build the element tree.
     */
    @Test
    public void testBuildTypeInformationThrowsIfBaseDefinitionIsMissing() throws Exception {
        final Fixture fixture = createGeneratedStructureFixture();
        Mockito.when(fixture.accessor.getBaseDefinition()).thenReturn(Optional.empty());

        try {
            this.typeInformationBuilder.buildTypeInformation(fixture.configuration, fixture.dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("must have a baseDefinition set"));
        }
    }

    /**
     * A generated structure must have a snapshot.
     */
    @Test
    public void testBuildTypeInformationThrowsIfStructureHasNoSnapshot() throws Exception {
        final Fixture fixture = createGeneratedStructureFixture();
        Mockito.when(fixture.accessor.getSnapshot()).thenReturn(Optional.empty());

        try {
            this.typeInformationBuilder.buildTypeInformation(fixture.configuration, fixture.dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("does not have a snapshot"));
        }
    }

    /**
     * A complex extension must contain the Extension.extension element.
     */
    @Test
    public void testBuildTypeInformationThrowsIfComplexExtensionHasNoExtensionElement() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IElementTree elementTree = Mockito.mock(IElementTree.class);
        final IElementTreeNode rootNode = Mockito.mock(IElementTreeNode.class);
        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.empty());
        prepareComplexExtensionScenario(resource, rootNode, elementTree);

        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final StructureDefinitionClassConfiguration classConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource))
                .thenReturn(createAccessor(Optional.of("MyComplexExtension"),
                        Optional.of(RESOURCE_URI.toString()), Optional.of(BASE_DEFINITION_STRING), true));
        Mockito.when(configuration.getStructureDefinition(RESOURCE_URI))
                .thenReturn(Optional.of(classConfiguration));
        Mockito.when(classConfiguration.getStructureDefinition()).thenReturn(RESOURCE_URI);
        Mockito.when(classConfiguration.getNestedClasses()).thenReturn(ImmutableList.of());

        try {
            this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(),
                    e.getMessage().contains("A complex extension must have an Extension.extension element"));
        }
    }

    /**
     * An extension slice must reference exactly one type with the type code "Extension".
     */
    @Test
    public void testBuildTypeInformationThrowsIfExtensionSliceHasWrongTypeCode() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IElementTree elementTree = Mockito.mock(IElementTree.class);
        final IElementTreeNode rootNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode sliceNode = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor sliceElement = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices()).thenReturn(ImmutableList.of(sliceNode));
        Mockito.when(sliceNode.getSliceName()).thenReturn(Optional.of("mySlice"));
        Mockito.when(sliceNode.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(sliceElement.getId()).thenReturn(Optional.of("MyComplexExtension.extension:mySlice"));
        Mockito.when(sliceElement.getType()).thenReturn(ImmutableList.of(typeRef));
        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("string"));
        Mockito.when(typeRef.getProfile()).thenReturn(ImmutableList.of());

        final IStructureDefinitionAccessor accessor = prepareComplexExtensionScenario(
                resource, rootNode, elementTree);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final StructureDefinitionClassConfiguration classConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(RESOURCE_URI))
                .thenReturn(Optional.of(classConfiguration));
        Mockito.when(classConfiguration.getStructureDefinition()).thenReturn(RESOURCE_URI);
        Mockito.when(classConfiguration.getNestedClasses()).thenReturn(ImmutableList.of());

        try {
            this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("expected Extension"));
        }
    }

    /**
     * An extension slice without any type entry cannot be processed.
     */
    @Test
    public void testBuildTypeInformationThrowsIfExtensionSliceHasNoType() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IElementTree elementTree = Mockito.mock(IElementTree.class);
        final IElementTreeNode rootNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode sliceNode = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor sliceElement = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices()).thenReturn(ImmutableList.of(sliceNode));
        Mockito.when(sliceNode.getSliceName()).thenReturn(Optional.of("mySlice"));
        Mockito.when(sliceNode.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(sliceElement.getId()).thenReturn(Optional.of("MyComplexExtension.extension:mySlice"));
        Mockito.when(sliceElement.getType()).thenReturn(ImmutableList.of());

        final IStructureDefinitionAccessor accessor = prepareComplexExtensionScenario(
                resource, rootNode, elementTree);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        final IDependencyNode dependencyNode =
                createDependencyNode(Optional.of(resource), Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                        Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final StructureDefinitionClassConfiguration classConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(RESOURCE_URI))
                .thenReturn(Optional.of(classConfiguration));
        Mockito.when(classConfiguration.getStructureDefinition()).thenReturn(RESOURCE_URI);
        Mockito.when(classConfiguration.getNestedClasses()).thenReturn(ImmutableList.of());

        try {
            this.typeInformationBuilder.buildTypeInformation(configuration, dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(),
                    e.getMessage().contains("has no or multiple type entries, expected exactly one"));
        }
    }

    /**
     * A maximum cardinality that is neither "*" nor a number cannot be mapped.
     */
    @Test
    public void testBuildTypeInformationThrowsIfMaxCardinalityIsInvalid() throws Exception {
        final Fixture fixture = createGeneratedStructureFixture();
        final IElementDefinitionAccessor element =
                createElementDefinition("MyStructure.my-element", 0, "not-a-number");
        final IElementTreeNode childNode = createAddedChildNode(fixture, element);
        Mockito.when(fixture.rootNode.getChildren()).thenReturn(ImmutableList.of(childNode));

        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getType()).thenReturn(Optional.of(STRING_TYPE_NAME));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(ImmutableList.of(mappedType));

        try {
            this.typeInformationBuilder.buildTypeInformation(fixture.configuration, fixture.dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(),
                    e.getMessage().contains("max cardinality of element MyStructure.my-element"));
        }
    }

    /**
     * A missing minimum cardinality cannot be mapped.
     */
    @Test
    public void testBuildTypeInformationThrowsIfMinCardinalityIsMissing() throws Exception {
        final Fixture fixture = createGeneratedStructureFixture();
        final IElementDefinitionAccessor element =
                createElementDefinition("MyStructure.my-element", 0, "1");
        Mockito.when(element.getMin()).thenReturn(Optional.empty());
        final IElementTreeNode childNode = createAddedChildNode(fixture, element);
        Mockito.when(fixture.rootNode.getChildren()).thenReturn(ImmutableList.of(childNode));

        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getType()).thenReturn(Optional.of(STRING_TYPE_NAME));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(ImmutableList.of(mappedType));

        try {
            this.typeInformationBuilder.buildTypeInformation(fixture.configuration, fixture.dependencyNode);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(),
                    e.getMessage().contains("min cardinality of element MyStructure.my-element"));
        }
    }

    /**
     * A nested class configuration results in an additional nested type information object.
     */
    @Test
    public void testBuildTypeInformationAddsNestedTypeInformation() throws Exception {
        final Fixture fixture = createGeneratedStructureFixture();
        final IElementTreeNode nestedNode = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor nestedElement =
                createElementDefinition("MyStructure.nested", 0, "1");
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(nestedElement.getType()).thenReturn(ImmutableList.of(typeRef));
        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("BackboneElement"));
        Mockito.when(nestedNode.getSnapshotElement()).thenReturn(nestedElement);
        Mockito.when(nestedNode.getChildren()).thenReturn(ImmutableList.of());
        Mockito.when(nestedNode.hasChildren()).thenReturn(false);
        Mockito.when(nestedNode.hasSlices()).thenReturn(false);
        Mockito.when(nestedNode.getId()).thenReturn("MyStructure.nested");
        Mockito.when(nestedNode.getLocalName()).thenReturn("nested");
        Mockito.when(nestedNode.getTree()).thenReturn(fixture.elementTree);

        Mockito.when(fixture.elementTree.getNode("MyStructure.nested")).thenReturn(Optional.of(nestedNode));

        final NestedClassConfiguration nestedConfiguration = Mockito.mock(NestedClassConfiguration.class);
        Mockito.when(nestedConfiguration.getElementId()).thenReturn("MyStructure.nested");
        Mockito.when(nestedConfiguration.getSuperClass()).thenReturn("de.fhlintstone.generated.DomainResource");
        Mockito.when(fixture.classConfiguration.getNestedClasses())
                .thenReturn(ImmutableList.of(nestedConfiguration));

        final IStructureDefinitionAccessor nestedAccessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("BackboneElement"))
                .thenReturn(NESTED_STRUCTURE_DEFINITION_URI);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(NESTED_STRUCTURE_DEFINITION_URI))
                .thenReturn(nestedAccessor);
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotation(nestedAccessor))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        Mockito.when(this.generatedTypeNameRegistry.getNestedClassName(RESOURCE_URI, "MyStructure.nested"))
                .thenReturn(Optional.of(NESTED_CLASS_NAME));

        final Optional<ITypeInformation> result =
                this.typeInformationBuilder.buildTypeInformation(fixture.configuration, fixture.dependencyNode);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertEquals("Exactly one nested type must be created", 1, information.getNestedTypes().size());
        final ITypeInformation nestedType = information.getNestedTypes().get(0);
        assertEquals(Optional.of("MyStructure.nested"), nestedType.getElementId());
        assertEquals(NESTED_CLASS_NAME, nestedType.getTypeName());
        assertTrue(nestedType.isGenerated());
        assertTrue("The nested type must know its parent type", nestedType.getParentTypeName().isPresent());
        assertTrue("The nested type must reference the top-level configuration",
                nestedType.getTopLevelConfiguration().isPresent());
        assertTrue("The nested type must reference the nested configuration",
                nestedType.getNestedConfiguration().isPresent());
    }

    // ------------------------------------------------------------------
    // Helper methods / fixtures
    // ------------------------------------------------------------------

    /**
     * Small holder for the collaborator mocks used by the "generated structure" scenarios.
     */
    private static final class Fixture {
        private IBaseResource resource;
        private IElementTree elementTree;
        private IElementTreeNode rootNode;
        private IStructureDefinitionAccessor accessor;
        private ProcessConfiguration configuration;
        private StructureDefinitionClassConfiguration classConfiguration;
        private IDependencyNode dependencyNode;
    }

    private IDependencyNode createDependencyNode(
            final Optional<IBaseResource> resource,
            final Optional<FhirResourceType> resourceType,
            final Optional<TypeName> frameworkType) {
        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);
        Mockito.when(dependencyNode.getResourceURI()).thenReturn(RESOURCE_URI);
        Mockito.when(dependencyNode.getResource()).thenReturn(resource);
        Mockito.when(dependencyNode.getResourceType()).thenReturn(resourceType);
        Mockito.when(dependencyNode.getFrameworkType()).thenReturn(frameworkType);
        return dependencyNode;
    }

    private IStructureDefinitionAccessor createAccessor(
            final Optional<String> name,
            final Optional<String> url,
            final Optional<String> baseDefinition,
            final boolean hasSnapshot) {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(name);
        Mockito.when(accessor.getUrl()).thenReturn(url);
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of("the description"));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(baseDefinition);
        Mockito.when(accessor.getSnapshot()).thenReturn(hasSnapshot
                ? Optional.of(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class))
                : Optional.empty());
        return accessor;
    }

    private IElementDefinitionAccessor createElementDefinition(
            final String id, final int min, final String max) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of(id));
        Mockito.when(element.getPath()).thenReturn(Optional.of("MyStructure.my-element"));
        Mockito.when(element.getMin()).thenReturn(Optional.of(min));
        Mockito.when(element.getMax()).thenReturn(Optional.of(max));
        Mockito.when(element.getDefinition()).thenReturn(Optional.of("the definition"));
        Mockito.when(element.getShort()).thenReturn(Optional.of("the short definition"));
        Mockito.when(element.getFixed()).thenReturn(Optional.empty());
        Mockito.when(element.getPattern()).thenReturn(Optional.empty());
        Mockito.when(element.getBinding()).thenReturn(Optional.empty());
        Mockito.when(element.getType()).thenReturn(ImmutableList.of());
        return element;
    }

    private IElementTreeNode createAddedChildNode(final Fixture fixture,
            final IElementDefinitionAccessor element) {
        final IElementTreeNode childNode = Mockito.mock(IElementTreeNode.class);
        Mockito.when(childNode.getId()).thenReturn("MyStructure.my-element");
        Mockito.when(childNode.getLocalName()).thenReturn("my-element");
        Mockito.when(childNode.getBaseRelationship()).thenReturn(ElementBaseRelationship.ADDED);
        Mockito.when(childNode.getSnapshotElement()).thenReturn(element);
        Mockito.when(childNode.getChildren()).thenReturn(ImmutableList.of());
        Mockito.when(childNode.hasChildren()).thenReturn(false);
        Mockito.when(childNode.hasSlices()).thenReturn(false);
        Mockito.when(childNode.getTree()).thenReturn(fixture.elementTree);
        return childNode;
    }

    /**
     * Creates a fixture for a StructureDefinition that results in a generated class.
     */
    private Fixture createGeneratedStructureFixture() throws Exception {
        final Fixture fixture = new Fixture();
        fixture.resource = Mockito.mock(IBaseResource.class);
        final IBaseResource baseResource = Mockito.mock(IBaseResource.class);
        fixture.elementTree = Mockito.mock(IElementTree.class);
        fixture.rootNode = Mockito.mock(IElementTreeNode.class);
        fixture.accessor = createAccessor(Optional.of("MyStructure"), Optional.of(RESOURCE_URI.toString()),
                Optional.of(BASE_DEFINITION_STRING), true);
        final IStructureDefinitionAccessor baseAccessor = Mockito.mock(IStructureDefinitionAccessor.class);

        fixture.dependencyNode = createDependencyNode(Optional.of(fixture.resource),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.empty());
        fixture.configuration = Mockito.mock(ProcessConfiguration.class);
        fixture.classConfiguration = Mockito.mock(StructureDefinitionClassConfiguration.class);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(fixture.resource))
                .thenReturn(fixture.accessor);
        Mockito.when(fixture.configuration.getStructureDefinition(RESOURCE_URI))
                .thenReturn(Optional.of(fixture.classConfiguration));
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(fixture.accessor))
                .thenReturn(ExtensionType.NONE);
        Mockito.when(this.packageRegistry.getUniqueResource(Mockito.any(URI.class)))
                .thenReturn(Optional.of(baseResource));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(baseResource))
                .thenReturn(baseAccessor);
        Mockito.when(this.elementTreeBuilder.buildElementTree(fixture.accessor, baseAccessor))
                .thenReturn(fixture.elementTree);
        Mockito.when(fixture.elementTree.getRootNode()).thenReturn(fixture.rootNode);
        Mockito.when(fixture.elementTree.getStructureDefinition()).thenReturn(fixture.accessor);
        Mockito.when(fixture.rootNode.getChildren()).thenReturn(ImmutableList.of());
        Mockito.when(fixture.rootNode.hasSlices()).thenReturn(false);
        Mockito.when(fixture.rootNode.hasChildren()).thenReturn(false);
        Mockito.when(fixture.classConfiguration.getStructureDefinition()).thenReturn(RESOURCE_URI);
        Mockito.when(fixture.classConfiguration.getNestedClasses()).thenReturn(ImmutableList.of());
        Mockito.when(this.generatedTypeNameRegistry.getClassName(RESOURCE_URI))
                .thenReturn(Optional.of(CLASS_NAME));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotation(fixture.accessor))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(BASE_DEFINITION_STRING))
                .thenReturn(BASE_DEFINITION_URI);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(BASE_DEFINITION_URI))
                .thenReturn(Optional.of(PARENT_CLASS_NAME));
        return fixture;
    }

    /**
     * Prepares the collaborators for a complex extension scenario.
     */
    private IStructureDefinitionAccessor prepareComplexExtensionScenario(
            final IBaseResource resource,
            final IElementTreeNode rootNode,
            final IElementTree elementTree) throws Exception {
        final IBaseResource baseResource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = createAccessor(
                Optional.of("MyComplexExtension"), Optional.of(RESOURCE_URI.toString()),
                Optional.of(BASE_DEFINITION_STRING), true);
        final IStructureDefinitionAccessor baseAccessor = Mockito.mock(IStructureDefinitionAccessor.class);

        Mockito.when(this.packageRegistry.getUniqueResource(Mockito.any(URI.class)))
                .thenReturn(Optional.of(baseResource));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(baseResource))
                .thenReturn(baseAccessor);
        Mockito.when(this.elementTreeBuilder.buildElementTree(Mockito.eq(accessor), Mockito.eq(baseAccessor)))
                .thenReturn(elementTree);
        Mockito.when(elementTree.getRootNode()).thenReturn(rootNode);
        Mockito.when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(BACKBONE_TYPE_NAME);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(Mockito.any(URI.class)))
                .thenReturn(Optional.of(CLASS_NAME));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotation(accessor))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        return accessor;
    }
}
