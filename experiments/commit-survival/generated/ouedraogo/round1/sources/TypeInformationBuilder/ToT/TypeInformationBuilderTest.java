/*
 * Test suite for TypeInformationBuilder.
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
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
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link TypeInformationBuilder}.
 *
 * <p>All collaborators of the class under test are interfaces (or final classes without a public
 * constructor) for which no real implementation is available, so they are supplied as Mockito
 * doubles. Every assertion, however, is made against the real {@code TypeInformation} objects that
 * the class under test creates and exposes through the public {@link ITypeInformation} API.
 */
public class TypeInformationBuilderTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/de-example-patient");
    private static final String RELATIVE_BASE_DEFINITION = "Patient";
    private static final URI RELATIVE_BASE_DEFINITION_URI = URI.create("Patient");
    private static final URI BASE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI UNKNOWN_BASE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/UnknownBase");

    private static final TypeName PATIENT_FRAMEWORK_TYPE =
            ClassName.bestGuess("org.hl7.fhir.r4.model.Patient");
    private static final TypeName GENERATED_PATIENT_TYPE =
            ClassName.bestGuess("de.fhlintstone.generated.Patient");
    private static final TypeName GENERATED_STRUCTURE_TYPE =
            ClassName.bestGuess("de.fhlintstone.generated.ExampleStructure");
    private static final TypeName GENERATED_EXTENSION_TYPE =
            ClassName.bestGuess("de.fhlintstone.generated.ComplexExtension");
    private static final TypeName EXTENSION_FRAMEWORK_TYPE =
            ClassName.bestGuess("org.hl7.fhir.r4.model.Extension");

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IStructureDefinitionIntrospector structureDefinitionIntrospector;
    private IElementTreeBuilder elementTreeBuilder;
    private ProcessConfiguration configuration;
    private StructureDefinitionClassConfiguration classConfiguration;

    private TypeInformationBuilder builder;

    private IBaseResource resource;
    private IStructureDefinitionAccessor accessor;
    private IStructureDefinitionSnapshotComponentAccessor snapshot;
    private IDependencyNode dependencyNode;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        this.structureDefinitionIntrospector = Mockito.mock(IStructureDefinitionIntrospector.class);
        this.elementTreeBuilder = Mockito.mock(IElementTreeBuilder.class);
        this.configuration = Mockito.mock(ProcessConfiguration.class);
        this.classConfiguration = Mockito.mock(StructureDefinitionClassConfiguration.class);

        this.builder = new TypeInformationBuilder(
                this.packageRegistry,
                this.accessorProvider,
                this.frameworkTypeLocator,
                this.generatedTypeNameRegistry,
                this.structureDefinitionIntrospector,
                this.elementTreeBuilder);

        this.resource = Mockito.mock(IBaseResource.class);
        this.accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        this.snapshot = Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        this.dependencyNode = Mockito.mock(IDependencyNode.class);
    }

    // ------------------------------------------------------------------
    // resource resolution
    // ------------------------------------------------------------------

    @Test
    public void buildTypeInformationThrowsWhenResourceCannotBeResolved() throws Exception {
        Mockito.when(this.dependencyNode.getResourceURI()).thenReturn(STRUCTURE_DEFINITION_URI);
        Mockito.when(this.dependencyNode.getResource()).thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.empty());

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for an unresolvable resource");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("can not be resolved"));
            assertThat(e.getMessage(), containsString(STRUCTURE_DEFINITION_URI.toString()));
        }
    }

    @Test
    public void buildTypeInformationThrowsWhenResourceUriIsAmbiguous() throws Exception {
        Mockito.when(this.dependencyNode.getResourceURI()).thenReturn(STRUCTURE_DEFINITION_URI);
        Mockito.when(this.dependencyNode.getResource()).thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenThrow(new AmbiguousResourceURIException(STRUCTURE_DEFINITION_URI));

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for an ambiguous resource URI");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("can not be resolved"));
        }
    }

    @Test
    public void buildTypeInformationThrowsForUnsupportedResourceType() throws Exception {
        givenResolvableStructureDefinitionResource();
        Mockito.when(this.dependencyNode.getResourceType())
                .thenReturn(Optional.of(FhirResourceType.VALUE_SET));

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for an unsupported resource type");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("unsupported resource type"));
            assertThat(e.getMessage(), containsString("VALUE_SET"));
        }
    }

    // ------------------------------------------------------------------
    // framework types
    // ------------------------------------------------------------------

    @Test
    public void buildTypeInformationWrapsFrameworkTypeWithoutGeneratingAClass() throws Exception {
        givenResolvableStructureDefinitionResource();
        Mockito.when(this.dependencyNode.getFrameworkType())
                .thenReturn(Optional.of(PATIENT_FRAMEWORK_TYPE));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(
                        PATIENT_FRAMEWORK_TYPE))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        Mockito.when(this.accessor.getSnapshot()).thenReturn(Optional.of(this.snapshot));
        Mockito.when(this.accessor.getName()).thenReturn(Optional.of("Patient"));
        Mockito.when(this.accessor.getDescription()).thenReturn(Optional.of("The patient"));

        final Optional<ITypeInformation> result =
                this.builder.buildTypeInformation(this.configuration, this.dependencyNode);

        assertTrue("type information must be present", result.isPresent());
        final ITypeInformation information = result.get();
        assertEquals(STRUCTURE_DEFINITION_URI, information.getResourceURI());
        assertSame(this.resource, information.getResource());
        assertFalse("framework types must not be generated", information.isGenerated());
        assertEquals(PATIENT_FRAMEWORK_TYPE, information.getTypeName());
        assertEquals("Patient", information.getDefinitionName());
        assertEquals(Optional.of("The patient"), information.getDescription());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), information.getClassAnnotation());
        assertFalse(information.getElementId().isPresent());
        assertFalse(information.getTopLevelConfiguration().isPresent());
        assertTrue(information.getAttributes().isEmpty());
        assertTrue(information.getFixedValues().isEmpty());
        assertTrue(information.getNestedTypes().isEmpty());
    }

    @Test
    public void buildTypeInformationThrowsForFrameworkTypeWithoutSnapshot() throws Exception {
        givenResolvableStructureDefinitionResource();
        Mockito.when(this.dependencyNode.getFrameworkType())
                .thenReturn(Optional.of(PATIENT_FRAMEWORK_TYPE));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(
                        PATIENT_FRAMEWORK_TYPE))
                .thenReturn(Optional.empty());
        Mockito.when(this.accessor.getSnapshot()).thenReturn(Optional.empty());

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for a framework type without snapshot");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("does not contain a snapshot"));
        }
    }

    // ------------------------------------------------------------------
    // extension type determination
    // ------------------------------------------------------------------

    @Test
    public void buildTypeInformationReturnsEmptyOptionalWhenNoClassConfigurationExists()
            throws Exception {
        givenResolvableStructureDefinitionResource();
        Mockito.when(this.dependencyNode.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(this.accessor))
                .thenReturn(ExtensionType.NONE);
        Mockito.when(this.configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.empty());

        final Optional<ITypeInformation> result =
                this.builder.buildTypeInformation(this.configuration, this.dependencyNode);

        assertFalse("no class must be generated without a configuration entry",
                result.isPresent());
        Mockito.verify(this.elementTreeBuilder, Mockito.never()).buildElementTree(
                Mockito.any(IStructureDefinitionAccessor.class),
                Mockito.any(IStructureDefinitionAccessor.class));
    }

    @Test
    public void buildTypeInformationTreatsStructureDefinitionAsNonExtensionWhenExtensionTypeCannotBeDetermined()
            throws Exception {
        givenResolvableStructureDefinitionResource();
        Mockito.when(this.dependencyNode.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(this.accessor))
                .thenThrow(new GeneratorException("not a valid extension"));
        Mockito.when(this.accessor.getUrl())
                .thenReturn(Optional.of(STRUCTURE_DEFINITION_URI.toString()));
        Mockito.when(this.configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.empty());

        final Optional<ITypeInformation> result =
                this.builder.buildTypeInformation(this.configuration, this.dependencyNode);

        assertFalse("a failed extension type check must fall back to ExtensionType.NONE",
                result.isPresent());
    }

    @Test
    public void buildTypeInformationTreatsSimpleExtensionAsNonGeneratedType() throws Exception {
        givenResolvableStructureDefinitionResource();
        Mockito.when(this.dependencyNode.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(this.accessor))
                .thenReturn(ExtensionType.SIMPLE);
        Mockito.when(this.frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_FRAMEWORK_TYPE);
        Mockito.when(this.accessor.getName()).thenReturn(Optional.of("SimpleExtension"));
        Mockito.when(this.accessor.getDescription()).thenReturn(Optional.of("A simple extension"));

        final Optional<ITypeInformation> result =
                this.builder.buildTypeInformation(this.configuration, this.dependencyNode);

        assertTrue("type information must be present", result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse("simple extensions must not be generated", information.isGenerated());
        assertEquals(EXTENSION_FRAMEWORK_TYPE, information.getTypeName());
        assertEquals("SimpleExtension", information.getDefinitionName());
        assertEquals(Optional.of("A simple extension"), information.getDescription());
        assertEquals(STRUCTURE_DEFINITION_URI, information.getResourceURI());
        assertSame(this.resource, information.getResource());
    }

    // ------------------------------------------------------------------
    // complex extensions
    // ------------------------------------------------------------------

    @Test
    public void buildTypeInformationThrowsForComplexExtensionWithoutExtensionElement()
            throws Exception {
        final IElementTreeNode rootNode = givenComplexExtensionIsConfigured();
        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.empty());

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for a complex extension without Extension.extension");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(),
                    containsString("A complex extension must have an Extension.extension element"));
        }
    }

    @Test
    public void buildTypeInformationThrowsForComplexExtensionSliceWithoutTypeEntries()
            throws Exception {
        final IElementTreeNode rootNode = givenComplexExtensionIsConfigured();
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode sliceNode = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor sliceElement =
                Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices()).thenReturn(ImmutableList.of(sliceNode));
        Mockito.when(sliceNode.getSliceName()).thenReturn(Optional.of("mySlice"));
        Mockito.when(sliceNode.getId()).thenReturn("ComplexExtension.extension:mySlice");
        Mockito.when(sliceNode.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(sliceElement.getType()).thenReturn(ImmutableList.of());

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for a slice without type entries");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("has no or multiple type entries"));
            assertThat(e.getMessage(), containsString("ComplexExtension.extension:mySlice"));
        }
    }

    @Test
    public void buildTypeInformationThrowsForComplexExtensionSliceWithNonExtensionType()
            throws Exception {
        final IElementTreeNode rootNode = givenComplexExtensionIsConfigured();
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode sliceNode = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor sliceElement =
                Mockito.mock(IElementDefinitionAccessor.class);
        final IElementTypeRefComponentAccessor typeRef =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(rootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices()).thenReturn(ImmutableList.of(sliceNode));
        Mockito.when(sliceNode.getSliceName()).thenReturn(Optional.of("mySlice"));
        Mockito.when(sliceNode.getId()).thenReturn("ComplexExtension.extension:mySlice");
        Mockito.when(sliceNode.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("BackboneElement"));
        Mockito.when(sliceElement.getType()).thenReturn(ImmutableList.of(typeRef));

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for a slice with a non-Extension type");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("expected Extension"));
            assertThat(e.getMessage(), containsString("BackboneElement"));
        }
    }

    // ------------------------------------------------------------------
    // generated structures
    // ------------------------------------------------------------------

    @Test
    public void buildTypeInformationBuildsGeneratedStructureExtendingFrameworkType()
            throws Exception {
        givenResolvableStructureDefinitionResource();
        givenNonExtensionClassGenerationIsConfigured(PATIENT_FRAMEWORK_TYPE);
        final IElementTreeNode rootNode = givenElementTree();
        Mockito.when(rootNode.getChildren()).thenReturn(ImmutableList.of());

        final Optional<ITypeInformation> result =
                this.builder.buildTypeInformation(this.configuration, this.dependencyNode);

        assertTrue("type information must be present", result.isPresent());
        final ITypeInformation information = result.get();
        assertTrue("structures must be generated", information.isGenerated());
        assertEquals(GENERATED_STRUCTURE_TYPE, information.getTypeName());
        assertEquals(PATIENT_FRAMEWORK_TYPE, information.getParentTypeName().orElseThrow());
        assertEquals(Optional.of(this.classConfiguration), information.getTopLevelConfiguration());
        assertEquals("ExampleStructure", information.getDefinitionName());
        assertEquals(Optional.of("An example structure"), information.getDescription());
        assertEquals(Optional.empty(), information.getClassAnnotation());
        assertEquals(STRUCTURE_DEFINITION_URI, information.getResourceURI());
        assertSame(this.resource, information.getResource());
        assertFalse(information.getElementId().isPresent());
        assertTrue(information.getAttributes().isEmpty());
        assertTrue(information.getFixedValues().isEmpty());
        assertTrue(information.getNestedTypes().isEmpty());
    }

    @Test
    public void buildTypeInformationBuildsGeneratedStructureExtendingGeneratedType()
            throws Exception {
        givenResolvableStructureDefinitionResource();
        givenNonExtensionClassGenerationIsConfigured(PATIENT_FRAMEWORK_TYPE);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(BASE_DEFINITION_URI))
                .thenReturn(Optional.of(GENERATED_PATIENT_TYPE));
        final IElementTreeNode rootNode = givenElementTree();
        Mockito.when(rootNode.getChildren()).thenReturn(ImmutableList.of());

        final Optional<ITypeInformation> result =
                this.builder.buildTypeInformation(this.configuration, this.dependencyNode);

        assertTrue("type information must be present", result.isPresent());
        assertEquals(GENERATED_PATIENT_TYPE, result.get().getParentTypeName().orElseThrow());
    }

    @Test
    public void buildTypeInformationThrowsWhenBaseResourceIsAmbiguous() throws Exception {
        givenResolvableStructureDefinitionResource();
        givenNonExtensionClassGenerationIsConfigured(PATIENT_FRAMEWORK_TYPE);
        Mockito.when(this.packageRegistry.getUniqueResource(RELATIVE_BASE_DEFINITION_URI))
                .thenThrow(new AmbiguousResourceURIException(RELATIVE_BASE_DEFINITION_URI));

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for an ambiguous base resource URI");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Resource URI is not unique"));
        }
    }

    @Test
    public void buildTypeInformationThrowsWhenBaseDefinitionIsMissing() throws Exception {
        givenResolvableStructureDefinitionResource();
        givenNonExtensionClassGenerationIsConfigured(PATIENT_FRAMEWORK_TYPE);
        Mockito.when(this.accessor.getBaseDefinition()).thenReturn(Optional.empty());

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for a missing baseDefinition");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("must have a baseDefinition set"));
        }
    }

    @Test
    public void buildTypeInformationThrowsWhenBaseDefinitionCannotBeResolvedToAType()
            throws Exception {
        givenResolvableStructureDefinitionResource();
        Mockito.when(this.dependencyNode.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(this.accessor))
                .thenReturn(ExtensionType.NONE);
        givenClassGenerationIsConfigured();
        Mockito.when(this.generatedTypeNameRegistry.getClassName(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(GENERATED_STRUCTURE_TYPE));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotation(this.accessor))
                .thenReturn(Optional.empty());
        Mockito.when(this.accessor.getSnapshot()).thenReturn(Optional.of(this.snapshot));
        Mockito.when(this.accessor.getName()).thenReturn(Optional.of("ExampleStructure"));
        Mockito.when(this.accessor.getBaseDefinition()).thenReturn(Optional.of("UnknownBase"));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("UnknownBase"))
                .thenReturn(UNKNOWN_BASE_DEFINITION_URI);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(UNKNOWN_BASE_DEFINITION_URI))
                .thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineType(UNKNOWN_BASE_DEFINITION_URI))
                .thenReturn(Optional.empty());
        Mockito.when(this.accessor.getUrl())
                .thenReturn(Optional.of(STRUCTURE_DEFINITION_URI.toString()));

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for an unresolvable base definition");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(),
                    containsString("neither a framework type nor configured for class generation"));
        }
    }

    @Test
    public void buildTypeInformationThrowsWhenStructureDefinitionHasNoSnapshot() throws Exception {
        givenResolvableStructureDefinitionResource();
        givenNonExtensionClassGenerationIsConfigured(PATIENT_FRAMEWORK_TYPE);
        Mockito.when(this.accessor.getSnapshot()).thenReturn(Optional.empty());

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for a structure definition without snapshot");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("does not have a snapshot"));
        }
    }

    @Test
    public void buildTypeInformationThrowsWhenAddedElementHasNoModelType() throws Exception {
        givenResolvableStructureDefinitionResource();
        givenNonExtensionClassGenerationIsConfigured(PATIENT_FRAMEWORK_TYPE);
        final IElementTreeNode rootNode = givenElementTree();
        final IElementTreeNode addedNode = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor addedElement =
                Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(rootNode.getChildren()).thenReturn(ImmutableList.of(addedNode));
        Mockito.when(addedNode.getLocalName()).thenReturn("myElement");
        Mockito.when(addedNode.getId()).thenReturn("ExampleStructure.myElement");
        Mockito.when(addedNode.getBaseRelationship())
                .thenReturn(ElementBaseRelationship.ADDED);
        Mockito.when(addedNode.getSnapshotElement()).thenReturn(addedElement);
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(
                        Mockito.eq(addedElement), Mockito.any()))
                .thenReturn(ImmutableList.of());

        try {
            this.builder.buildTypeInformation(this.configuration, this.dependencyNode);
            fail("expected a GeneratorException for an element without a model type");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("No type for element ExampleStructure.myElement found"));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private void givenResolvableStructureDefinitionResource() throws AmbiguousResourceURIException {
        Mockito.when(this.dependencyNode.getResourceURI()).thenReturn(STRUCTURE_DEFINITION_URI);
        Mockito.when(this.dependencyNode.getResource()).thenReturn(Optional.of(this.resource));
        Mockito.when(this.dependencyNode.getResourceType())
                .thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(this.resource))
                .thenReturn(this.accessor);
    }

    private void givenClassGenerationIsConfigured() {
        Mockito.when(this.configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(this.classConfiguration));
        Mockito.when(this.classConfiguration.getStructureDefinition())
                .thenReturn(STRUCTURE_DEFINITION_URI);
    }

    private IElementTreeNode givenComplexExtensionIsConfigured() throws Exception {
        Mockito.when(this.dependencyNode.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(this.accessor))
                .thenReturn(ExtensionType.COMPLEX);
        givenClassGenerationIsConfigured();
        Mockito.when(this.generatedTypeNameRegistry.getClassName(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(GENERATED_EXTENSION_TYPE));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotation(this.accessor))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));
        Mockito.when(this.accessor.getSnapshot()).thenReturn(Optional.of(this.snapshot));
        Mockito.when(this.accessor.getName()).thenReturn(Optional.of("ComplexExtension"));
        Mockito.when(this.accessor.getDescription()).thenReturn(Optional.of("A complex extension"));
        Mockito.when(this.accessor.getBaseDefinition())
                .thenReturn(Optional.of(RELATIVE_BASE_DEFINITION));
        return givenElementTree();
    }

    private void givenNonExtensionClassGenerationIsConfigured(final TypeName parentTypeName)
            throws Exception {
        Mockito.when(this.dependencyNode.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(this.accessor))
                .thenReturn(ExtensionType.NONE);
        givenClassGenerationIsConfigured();
        Mockito.when(this.generatedTypeNameRegistry.getClassName(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(GENERATED_STRUCTURE_TYPE));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotation(this.accessor))
                .thenReturn(Optional.empty());
        Mockito.when(this.accessor.getSnapshot()).thenReturn(Optional.of(this.snapshot));
        Mockito.when(this.accessor.getName()).thenReturn(Optional.of("ExampleStructure"));
        Mockito.when(this.accessor.getDescription()).thenReturn(Optional.of("An example structure"));
        Mockito.when(this.accessor.getBaseDefinition())
                .thenReturn(Optional.of(RELATIVE_BASE_DEFINITION));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(
                        RELATIVE_BASE_DEFINITION))
                .thenReturn(BASE_DEFINITION_URI);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(BASE_DEFINITION_URI))
                .thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineType(BASE_DEFINITION_URI))
                .thenReturn(Optional.of(parentTypeName));
        Mockito.when(this.classConfiguration.getNestedClasses()).thenReturn(ImmutableList.of());
    }

    private IElementTreeNode givenElementTree() throws AmbiguousResourceURIException {
        final IBaseResource baseResource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor baseAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);
        final IElementTree elementTree = Mockito.mock(IElementTree.class);
        final IElementTreeNode rootNode = Mockito.mock(IElementTreeNode.class);

        Mockito.when(this.packageRegistry.getUniqueResource(RELATIVE_BASE_DEFINITION_URI))
                .thenReturn(Optional.of(baseResource));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(baseResource))
                .thenReturn(baseAccessor);
        Mockito.when(this.elementTreeBuilder.buildElementTree(this.accessor, baseAccessor))
                .thenReturn(elementTree);
        Mockito.when(elementTree.getRootNode()).thenReturn(rootNode);
        return rootNode;
    }
}
