
/*
 * Tests for de.fhlintstone.generator.structuredefinition.intermediate.TypeInformationBuilder
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Test class for {@link TypeInformationBuilder}.
 */
public class TypeInformationBuilderTest {

    private static final URI SD_URI = URI.create("http://hl7.org/fhir/StructureDefinition/TestStructure");
    private static final URI BASE_SD_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/DomainResource");
    private static final URI EXTENSION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/TestExtension");
    private static final URI FRAMEWORK_EXTENSION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Extension");

    private static final TypeName CLASS_TYPE = ClassName.bestGuess("de.fhlintstone.generated.TestStructure");
    private static final TypeName BACKBONE_TYPE = ClassName.bestGuess("org.hl7.fhir.r4.model.BackboneElement");
    private static final TypeName STRING_TYPE = ClassName.bestGuess("ca.uhn.fhir.model.primitive.StringDt");
    private static final TypeName GENERIC_TYPE = ClassName.bestGuess("java.util.List");
    private static final TypeName EXTENSION_TYPE = ClassName.bestGuess("org.hl7.fhir.r4.model.Extension");
    private static final TypeName FRAMEWORK_TYPE = ClassName.bestGuess("org.hl7.fhir.r4.model.Patient");
    private static final TypeName GENERATED_EXTENSION_TYPE =
            ClassName.bestGuess("de.fhlintstone.generated.TestExtension");

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IStructureDefinitionIntrospector structureDefinitionIntrospector;
    private IElementTreeBuilder elementTreeBuilder;

    private TypeInformationBuilder builder;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        this.structureDefinitionIntrospector = Mockito.mock(IStructureDefinitionIntrospector.class);
        this.elementTreeBuilder = Mockito.mock(IElementTreeBuilder.class);
        this.builder = new TypeInformationBuilder(this.packageRegistry, this.accessorProvider,
                this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.structureDefinitionIntrospector,
                this.elementTreeBuilder);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static Object invoke(TypeInformationBuilder target, String methodName, Class<?>[] parameterTypes,
            Object... arguments) throws Throwable {
        final Method method = TypeInformationBuilder.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(target, arguments);
        } catch (final InvocationTargetException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw cause;
        }
    }

    private IMappedType mappedType(TypeName type) {
        final IMappedType mapped = Mockito.mock(IMappedType.class);
        Mockito.when(mapped.getType()).thenReturn(Optional.ofNullable(type));
        return mapped;
    }

    private TypeInformation newTypeInformation() {
        return TypeInformation.builder()
                .withResourceURI(SD_URI)
                .withResource(Mockito.mock(IBaseResource.class))
                .withDefinitionName("TestStructure")
                .withGenerated(true)
                .withTypeName(CLASS_TYPE)
                .withParentTypeName(Optional.of(BACKBONE_TYPE))
                .withElementId(Optional.empty())
                .withDescription(Optional.empty())
                .withClassAnnotation(Optional.empty())
                .build();
    }

    private IElementTree stubTreeWithUrl(final IElementTree tree, final IElementTreeNode... nodes) {
        final IStructureDefinitionAccessor sdAccessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(sdAccessor.getUrl()).thenReturn(Optional.of(SD_URI.toString()));
        Mockito.when(tree.getStructureDefinition()).thenReturn(sdAccessor);
        for (final IElementTreeNode node : nodes) {
            Mockito.when(node.getTree()).thenReturn(tree);
        }
        return tree;
    }

    // ------------------------------------------------------------------
    // construction
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesBuilder() {
        assertNotNull(this.builder);
        assertTrue(this.builder instanceof ITypeInformationBuilder);
    }

    // ------------------------------------------------------------------
    // buildTypeInformation
    // ------------------------------------------------------------------

    @Test
    public void buildTypeInformationThrowsWhenResourceCannotBeResolved() throws Exception {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(SD_URI)).thenReturn(Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        try {
            this.builder.buildTypeInformation(configuration, node);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("can not be resolved"));
        }
    }

    @Test
    public void buildTypeInformationThrowsWhenResourceUriIsAmbiguous() throws Exception {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(SD_URI))
                .thenThrow(new AmbiguousResourceURIException(SD_URI));
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        try {
            this.builder.buildTypeInformation(configuration, node);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("can not be resolved"));
        }
    }

    @Test
    public void buildTypeInformationThrowsForUnsupportedResourceType() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.of(resource));
        Mockito.when(node.getResourceType()).thenReturn(Optional.of(FhirResourceType.VALUE_SET));
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        try {
            this.builder.buildTypeInformation(configuration, node);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("unsupported resource type"));
        }
    }

    @Test
    public void buildTypeInformationBuildsFrameworkType() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.empty());
        Mockito.when(node.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        Mockito.when(node.getFrameworkType()).thenReturn(Optional.of(FRAMEWORK_TYPE));
        Mockito.when(this.packageRegistry.getUniqueResource(SD_URI)).thenReturn(Optional.of(resource));
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(accessor.getSnapshot())
                .thenReturn(Optional.of(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class)));
        Mockito.when(accessor.getName()).thenReturn(Optional.of("Patient"));
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of("A patient"));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.of(ClassAnnotation.RESOURCE));
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(SD_URI)).thenReturn(Optional.empty());

        final Optional<ITypeInformation> result = this.builder.buildTypeInformation(configuration, node);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse(information.isGenerated());
        assertEquals(FRAMEWORK_TYPE, information.getTypeName());
        assertEquals("Patient", information.getDefinitionName());
        assertEquals(SD_URI, information.getResourceURI());
        assertSame(resource, information.getResource());
        assertEquals(Optional.of("A patient"), information.getDescription());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), information.getClassAnnotation());
        assertFalse(information.getParentTypeName().isPresent());
        assertTrue(information.getAttributes().isEmpty());
        assertTrue(information.getNestedTypes().isEmpty());
        assertTrue(information.getFixedValues().isEmpty());
    }

    @Test
    public void buildTypeInformationThrowsForFrameworkTypeWithoutSnapshot() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.of(resource));
        Mockito.when(node.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        Mockito.when(node.getFrameworkType()).thenReturn(Optional.of(FRAMEWORK_TYPE));
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.empty());
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(SD_URI)).thenReturn(Optional.empty());
        try {
            this.builder.buildTypeInformation(configuration, node);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("does not contain a snapshot"));
        }
    }

    @Test
    public void buildTypeInformationBuildsSimpleExtension() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.of(resource));
        Mockito.when(node.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        Mockito.when(node.getFrameworkType()).thenReturn(Optional.empty());
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.SIMPLE);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("SimpleExtension"));
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of("A simple extension"));
        Mockito.when(this.frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(SD_URI)).thenReturn(Optional.empty());

        final Optional<ITypeInformation> result = this.builder.buildTypeInformation(configuration, node);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse(information.isGenerated());
        assertEquals(EXTENSION_TYPE, information.getTypeName());
        assertEquals("SimpleExtension", information.getDefinitionName());
        assertEquals(SD_URI, information.getResourceURI());
        assertFalse(information.getTopLevelConfiguration().isPresent());
        assertTrue(information.getAttributes().isEmpty());
    }

    // ------------------------------------------------------------------
    // resolveResource
    // ------------------------------------------------------------------

    @Test
    public void resolveResourceReturnsResourceOfDependencyNode() throws Throwable {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.of(resource));

        final Optional<?> result = (Optional<?>) invoke(this.builder, "resolveResource",
                new Class<?>[] {IDependencyNode.class}, node);

        assertTrue(result.isPresent());
        assertSame(resource, result.get());
    }

    @Test
    public void resolveResourceUsesPackageRegistry() throws Throwable {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(SD_URI)).thenReturn(Optional.of(resource));

        final Optional<?> result = (Optional<?>) invoke(this.builder, "resolveResource",
                new Class<?>[] {IDependencyNode.class}, node);

        assertTrue(result.isPresent());
        assertSame(resource, result.get());
    }

    @Test
    public void resolveResourceReturnsEmptyOnAmbiguousUri() throws Throwable {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(SD_URI);
        Mockito.when(node.getResource()).thenReturn(Optional.empty());
        Mockito.when(this.packageRegistry.getUniqueResource(SD_URI))
                .thenThrow(new AmbiguousResourceURIException(SD_URI));

        final Optional<?> result = (Optional<?>) invoke(this.builder, "resolveResource",
                new Class<?>[] {IDependencyNode.class}, node);

        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // determineExtensionType
    // ------------------------------------------------------------------

    @Test
    public void determineExtensionTypeReturnsIntrospectorResult() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor))
                .thenReturn(ExtensionType.COMPLEX);

        final Object result = invoke(this.builder, "determineExtensionType",
                new Class<?>[] {IStructureDefinitionAccessor.class}, accessor);

        assertEquals(ExtensionType.COMPLEX, result);
    }

    @Test
    public void determineExtensionTypeDefaultsToNoneOnError() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(SD_URI.toString()));
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(accessor))
                .thenThrow(new GeneratorException("no extension"));

        final Object result = invoke(this.builder, "determineExtensionType",
                new Class<?>[] {IStructureDefinitionAccessor.class}, accessor);

        assertEquals(ExtensionType.NONE, result);
    }

    // ------------------------------------------------------------------
    // buildTopLevelFrameworkType / buildTopLevelSimpleExtension
    // ------------------------------------------------------------------

    @Test
    public void buildTopLevelFrameworkTypeUsesFrameworkType() throws Throwable {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getSnapshot())
                .thenReturn(Optional.of(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class)));
        Mockito.when(accessor.getName()).thenReturn(Optional.of("Patient"));
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of("A patient"));
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        final TypeInformation result = (TypeInformation) invoke(this.builder, "buildTopLevelFrameworkType",
                new Class<?>[] {IBaseResource.class, URI.class, IStructureDefinitionAccessor.class, TypeName.class},
                resource, SD_URI, accessor, FRAMEWORK_TYPE);

        assertFalse(result.isGenerated());
        assertEquals(FRAMEWORK_TYPE, result.getTypeName());
        assertEquals("Patient", result.getDefinitionName());
        assertEquals(Optional.of(ClassAnnotation.DATATYPE), result.getClassAnnotation());
    }

    @Test
    public void buildTopLevelFrameworkTypeThrowsWithoutSnapshot() throws Throwable {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.empty());
        try {
            invoke(this.builder, "buildTopLevelFrameworkType",
                    new Class<?>[] {IBaseResource.class, URI.class, IStructureDefinitionAccessor.class,
                            TypeName.class},
                    resource, SD_URI, accessor, FRAMEWORK_TYPE);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("snapshot"));
        }
    }

    @Test
    public void buildTopLevelSimpleExtensionUsesExtensionType() throws Throwable {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("SimpleExtension"));
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of("desc"));
        Mockito.when(this.frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);

        final TypeInformation result = (TypeInformation) invoke(this.builder, "buildTopLevelSimpleExtension",
                new Class<?>[] {IBaseResource.class, URI.class, IStructureDefinitionAccessor.class}, resource, SD_URI,
                accessor);

        assertFalse(result.isGenerated());
        assertEquals(EXTENSION_TYPE, result.getTypeName());
        assertEquals("SimpleExtension", result.getDefinitionName());
        assertTrue(result.getAttributes().isEmpty());
    }

    // ------------------------------------------------------------------
    // mapFhirNameToAttributeName
    // ------------------------------------------------------------------

    @Test
    public void mapFhirNameToAttributeNameConvertsSeparators() throws Throwable {
        assertEquals("someThing", invoke(this.builder, "mapFhirNameToAttributeName", new Class<?>[] {String.class},
                "someThing"));
        assertEquals("valueX", invoke(this.builder, "mapFhirNameToAttributeName", new Class<?>[] {String.class},
                "value-x"));
    }

    @Test
    public void mapFhirNameToAttributeNameEscapesJavaKeywords() throws Throwable {
        assertEquals("_class", invoke(this.builder, "mapFhirNameToAttributeName", new Class<?>[] {String.class},
                "class"));
    }

    @Test
    public void mapFhirNameToAttributeNameRejectsInvalidIdentifiers() throws Throwable {
        try {
            invoke(this.builder, "mapFhirNameToAttributeName", new Class<?>[] {String.class}, "1invalid-name");
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("valid identifier"));
        }
    }

    // ------------------------------------------------------------------
    // cardinality mapping
    // ------------------------------------------------------------------

    @Test
    public void mapMinCardinalityReturnsValue() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getMin()).thenReturn(Optional.of(2));
        final Object result = invoke(this.builder, "mapMinCardinality",
                new Class<?>[] {IElementDefinitionAccessor.class}, element);
        assertEquals(Integer.valueOf(2), result);
    }

    @Test
    public void mapMinCardinalityThrowsWhenMissing() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getMin()).thenReturn(Optional.empty());
        Mockito.when(element.getId()).thenReturn(Optional.of("Patient.name"));
        try {
            invoke(this.builder, "mapMinCardinality", new Class<?>[] {IElementDefinitionAccessor.class}, element);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("min cardinality"));
        }
    }

    @Test
    public void mapMaxCardinalityHandlesSpecialValues() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getMax()).thenReturn(Optional.of("*"));
        assertEquals(Integer.valueOf(Integer.MAX_VALUE),
                invoke(this.builder, "mapMaxCardinality", new Class<?>[] {IElementDefinitionAccessor.class}, element));

        Mockito.when(element.getMax()).thenReturn(Optional.of("4"));
        assertEquals(Integer.valueOf(4),
                invoke(this.builder, "mapMaxCardinality", new Class<?>[] {IElementDefinitionAccessor.class}, element));
    }

    @Test
    public void mapMaxCardinalityThrowsWhenMissingOrInvalid() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of("Patient.name"));
        Mockito.when(element.getMax()).thenReturn(Optional.empty());
        try {
            invoke(this.builder, "mapMaxCardinality", new Class<?>[] {IElementDefinitionAccessor.class}, element);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("max cardinality"));
        }

        Mockito.when(element.getMax()).thenReturn(Optional.of("many"));
        try {
            invoke(this.builder, "mapMaxCardinality", new Class<?>[] {IElementDefinitionAccessor.class}, element);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("not * or a valid number"));
        }
    }

    // ------------------------------------------------------------------
    // bindings
    // ------------------------------------------------------------------

    @Test
    public void getBindingValueSetReturnsBoundValueSet() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementDefinitionBindingComponentAccessor binding =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(binding.getValueSet()).thenReturn(Optional.of("http://hl7.org/fhir/ValueSet/AdministrativeGender"));
        Mockito.when(element.getBinding()).thenReturn(Optional.of(binding));

        final Optional<?> result = invoke(this.builder, "getBindingValueSet",
                new Class<?>[] {IElementDefinitionAccessor.class}, element);

        assertEquals(Optional.of("http://hl7.org/fhir/ValueSet/AdministrativeGender"), result);
    }

    @Test
    public void getBindingValueSetReturnsEmptyIfNotBound() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getBinding()).thenReturn(Optional.empty());

        final Optional<?> result = invoke(this.builder, "getBindingValueSet",
                new Class<?>[] {IElementDefinitionAccessor.class}, element);

        assertFalse(result.isPresent());
    }

    // ------------------------------------------------------------------
    // getAttributeType
    // ------------------------------------------------------------------

    @Test
    public void getAttributeTypeReturnsSingleType() throws Throwable {
        final ImmutableCollection<IMappedType> modelTypes = ImmutableList.of(this.mappedType(STRING_TYPE));

        final TypeName result = (TypeName) invoke(this.builder, "getAttributeType",
                new Class<?>[] {String.class, ImmutableCollection.class}, "Patient.name", modelTypes);

        assertEquals(STRING_TYPE, result);
    }

    @Test
    public void getAttributeTypeReturnsGenericTypeForMultipleTypes() throws Throwable {
        Mockito.when(this.frameworkTypeLocator.getGenericType()).thenReturn(GENERIC_TYPE);
        final ImmutableCollection<IMappedType> modelTypes =
                ImmutableList.of(this.mappedType(STRING_TYPE), this.mappedType(CLASS_TYPE));

        final TypeName result = (TypeName) invoke(this.builder, "getAttributeType",
                new Class<?>[] {String.class, ImmutableCollection.class}, "Patient.choice[x]", modelTypes);

        assertEquals(GENERIC_TYPE, result);
    }

    @Test
    public void getAttributeTypeThrowsWhenNoTypesAvailable() throws Throwable {
        try {
            invoke(this.builder, "getAttributeType", new Class<?>[] {String.class, ImmutableCollection.class},
                    "Patient.unknown", ImmutableList.of());
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("No type for element"));
        }
    }

    // ------------------------------------------------------------------
    // getModelTypes
    // ------------------------------------------------------------------

    @Test
    public void getModelTypesDelegatesToFrameworkTypeLocator() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of("Patient.name"));
        final ImmutableCollection<IMappedType> expected = ImmutableSet.of(this.mappedType(STRING_TYPE));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(expected);

        final ImmutableCollection<IMappedType> result = (ImmutableCollection<IMappedType>) invoke(this.builder,
                "getModelTypes", new Class<?>[] {IElementDefinitionAccessor.class, URI.class}, element, SD_URI);

        assertEquals(expected, result);
    }

    @Test
    public void getModelTypesWrapsTypeLocatorException() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of("Patient.name"));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenThrow(new TypeLocatorException("cannot determine type"));
        try {
            invoke(this.builder, "getModelTypes", new Class<?>[] {IElementDefinitionAccessor.class, URI.class}, element,
                    SD_URI);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("cannot determine type"));
        }
    }

    private IBaseResource stubExtensionResource(final ExtensionType extensionType) throws Exception {
        final IBaseResource extensionResource = Mockito.mock(IBaseResource.class);
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, EXTENSION_URI))
                .thenReturn(Optional.of(extensionResource));
        final IStructureDefinitionAccessor extensionAccessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(extensionResource))
                .thenReturn(extensionAccessor);
        Mockito.when(this.structureDefinitionIntrospector.getExtensionType(extensionAccessor))
                .thenReturn(extensionType);
        return extensionResource;
    }

    @Test
    public void getModelTypesForComplexExtensionUsesGeneratedType() throws Throwable {
        this.stubExtensionResource(ExtensionType.COMPLEX);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(EXTENSION_URI))
                .thenReturn(Optional.of(GENERATED_EXTENSION_TYPE));

        final ImmutableCollection<IMappedType> result = (ImmutableCollection<IMappedType>) invoke(this.builder,
                "getModelTypes", new Class<?>[] {String.class, List.class}, "Patient.extension:myext",
                ImmutableList.of(EXTENSION_URI.toString()));

        assertEquals(1, result.size());
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of(EXTENSION_URI.toString()), mapped.getProfile());
        assertEquals(Optional.of(EXTENSION_URI), mapped.getProfileURI());
        assertEquals(Optional.of("Extension"), mapped.getTypeCode());
        assertTrue(mapped.getType().isPresent());
    }

    @Test
    public void getModelTypesForComplexExtensionFallsBackToFrameworkExtension() throws Throwable {
        this.stubExtensionResource(ExtensionType.COMPLEX);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(EXTENSION_URI)).thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("Extension"))
                .thenReturn(FRAMEWORK_EXTENSION_URI);
        Mockito.when(this.frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);

        final ImmutableCollection<IMappedType> result = (ImmutableCollection<IMappedType>) invoke(this.builder,
                "getModelTypes", new Class<?>[] {String.class, List.class}, "Patient.extension:myext",
                ImmutableList.of(EXTENSION_URI.toString()));

        assertEquals(1, result.size());
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("Extension"), mapped.getTypeCode());
        assertEquals(Optional.of(FRAMEWORK_EXTENSION_URI), mapped.getTypeCodeURI());
        assertEquals(Optional.of(EXTENSION_TYPE), mapped.getPreferredType());
    }

    @Test
    public void getModelTypesForSimpleExtensionUsesValueType() throws Throwable {
        this.stubExtensionResource(ExtensionType.SIMPLE);
        final IElementTree tree = Mockito.mock(IElementTree.class);
        Mockito.when(this.elementTreeBuilder.buildElementTree(Mockito.any(IStructureDefinitionAccessor.class)))
                .thenReturn(tree);
        final IElementTreeNode valueNode = Mockito.mock(IElementTreeNode.class);
        Mockito.when(tree.getNode("Extension.value[x]")).thenReturn(Optional.of(valueNode));
        final IElementDefinitionAccessor valueElement = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(valueNode.getSnapshotElement()).thenReturn(valueElement);
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(valueElement), Mockito.any()))
                .thenReturn(ImmutableSet.of(this.mappedType(STRING_TYPE)));

        final ImmutableCollection<IMappedType> result = (ImmutableCollection<IMappedType>) invoke(this.builder,
                "getModelTypes", new Class<?>[] {String.class, List.class}, "Patient.extension:myext",
                ImmutableList.of(EXTENSION_URI.toString()));

        assertEquals(1, result.size());
        assertEquals(STRING_TYPE, result.iterator().next().getType().orElseThrow());
    }

    @Test
    public void getModelTypesForSimpleExtensionThrowsWhenValueNodeMissing() throws Throwable {
        this.stubExtensionResource(ExtensionType.SIMPLE);
        final IElementTree tree = Mockito.mock(IElementTree.class);
        Mockito.when(this.elementTreeBuilder.buildElementTree(Mockito.any(IStructureDefinitionAccessor.class)))
                .thenReturn(tree);
        Mockito.when(tree.getNode("Extension.value[x]")).thenReturn(Optional.empty());

        try {
            invoke(this.builder, "getModelTypes", new Class<?>[] {String.class, List.class}, "Patient.extension:myext",
                    ImmutableList.of(EXTENSION_URI.toString()));
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Extension.value[x]"));
        }
    }

    @Test
    public void getModelTypesThrowsWhenExtensionResourceMissing() throws Throwable {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, EXTENSION_URI))
                .thenReturn(Optional.empty());
        try {
            invoke(this.builder, "getModelTypes", new Class<?>[] {String.class, List.class}, "Patient.extension:myext",
                    ImmutableList.of(EXTENSION_URI.toString()));
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("could not be located"));
        }
    }

    @Test
    public void getModelTypesThrowsWhenExtensionUriIsAmbiguous() throws Throwable {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, EXTENSION_URI))
                .thenThrow(new AmbiguousResourceURIException(EXTENSION_URI));
        try {
            invoke(this.builder, "getModelTypes", new Class<?>[] {String.class, List.class}, "Patient.extension:myext",
                    ImmutableList.of(EXTENSION_URI.toString()));
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("could not be located"));
        }
    }

    @Test
    public void getModelTypesThrowsForUnknownExtensionType() throws Throwable {
        this.stubExtensionResource(ExtensionType.NONE);
        try {
            invoke(this.builder, "getModelTypes", new Class<?>[] {String.class, List.class}, "Patient.extension:myext",
                    ImmutableList.of(EXTENSION_URI.toString()));
            fail("Expected IllegalStateException");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), containsString("SIMPLE or COMPLEX"));
        }
    }

    // ------------------------------------------------------------------
    // determineParentTypeName
    // ------------------------------------------------------------------

    @Test
    public void determineParentTypeNameUsesGeneratedType() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of("Patient"));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("Patient"))
                .thenReturn(FRAMEWORK_TYPE.equals(FRAMEWORK_TYPE) ? SD_URI : SD_URI);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(SD_URI)).thenReturn(Optional.of(CLASS_TYPE));

        final TypeName result = (TypeName) invoke(this.builder, "determineParentTypeName",
                new Class<?>[] {IStructureDefinitionAccessor.class}, accessor);

        assertEquals(CLASS_TYPE, result);
    }

    @Test
    public void determineParentTypeNameUsesFrameworkType() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of("DomainResource"));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("DomainResource"))
                .thenReturn(BASE_SD_URI);
        Mockito.when(this.generatedTypeNameRegistry.getClassName(BASE_SD_URI)).thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineType(BASE_SD_URI)).thenReturn(Optional.of(BACKBONE_TYPE));

        final TypeName result = (TypeName) invoke(this.builder, "determineParentTypeName",
                new Class<?>[] {IStructureDefinitionAccessor.class}, accessor);

        assertEquals(BACKBONE_TYPE, result);
    }

    @Test
    public void determineParentTypeNameThrowsIfBaseDefinitionUnknown() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(SD_URI.toString()));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of("UnknownBase"));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("UnknownBase"))
                .thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/UnknownBase"));
        Mockito.when(this.generatedTypeNameRegistry
                .getClassName(URI.create("http://hl7.org/fhir/StructureDefinition/UnknownBase")))
                        .thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator
                .determineType(URI.create("http://hl7.org/fhir/StructureDefinition/UnknownBase")))
                        .thenReturn(Optional.empty());
        try {
            invoke(this.builder, "determineParentTypeName", new Class<?>[] {IStructureDefinitionAccessor.class},
                    accessor);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("neither a framework type nor configured"));
        }
    }

    @Test
    public void determineParentTypeNameThrowsIfNoBaseDefinition() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(SD_URI.toString()));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.empty());
        try {
            invoke(this.builder, "determineParentTypeName", new Class<?>[] {IStructureDefinitionAccessor.class},
                    accessor);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("has no baseDefinition"));
        }
    }

    @Test
    public void determineParentTypeNameThrowsOnInvalidBaseDefinitionReference() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(SD_URI.toString()));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of("Broken"));
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("Broken"))
                .thenThrow(new URISyntaxException("broken reference", "test"));
        try {
            invoke(this.builder, "determineParentTypeName", new Class<?>[] {IStructureDefinitionAccessor.class},
                    accessor);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to resolve BaseDefinition"));
        }
    }

    // ------------------------------------------------------------------
    // ensureSnapshotExists
    // ------------------------------------------------------------------

    @Test
    public void ensureSnapshotExistsAcceptsSnapshot() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getSnapshot())
                .thenReturn(Optional.of(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class)));

        invoke(this.builder, "ensureSnapshotExists", new Class<?>[] {URI.class, IStructureDefinitionAccessor.class},
                SD_URI, accessor);

        assertNull("no exception expected", null);
    }

    @Test
    public void ensureSnapshotExistsThrowsWithoutSnapshot() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.empty());
        try {
            invoke(this.builder, "ensureSnapshotExists", new Class<?>[] {URI.class, IStructureDefinitionAccessor.class},
                    SD_URI, accessor);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("does not have a snapshot"));
        }
    }

    // ------------------------------------------------------------------
    // createElementTree
    // ------------------------------------------------------------------

    @Test
    public void createElementTreeRequiresBaseDefinition() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.empty());
        try {
            invoke(this.builder, "createElementTree", new Class<?>[] {IStructureDefinitionAccessor.class}, accessor);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("baseDefinition"));
        }
    }

    @Test
    public void createElementTreeThrowsOnAmbiguousBaseResource() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(BASE_SD_URI.toString()));
        Mockito.when(this.packageRegistry.getUniqueResource(BASE_SD_URI))
                .thenThrow(new AmbiguousResourceURIException(BASE_SD_URI));
        try {
            invoke(this.builder, "createElementTree", new Class<?>[] {IStructureDefinitionAccessor.class}, accessor);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("not unique"));
        }
    }

    @Test
    public void createElementTreeBuildsTree() throws Throwable {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(BASE_SD_URI.toString()));
        final IBaseResource baseResource = Mockito.mock(IBaseResource.class);
        Mockito.when(this.packageRegistry.getUniqueResource(BASE_SD_URI)).thenReturn(Optional.of(baseResource));
        final IStructureDefinitionAccessor baseAccessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(baseResource)).thenReturn(baseAccessor);
        final IElementTree tree = Mockito.mock(IElementTree.class);
        Mockito.when(this.elementTreeBuilder.buildElementTree(accessor, baseAccessor)).thenReturn(tree);

        final IElementTree result = (IElementTree) invoke(this.builder, "createElementTree",
                new Class<?>[] {IStructureDefinitionAccessor.class}, accessor);

        assertSame(tree, result);
    }

    // ------------------------------------------------------------------
    // determineNestedElementTypeCode
    // ------------------------------------------------------------------

    private IElementTreeNode nodeWithTypes(final IElementTypeRefComponentAccessor... types) {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(node.getSnapshotElement()).thenReturn(element);
        Mockito.when(element.getType()).thenReturn(ImmutableList.copyOf(types));
        return node;
    }

    @Test
    public void determineNestedElementTypeCodeReturnsSingleTypeCode() throws Throwable {
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("BackboneElement"));
        final IElementTreeNode node = nodeWithTypes(typeRef);
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("TestStructure"));

        final Object result = invoke(this.builder, "determineNestedElementTypeCode",
                new Class<?>[] {URI.class, IStructureDefinitionAccessor.class, String.class, IElementTreeNode.class},
                SD_URI, accessor, "Patient.nested", node);

        assertEquals("BackboneElement", result);
    }

    @Test
    public void determineNestedElementTypeCodeThrowsWithoutTypeCode() throws Throwable {
        final IElementTreeNode node = nodeWithTypes();
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());
        try {
            invoke(this.builder, "determineNestedElementTypeCode",
                    new Class<?>[] {URI.class, IStructureDefinitionAccessor.class, String.class, IElementTreeNode.class},
                    SD_URI, accessor, "Patient.nested", node);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to determine type code"));
        }
    }

    @Test
    public void determineNestedElementTypeCodeThrowsForMultipleTypeCodes() throws Throwable {
        final IElementTypeRefComponentAccessor first = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(first.getCode()).thenReturn(Optional.of("BackboneElement"));
        final IElementTypeRefComponentAccessor second = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(second.getCode()).thenReturn(Optional.of("Extension"));
        final IElementTreeNode node = nodeWithTypes(first, second);
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("TestStructure"));
        try {
            invoke(this.builder, "determineNestedElementTypeCode",
                    new Class<?>[] {URI.class, IStructureDefinitionAccessor.class, String.class, IElementTreeNode.class},
                    SD_URI, accessor, "Patient.nested", node);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("multiple type codes"));
        }
    }

    // ------------------------------------------------------------------
    // generateStructureAttributes / generateExtensionAttributes
    // ------------------------------------------------------------------

    @Test
    public void generateStructureAttributesAddsAttributeForAddedElement() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode added = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor addedElement = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(root.getChildren()).thenReturn(ImmutableList.of(added));
        Mockito.when(added.getBaseRelationship()).thenReturn(ElementBaseRelationship.ADDED);
        Mockito.when(added.getLocalName()).thenReturn("myElement");
        Mockito.when(added.getId()).thenReturn("Patient.myElement");
        Mockito.when(added.getSnapshotElement()).thenReturn(addedElement);
        Mockito.when(addedElement.getId()).thenReturn(Optional.of("Patient.myElement"));
        Mockito.when(addedElement.getMin()).thenReturn(Optional.of(0));
        Mockito.when(addedElement.getMax()).thenReturn(Optional.of("*"));
        Mockito.when(addedElement.getBinding()).thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(addedElement), Mockito.any()))
                .thenReturn(ImmutableSet.of(this.mappedType(STRING_TYPE)));

        invoke(this.builder, "generateStructureAttributes",
                new Class<?>[] {TypeInformation.class, IElementTreeNode.class}, information, root);

        assertEquals(1, information.getAttributes().size());
    }

    @Test
    public void generateStructureAttributesIgnoresUnchangedExtensions() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        Mockito.when(root.getChildren()).thenReturn(ImmutableList.of(extensionNode));
        Mockito.when(extensionNode.getBaseRelationship()).thenReturn(ElementBaseRelationship.UNCHANGED);
        Mockito.when(extensionNode.getLocalName()).thenReturn("extension");
        Mockito.when(extensionNode.getId()).thenReturn("Patient.extension");
        Mockito.when(extensionNode.getSlices()).thenReturn(ImmutableList.of());

        invoke(this.builder, "generateStructureAttributes",
                new Class<?>[] {TypeInformation.class, IElementTreeNode.class}, information, root);

        assertTrue(information.getAttributes().isEmpty());
    }

    @Test
    public void generateExtensionAttributesRequiresExtensionElement() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);
        Mockito.when(root.getChild("extension")).thenReturn(Optional.empty());
        try {
            invoke(this.builder, "generateExtensionAttributes",
                    new Class<?>[] {TypeInformation.class, IElementTreeNode.class}, information, root);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Extension.extension"));
        }
    }

    @Test
    public void generateExtensionAttributesRejectsSliceWithoutExactlyOneType() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode slice = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor sliceElement = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(root.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices()).thenReturn(ImmutableList.of(slice));
        Mockito.when(slice.getId()).thenReturn("Patient.extension:myslice");
        Mockito.when(slice.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(sliceElement.getType()).thenReturn(ImmutableList.of());
        try {
            invoke(this.builder, "generateExtensionAttributes",
                    new Class<?>[] {TypeInformation.class, IElementTreeNode.class}, information, root);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("no or multiple type entries"));
        }
    }

    @Test
    public void generateExtensionAttributesRejectsSliceWithWrongTypeCode() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode slice = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor sliceElement = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(typeRef.getCode()).thenReturn(Optional.of("string"));
        Mockito.when(root.getChild("extension")).thenReturn(Optional.of(extensionNode));
        Mockito.when(extensionNode.getSlices()).thenReturn(ImmutableList.of(slice));
        Mockito.when(slice.getId()).thenReturn("Patient.extension:myslice");
        Mockito.when(slice.getSnapshotElement()).thenReturn(sliceElement);
        Mockito.when(sliceElement.getType()).thenReturn(ImmutableList.of(typeRef));
        try {
            invoke(this.builder, "generateExtensionAttributes",
                    new Class<?>[] {TypeInformation.class, IElementTreeNode.class}, information, root);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("expected Extension"));
        }
    }

    @Test
    public void generateAttributeForExtensionRequiresUniqueProfile() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTreeNode extensionNode = Mockito.mock(IElementTreeNode.class);
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(extensionNode.getId()).thenReturn("Patient.extension:myslice");
        Mockito.when(extensionNode.getSnapshotElement()).thenReturn(element);
        Mockito.when(element.getId()).thenReturn(Optional.of("Patient.extension:myslice"));
        Mockito.when(element.getType()).thenReturn(ImmutableList.of());
        try {
            invoke(this.builder, "generateAttributeForExtension",
                    new Class<?>[] {TypeInformation.class, boolean.class, boolean.class, IElementTreeNode.class},
                    information, Boolean.TRUE, Boolean.FALSE, extensionNode);
            fail("Expected GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("not present or not unique"));
        }
    }

    // ------------------------------------------------------------------
    // fixed / pattern values
    // ------------------------------------------------------------------

    @Test
    public void isElementExcludedFromFixedValuesDetectsExcludedElements() throws Throwable {
        final IElementTreeNode profileNode = Mockito.mock(IElementTreeNode.class);
        Mockito.when(profileNode.getId()).thenReturn("TestStructure.meta.profile");
        assertTrue((Boolean) invoke(this.builder, "isElementExcludedFromFixedValues",
                new Class<?>[] {IElementTreeNode.class}, profileNode));

        final IElementTreeNode urlNode = Mockito.mock(IElementTreeNode.class);
        Mockito.when(urlNode.getId()).thenReturn("Extension.url");
        assertTrue((Boolean) invoke(this.builder, "isElementExcludedFromFixedValues",
                new Class<?>[] {IElementTreeNode.class}, urlNode));

        final IElementTreeNode regularNode = Mockito.mock(IElementTreeNode.class);
        Mockito.when(regularNode.getId()).thenReturn("TestStructure.name");
        assertFalse((Boolean) invoke(this.builder, "isElementExcludedFromFixedValues",
                new Class<?>[] {IElementTreeNode.class}, regularNode));
    }

    private IElementTreeNode leafNodeWithFixedValue(final String elementId, final String localName) throws Exception {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        final IElementTree tree = Mockito.mock(IElementTree.class);
        stubTreeWithUrl(tree, node);
        Mockito.when(node.getId()).thenReturn(elementId);
        Mockito.when(node.getLocalName()).thenReturn(localName);
        Mockito.when(node.hasChildren()).thenReturn(false);
        Mockito.when(node.hasSlices()).thenReturn(false);
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(node.getSnapshotElement()).thenReturn(element);
        Mockito.when(element.getId()).thenReturn(Optional.of(elementId));
        Mockito.when(element.getPath()).thenReturn(Optional.of(elementId));
        final IPrimitiveTypeAccessor fixed = Mockito.mock(IPrimitiveTypeAccessor.class);
        final ITypeAccessor fixedAccessor = fixed;
        Mockito.when(fixed.getStringifiedValue()).thenReturn(Optional.empty());
        Mockito.when(element.getFixed()).thenReturn(Optional.of(fixedAccessor));
        Mockito.when(element.getPattern()).thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(ImmutableSet.of(this.mappedType(STRING_TYPE)));
        return node;
    }

    @Test
    public void generateFixedValueForNodeValueUsesPrimitiveFixedValue() throws Throwable {
        final IElementTreeNode node = this.leafNodeWithFixedValue("TestStructure.value", "value");

        final Optional<?> result = (Optional<?>) invoke(this.builder, "generateFixedValueForNodeValue",
                new Class<?>[] {IElementTreeNode.class}, node);

        assertTrue(result.isPresent());
        final ITypeFixedValue fixedValue = (ITypeFixedValue) result.get();
        assertEquals("TestStructure.value", fixedValue.getElementId());
        assertEquals("TestStructure.value", fixedValue.getElementPath());
        assertEquals("value", fixedValue.getLocalName());
        assertEquals(STRING_TYPE, fixedValue.getType());
        assertFalse(fixedValue.isComplex());
        assertTrue(fixedValue.getComponentValues().isEmpty());
    }

    @Test
    public void generateFixedValueForNodeValueIsEmptyWithoutFixedValue() throws Throwable {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        final IElementTree tree = Mockito.mock(IElementTree.class);
        stubTreeWithUrl(tree, node);
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(node.getSnapshotElement()).thenReturn(element);
        Mockito.when(element.getFixed()).thenReturn(Optional.empty());
        Mockito.when(element.getPattern()).thenReturn(Optional.empty());

        final Optional<?> result = (Optional<?>) invoke(this.builder, "generateFixedValueForNodeValue",
                new Class<?>[] {IElementTreeNode.class}, node);

        assertFalse(result.isPresent());
    }

    @Test
    public void generateFixedValuesForNodeStartsNewTypeForNestedElements() throws Throwable {
        final TypeInformation nestedType = this.newTypeInformation();
        final Map<String, TypeInformation> targetTypes = new HashMap<>();
        targetTypes.put("TestStructure.nested", nestedType);
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        Mockito.when(node.getId()).thenReturn("TestStructure.nested");
        Mockito.when(node.getChildren()).thenReturn(ImmutableList.of());
        Mockito.when(node.hasSlices()).thenReturn(false);

        final ImmutableList<?> result = (ImmutableList<?>) invoke(this.builder, "generateFixedValuesForNode",
                new Class<?>[] {IElementTreeNode.class, Map.class}, node, targetTypes);

        assertTrue(result.isEmpty());
        assertTrue(nestedType.getFixedValues().isEmpty());
    }

    @Test
    public void generateFixedValuesForNodeSkipsExcludedElements() throws Throwable {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        Mockito.when(node.getId()).thenReturn("TestStructure.meta.profile");
        Mockito.when(node.hasChildren()).thenReturn(false);
        Mockito.when(node.hasSlices()).thenReturn(false);

        final ImmutableList<?> result = (ImmutableList<?>) invoke(this.builder, "generateFixedValuesForNode",
                new Class<?>[] {IElementTreeNode.class, Map.class}, node, new HashMap<String, TypeInformation>());

        assertTrue(result.isEmpty());
    }

    @Test
    public void generateFixedValuesForNodeCollectsNodeValue() throws Throwable {
        final IElementTreeNode node = this.leafNodeWithFixedValue("TestStructure.value", "value");

        final ImmutableList<?> result = (ImmutableList<?>) invoke(this.builder, "generateFixedValuesForNode",
                new Class<?>[] {IElementTreeNode.class, Map.class}, node, new HashMap<String, TypeInformation>());

        assertEquals(1, result.size());
        final ITypeFixedValue fixedValue = (ITypeFixedValue) result.get(0);
        assertEquals("TestStructure.value", fixedValue.getElementId());
    }

    @Test
    public void generateFixedValuesForChildNodesCombinesChildValues() throws Throwable {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        final IElementTree tree = Mockito.mock(IElementTree.class);
        stubTreeWithUrl(tree, node);
        Mockito.when(node.getId()).thenReturn("TestStructure.complex");
        Mockito.when(node.getLocalName()).thenReturn("complex");
        final IElementDefinitionAccessor nodeElement = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(node.getSnapshotElement()).thenReturn(nodeElement);
        Mockito.when(nodeElement.getId()).thenReturn(Optional.of("TestStructure.complex"));
        Mockito.when(nodeElement.getPath()).thenReturn(Optional.of("TestStructure.complex"));

        final IElementTreeNode child = this.leafNodeWithFixedValue("TestStructure.complex.value", "value");
        Mockito.when(node.getChildren()).thenReturn(ImmutableList.of(child));

        final Optional<?> result = (Optional<?>) invoke(this.builder, "generateFixedValuesForChildNodes",
                new Class<?>[] {IElementTreeNode.class, Map.class}, node, new HashMap<String, TypeInformation>());

        assertTrue(result.isPresent());
        final ITypeFixedValue combined = (ITypeFixedValue) result.get();
        assertEquals("TestStructure.complex", combined.getElementId());
        assertEquals(1, combined.getComponentValues().size());
        assertEquals("value", combined.getComponentValues().get(0).getLocalName());
    }

    @Test
    public void generateFixedValuesProcessesRootElement() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);
        Mockito.when(tree.getRootNode()).thenReturn(root);
        Mockito.when(root.getId()).thenReturn("TestStructure");
        Mockito.when(root.getChildren()).thenReturn(ImmutableList.of());
        Mockito.when(root.hasSlices()).thenReturn(false);

        invoke(this.builder, "generateFixedValues", new Class<?>[] {TypeInformation.class, IElementTree.class},
                information, tree);

        assertTrue(information.getFixedValues().isEmpty());
    }

    @Test
    public void generateFixedValuesForTypeProcessesChildren() throws Throwable {
        final TypeInformation information = this.newTypeInformation();
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);
        Mockito.when(root.getId()).thenReturn("TestStructure");
        Mockito.when(root.getChildren()).thenReturn(ImmutableList.of());
        Mockito.when(root.hasSlices()).thenReturn(Boolean.TRUE);

        invoke(this.builder, "generateFixedValuesForType",
                new Class<?>[] {TypeInformation.class, IElementTreeNode.class, Map.class}, information, root,
                new HashMap<String, TypeInformation>());

        assertTrue(information.getFixedValues().isEmpty());
    }

    // ------------------------------------------------------------------
    // getTypeForFixedValue
    // ------------------------------------------------------------------

    @Test
    public void getTypeForFixedValueReturnsSingleType() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of("TestStructure.value"));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(ImmutableSet.of(this.mappedType(STRING_TYPE)));

        final Optional<?> result = (Optional<?>) invoke(this.builder, "getTypeForFixedValue",
                new Class<?>[] {IElementDefinitionAccessor.class, URI.class}, element, SD_URI);

        assertTrue(result.isPresent());
        assertEquals(STRING_TYPE, ((IMappedType) result.get()).getType().orElseThrow());
    }

    @Test
    public void getTypeForFixedValueIsEmptyForAmbiguousTypes() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of("TestStructure.choice"));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(ImmutableSet.of(this.mappedType(STRING_TYPE), this.mappedType(CLASS_TYPE)));

        final Optional<?> result = (Optional<?>) invoke(this.builder, "getTypeForFixedValue",
                new Class<?>[] {IElementDefinitionAccessor.class, URI.class}, element, SD_URI);

        assertFalse(result.isPresent());
    }

    @Test
    public void getTypeForFixedValueIsEmptyIfNoTypesFound() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenReturn(ImmutableSet.of());

        final Optional<?> result = (Optional<?>) invoke(this.builder, "getTypeForFixedValue",
                new Class<?>[] {IElementDefinitionAccessor.class, URI.class}, element, SD_URI);

        assertFalse(result.isPresent());
    }

    @Test
    public void getTypeForFixedValueIsEmptyOnGeneratorException() throws Throwable {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of("TestStructure.broken"));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.eq(element), Mockito.any()))
                .thenThrow(new TypeLocatorException("broken"));

        final Optional<?> result = (Optional<?>) invoke(this.builder, "getTypeForFixedValue",
                new Class<?>[] {IElementDefinitionAccessor.class, URI.class}, element, SD_URI);

        assertFalse(result.isPresent());
    }
}
