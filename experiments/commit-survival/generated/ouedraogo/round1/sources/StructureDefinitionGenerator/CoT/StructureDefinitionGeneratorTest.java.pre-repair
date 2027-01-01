package de.fhlintstone.generator.structuredefinition;

import ca.uhn.fhir.model.api.annotation.Binding;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.Description;
import ca.uhn.fhir.model.api.annotation.Extension;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link StructureDefinitionGenerator}.
 */
public class StructureDefinitionGeneratorTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/TestStructure");

    private static final ClassName TARGET_CLASS_NAME =
            ClassName.get("de.fhlintstone.model.r4", "TestStructure");
    private static final ClassName SUPER_CLASS_NAME =
            ClassName.get("de.fhlintstone.fhir.base", "DomainResource");
    private static final ClassName STRING_TYPE =
            ClassName.get("ca.uhn.fhir.model.primitive", "StringType");
    private static final ClassName INTEGER_TYPE =
            ClassName.get("ca.uhn.fhir.model.primitive", "IntegerType");
    private static final ClassName ADDRESS_TYPE =
            ClassName.get("de.fhlintstone.model.r4", "Address");
    private static final ClassName EXTENSION_TYPE =
            ClassName.get("de.fhlintstone.model.r4", "Extension");
    private static final ClassName NESTED_CLASS_NAME =
            ClassName.get("de.fhlintstone.model.r4", "TestStructureComponent");

    private static final Class<?>[] ATTRIBUTE_PARAMETERS = new Class<?>[]{ITypeAttribute.class};
    private static final Class<?>[] OPTIONAL_TYPE_PARAMETERS =
            new Class<?>[]{ITypeAttribute.class, Optional.class};
    private static final Class<?>[] COLLECTION_TYPE_PARAMETERS =
            new Class<?>[]{ITypeAttribute.class, ClassName.class};
    private static final Class<?>[] FIXED_VALUE_RULE_PARAMETERS =
            new Class<?>[]{ITypeFixedValue.class, Optional.class};

    private IFrameworkTypeLocator frameworkTypeLocator;
    private ICodeEmitter codeEmitter;
    private ProcessConfiguration processConfiguration;
    private StructureDefinitionGenerator generator;

    @Before
    public void setUp() {
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.codeEmitter = Mockito.mock(ICodeEmitter.class);
        this.processConfiguration =
                Mockito.mock(ProcessConfiguration.class, Mockito.RETURNS_DEEP_STUBS);
        this.generator = new StructureDefinitionGenerator(this.frameworkTypeLocator, this.codeEmitter);

        Mockito.when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(Mockito.any()))
                .thenReturn(false);
        Mockito.when(this.frameworkTypeLocator.determinePrimitiveType(Mockito.any()))
                .thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.getBaseCastingMethod(Mockito.any()))
                .thenReturn(Optional.empty());
    }

    // ------------------------------------------------------------------
    // basic functional tests
    // ------------------------------------------------------------------

    @Test
    public void testGeneratorIsAnIStructureDefinitionGeneratorAndUsesItsCollaborators()
            throws Exception {
        assertTrue(this.generator instanceof IStructureDefinitionGenerator);

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        this.generator.generate(this.processConfiguration, typeInformation);

        Mockito.verify(this.codeEmitter).generate(Mockito.any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateEmitsTopLevelClassWithHeaderData() throws Exception {
        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);

        this.generator.generate(this.processConfiguration, typeInformation);

        final ITopLevelClass emitted = captureEmittedTopLevelClass();
        assertTrue(emitted instanceof TopLevelClass);
        final ClassData classData = (ClassData) emitted;

        assertTrue(classData.getAttributes().isEmpty());
        assertTrue(classData.getFixedValueRules().isEmpty());
        assertTrue(((TopLevelClass) emitted).getNestedClasses().isEmpty());

        Mockito.verify(this.frameworkTypeLocator).isDerivedFromPrimitiveType(SUPER_CLASS_NAME);
        Mockito.verify(this.codeEmitter).generate(Mockito.any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateSupportsAllConfiguredClassInstantiations() throws Exception {
        for (final StructureClassInstantiation instantiation : StructureClassInstantiation.values()) {
            final ITypeInformation typeInformation =
                    createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
            final StructureDefinitionClassConfiguration configuration =
                    Mockito.mock(StructureDefinitionClassConfiguration.class);
            Mockito.when(configuration.getInstantiation()).thenReturn(instantiation);
            Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.of(configuration));

            this.generator.generate(this.processConfiguration, typeInformation);
        }

        Mockito.verify(this.codeEmitter,
                Mockito.times(StructureClassInstantiation.values().length))
                .generate(Mockito.any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateTransfersAttributesIntoGeneratedClass() throws Exception {
        final ITypeAttribute first = createAttribute("birthDate", STRING_TYPE, 0, 1);
        final ITypeAttribute second = createAttribute("gender", STRING_TYPE, 0, 1);

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(first, second));

        this.generator.generate(this.processConfiguration, typeInformation);

        final ClassData classData = (ClassData) captureEmittedTopLevelClass();
        assertEquals(2, classData.getAttributes().size());

        Mockito.verify(this.frameworkTypeLocator, Mockito.times(2)).determinePrimitiveType(STRING_TYPE);
        Mockito.verify(this.frameworkTypeLocator, Mockito.times(2))
                .isDerivedFromPrimitiveType(STRING_TYPE);
    }

    @Test
    public void testGenerateTransfersFixedValueRulesIntoGeneratedClass() throws Exception {
        final ITypeFixedValue fixedValue =
                createSimpleFixedValue("TestStructure.status", "status", STRING_TYPE, "active", true);

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of(fixedValue));

        this.generator.generate(this.processConfiguration, typeInformation);

        final ClassData classData = (ClassData) captureEmittedTopLevelClass();
        assertEquals(1, classData.getFixedValueRules().size());

        final IFixedValueRule rule = classData.getFixedValueRules().get(0);
        assertEquals("TestStructure.status", rule.getPath());
        assertEquals("status", rule.getPropertyName());
        assertEquals(Optional.empty(), rule.getPrefix());
        assertEquals(STRING_TYPE.toString(), rule.getPropertyType().toString());
        assertEquals(Optional.of("active"), rule.getValue());
        assertTrue(rule.isLiteral());
    }

    @Test
    public void testGenerateTransfersNestedTypesIncludingTheirOwnContent() throws Exception {
        final ITypeAttribute nestedAttribute = createAttribute("family", STRING_TYPE, 0, 1);
        final ITypeFixedValue nestedFixedValue = createSimpleFixedValue(
                "TestStructure.name.use", "use", STRING_TYPE, "official", false);

        final ITypeInformation nestedType = createNestedTypeInformation(NESTED_CLASS_NAME, "TestStructure.name");
        Mockito.when(nestedType.getAttributes()).thenReturn(ImmutableList.of(nestedAttribute));
        Mockito.when(nestedType.getFixedValues()).thenReturn(ImmutableList.of(nestedFixedValue));

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedType));

        this.generator.generate(this.processConfiguration, typeInformation);

        final TopLevelClass emitted = (TopLevelClass) captureEmittedTopLevelClass();
        assertEquals(1, emitted.getNestedClasses().size());

        final INestedClass nestedClass = emitted.getNestedClasses().get(0);
        assertTrue(nestedClass instanceof NestedClass);
        final ClassData nestedClassData = (ClassData) nestedClass;
        assertEquals(1, nestedClassData.getAttributes().size());
        assertEquals(1, nestedClassData.getFixedValueRules().size());
        assertEquals("use", nestedClassData.getFixedValueRules().get(0).getPropertyName());
    }

    // ------------------------------------------------------------------
    // edge cases and exception handling of generate(...)
    // ------------------------------------------------------------------

    @Test
    public void testGenerateThrowsGeneratorExceptionWhenTargetTypeNameIsNotAClassName() {
        final ITypeInformation typeInformation = createTopLevelTypeInformation(
                ParameterizedTypeName.get(ClassName.get(List.class), TARGET_CLASS_NAME),
                STRUCTURE_DEFINITION_URI);

        final GeneratorException exception = assertThrows(GeneratorException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));

        assertTrue(exception.getMessage().contains("is not a ClassName"));
        assertTrue(exception.getMessage().contains("TestStructure"));
    }

    @Test
    public void testGenerateDoesNotEmitAnyCodeWhenTargetTypeNameIsNotAClassName() {
        final ITypeInformation typeInformation = createTopLevelTypeInformation(
                TypeName.VOID, STRUCTURE_DEFINITION_URI);

        assertThrows(GeneratorException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateThrowsWhenTopLevelConfigurationIsMissing() {
        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));
    }

    @Test
    public void testGenerateThrowsWhenParentTypeNameIsMissing() {
        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getParentTypeName()).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));
    }

    @Test
    public void testGeneratePropagatesGeneratorExceptionOfCodeEmitter() throws Exception {
        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.doThrow(new GeneratorException("cannot emit code"))
                .when(this.codeEmitter).generate(Mockito.any(ITopLevelClass.class));

        final GeneratorException exception = assertThrows(GeneratorException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));

        assertEquals("cannot emit code", exception.getMessage());
    }

    @Test
    public void testGenerateThrowsWhenNestedTypeHasNoNestedConfiguration() {
        final ITypeInformation nestedType = createNestedTypeInformation(NESTED_CLASS_NAME, "TestStructure.name");
        Mockito.when(nestedType.getNestedConfiguration()).thenReturn(Optional.empty());

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedType));

        assertThrows(NoSuchElementException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));
    }

    @Test
    public void testGenerateThrowsWhenNestedTypeHasNoElementId() {
        final ITypeInformation nestedType = createNestedTypeInformation(NESTED_CLASS_NAME, "TestStructure.name");
        Mockito.when(nestedType.getElementId()).thenReturn(Optional.empty());

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedType));

        assertThrows(NoSuchElementException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));
    }

    @Test
    public void testGenerateThrowsClassCastExceptionWhenNestedTypeNameIsNotAClassName() {
        final ITypeInformation nestedType = createNestedTypeInformation(NESTED_CLASS_NAME, "TestStructure.name");
        Mockito.when(nestedType.getTypeName())
                .thenReturn(ParameterizedTypeName.get(ClassName.get(List.class), NESTED_CLASS_NAME));

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedType));

        assertThrows(ClassCastException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));
    }

    @Test
    public void testGenerateFailsWhenExtensionAttributeHasNoExtensionUrl() {
        final ITypeAttribute attribute = createAttribute("_testExtension", EXTENSION_TYPE, 0, 1);
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(attribute));

        assertThrows(NoSuchElementException.class,
                () -> this.generator.generate(this.processConfiguration, typeInformation));
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateWarnsWithoutValueWhenFixedValueCannotBeStringified() throws Exception {
        final ITypeFixedValue fixedValue =
                createSimpleFixedValue("TestStructure.status", "status", STRING_TYPE, "active", true);
        Mockito.when(fixedValue.getValue()).thenReturn(Optional.empty());

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of(fixedValue));

        this.generator.generate(this.processConfiguration, typeInformation);

        final ClassData classData = (ClassData) captureEmittedTopLevelClass();
        assertEquals(1, classData.getFixedValueRules().size());
        assertFalse(classData.getFixedValueRules().get(0).getValue().isPresent());
    }

    @Test
    public void testGenerateCreatesPrefixedRulesForComplexFixedValues() throws Exception {
        final ITypeFixedValue component = createSimpleFixedValue(
                "TestStructure.name.family", "family", STRING_TYPE, "Flintstone", false);
        final ITypeFixedValue parent = createComplexFixedValue(
                "TestStructure.name", "name", ADDRESS_TYPE, ImmutableList.of(component));

        final ITypeInformation typeInformation =
                createTopLevelTypeInformation(TARGET_CLASS_NAME, STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of(parent));

        this.generator.generate(this.processConfiguration, typeInformation);

        final ClassData classData = (ClassData) captureEmittedTopLevelClass();
        assertEquals(1, classData.getFixedValueRules().size());

        final IFixedValueRule rule = classData.getFixedValueRules().get(0);
        assertEquals("name", rule.getPropertyName());
        assertEquals(1, rule.getProperties().size());

        final IFixedValueRule componentRule = rule.getProperties().get(0);
        assertEquals(Optional.of("name"), componentRule.getPrefix());
        assertEquals("family", componentRule.getPropertyName());
        assertEquals(Optional.of("Flintstone"), componentRule.getValue());
    }

    // ------------------------------------------------------------------
    // private helper: getAttributeDescription(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetAttributeDescriptionCombinesShortAndFullDefinition() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("The birth date"));
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("Date of birth of the patient."));

        final Optional<String> description =
                invokePrivate("getAttributeDescription", ATTRIBUTE_PARAMETERS, attribute);

        assertTrue(description.isPresent());
        assertEquals("The birth date\n\nDate of birth of the patient.", description.get());
    }

    @Test
    public void testGetAttributeDescriptionUsesShortDefinitionOnly() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("The birth date"));

        final Optional<String> description =
                invokePrivate("getAttributeDescription", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(Optional.of("The birth date"), description);
    }

    @Test
    public void testGetAttributeDescriptionUsesFullDefinitionOnly() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("Date of birth."));

        final Optional<String> description =
                invokePrivate("getAttributeDescription", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(Optional.of("Date of birth."), description);
    }

    @Test
    public void testGetAttributeDescriptionFallsBackToFhirElementName() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);

        final Optional<String> description =
                invokePrivate("getAttributeDescription", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(
                Optional.of("FHIR element birthDate (no further definition provided in the model)."),
                description);
    }

    // ------------------------------------------------------------------
    // private helper: getAttributeAnnotations(...) and annotation generators
    // ------------------------------------------------------------------

    @Test
    public void testGetAttributeAnnotationsAlwaysContainsChildAnnotation() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);

        final List<IClassAttributeAnnotation> annotations = toAnnotationList(
                invokePrivate("getAttributeAnnotations", ATTRIBUTE_PARAMETERS, attribute));

        assertEquals(1, annotations.size());
        assertEquals(ClassName.get(Child.class), annotations.get(0).getAnnotation());
        assertEquals("birthDate", annotations.get(0).getParameters().get("name"));
        assertFalse(annotations.get(0).getParameters().containsKey("min"));
        assertFalse(annotations.get(0).getParameters().containsKey("max"));
    }

    @Test
    public void testGetAttributeAnnotationsOrdersChildExtensionDescriptionAndBinding() throws Exception {
        final ITypeAttribute attribute = createAttribute("gender", STRING_TYPE, 0, 1);
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/StructureDefinition/ext-gender"));
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("Gender"));
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("The gender."));
        Mockito.when(attribute.getBindingValueSet())
                .thenReturn(Optional.of("http://terminology.hl7.org/ValueSet/administrative-gender"));

        final List<IClassAttributeAnnotation> annotations = toAnnotationList(
                invokePrivate("getAttributeAnnotations", ATTRIBUTE_PARAMETERS, attribute));

        assertEquals(4, annotations.size());
        assertEquals(ClassName.get(Child.class), annotations.get(0).getAnnotation());
        assertEquals(ClassName.get(Extension.class), annotations.get(1).getAnnotation());
        assertEquals(ClassName.get(Description.class), annotations.get(2).getAnnotation());
        assertEquals(ClassName.get(Binding.class), annotations.get(3).getAnnotation());
    }

    @Test
    public void testGetAttributeAnnotationsOmitsDescriptionWithoutTexts() throws Exception {
        final ITypeAttribute attribute = createAttribute("gender", STRING_TYPE, 0, 1);

        final List<IClassAttributeAnnotation> annotations = toAnnotationList(
                invokePrivate("getAttributeAnnotations", ATTRIBUTE_PARAMETERS, attribute));

        assertEquals(1, annotations.size());
    }

    @Test
    public void testGenerateAttributeAnnotationChildIncludesCardinalityTypeAndModifier() throws Exception {
        final ITypeAttribute attribute = createAttribute("identifier", STRING_TYPE, 1, 2);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(
                createMappedType(Optional.of("string"), Optional.of(STRING_TYPE)),
                createMappedType(Optional.of("uri"), Optional.of(ADDRESS_TYPE))));
        Mockito.when(attribute.isModifier()).thenReturn(true);

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationChild", ATTRIBUTE_PARAMETERS, attribute);
        final var parameters = annotation.getParameters();

        assertEquals(ClassName.get(Child.class), annotation.getAnnotation());
        assertEquals("identifier", parameters.get("name"));
        assertEquals(1, parameters.get("min"));
        assertEquals(2, parameters.get("max"));
        assertEquals(Boolean.TRUE, parameters.get("modifier"));
        assertArrayEquals(new TypeName[]{STRING_TYPE, ADDRESS_TYPE}, (TypeName[]) parameters.get("type"));
    }

    @Test
    public void testGenerateAttributeAnnotationChildOmitsDefaultCardinality() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationChild", ATTRIBUTE_PARAMETERS, attribute);

        final var parameters = annotation.getParameters();
        assertFalse(parameters.containsKey("min"));
        assertFalse(parameters.containsKey("max"));
        assertFalse(parameters.containsKey("type"));
        assertFalse(parameters.containsKey("modifier"));
    }

    @Test
    public void testGenerateAttributeAnnotationChildFiltersModelTypesWithoutType() throws Exception {
        final ITypeAttribute attribute = createAttribute("value", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(
                createMappedType(Optional.of("string"), Optional.of(STRING_TYPE)),
                createMappedType(Optional.empty(), Optional.empty())));

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationChild", ATTRIBUTE_PARAMETERS, attribute);

        assertArrayEquals(new TypeName[]{STRING_TYPE}, (TypeName[]) annotation.getParameters().get("type"));
    }

    @Test
    public void testGenerateAttributeAnnotationExtensionCarriesUrlAndModifier() throws Exception {
        final ITypeAttribute attribute = createAttribute("_ext", EXTENSION_TYPE, 0, 1);
        Mockito.when(attribute.isModifier()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/StructureDefinition/ext-test"));

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationExtension", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(ClassName.get(Extension.class), annotation.getAnnotation());
        assertEquals(Boolean.TRUE, annotation.getParameters().get("isModifier"));
        assertEquals("http://example.org/StructureDefinition/ext-test",
                annotation.getParameters().get("url"));
    }

    @Test
    public void testGenerateAttributeAnnotationExtensionWithoutModifier() throws Exception {
        final ITypeAttribute attribute = createAttribute("_ext", EXTENSION_TYPE, 0, 1);
        Mockito.when(attribute.getExtensionUrl())
                .thenReturn(Optional.of("http://example.org/StructureDefinition/ext-test"));

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationExtension", ATTRIBUTE_PARAMETERS, attribute);

        assertFalse(annotation.getParameters().containsKey("isModifier"));
    }

    @Test
    public void testGenerateAttributeAnnotationExtensionRequiresAnUrl() {
        final ITypeAttribute attribute = createAttribute("_ext", EXTENSION_TYPE, 0, 1);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> invokePrivate("generateAttributeAnnotationExtension", ATTRIBUTE_PARAMETERS, attribute));
    }

    @Test
    public void testGenerateAttributeAnnotationDescriptionUsesBothTexts() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("Birth date"));
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("The date of birth."));

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationDescription", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(ClassName.get(Description.class), annotation.getAnnotation());
        assertEquals("The date of birth.", annotation.getParameters().get("value"));
        assertEquals("Birth date", annotation.getParameters().get("shortDefinition"));
    }

    @Test
    public void testGenerateAttributeAnnotationDescriptionWithShortTextOnly() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("Birth date"));

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationDescription", ATTRIBUTE_PARAMETERS, attribute);

        assertFalse(annotation.getParameters().containsKey("value"));
        assertEquals("Birth date", annotation.getParameters().get("shortDefinition"));
    }

    @Test
    public void testGenerateAttributeAnnotationBindingCarriesValueSet() throws Exception {
        final ITypeAttribute attribute = createAttribute("gender", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getBindingValueSet())
                .thenReturn(Optional.of("http://terminology.hl7.org/ValueSet/administrative-gender"));

        final IClassAttributeAnnotation annotation = invokePrivate(
                "generateAttributeAnnotationBinding", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(ClassName.get(Binding.class), annotation.getAnnotation());
        assertEquals("http://terminology.hl7.org/ValueSet/administrative-gender",
                annotation.getParameters().get("valueSet"));
    }

    // ------------------------------------------------------------------
    // private helper: types, primitive types and accessor modes
    // ------------------------------------------------------------------

    @Test
    public void testGetAttributePrimitiveTypeIsEmptyForRepeatingElements() throws Exception {
        final ITypeAttribute attribute = createAttribute("name", STRING_TYPE, 0, 2);

        final Optional<TypeName> primitiveType =
                invokePrivate("getAttributePrimitiveType", ATTRIBUTE_PARAMETERS, attribute);

        assertFalse(primitiveType.isPresent());
        Mockito.verify(this.frameworkTypeLocator, Mockito.never()).determinePrimitiveType(Mockito.any());
    }

    @Test
    public void testGetAttributePrimitiveTypeDelegatesToFrameworkTypeLocator() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);
        Mockito.when(this.frameworkTypeLocator.determinePrimitiveType(STRING_TYPE))
                .thenReturn(Optional.of(TypeName.get(String.class)));

        final Optional<TypeName> primitiveType =
                invokePrivate("getAttributePrimitiveType", ATTRIBUTE_PARAMETERS, attribute);

        assertTrue(primitiveType.isPresent());
        assertEquals(TypeName.get(String.class).toString(), primitiveType.get().toString());
    }

    @Test
    public void testGetActualAttributeTypeUsesPlainTypeForNonRepeatingElements() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);

        final TypeName actualType = invokePrivate("getActualAttributeType", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(STRING_TYPE.toString(), actualType.toString());
    }

    @Test
    public void testGetActualAttributeTypeWrapsRepeatingElementsInList() throws Exception {
        final ITypeAttribute attribute = createAttribute("address", ADDRESS_TYPE, 0, Integer.MAX_VALUE);

        final TypeName actualType = invokePrivate("getActualAttributeType", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(ParameterizedTypeName.get(ClassName.get(List.class), ADDRESS_TYPE).toString(),
                actualType.toString());
    }

    @Test
    public void testGetActualAttributeTypeBoxesPrimitiveTypesForRepeatingElements() throws Exception {
        final ITypeAttribute attribute = createAttribute("repeats", TypeName.INT, 0, 3);

        final TypeName actualType = invokePrivate("getActualAttributeType", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(ParameterizedTypeName.get(ClassName.get(List.class), TypeName.INT.box()).toString(),
                actualType.toString());
    }

    @Test
    public void testGetAttributeCreationTypeUsesArrayListForRepeatingElements() throws Exception {
        final ITypeAttribute attribute = createAttribute("address", ADDRESS_TYPE, 0, 4);

        final TypeName creationType = invokePrivate("getAttributeCreationType", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(ParameterizedTypeName.get(ClassName.get(ArrayList.class), ADDRESS_TYPE).toString(),
                creationType.toString());
    }

    @Test
    public void testGetAttributeCreationTypeUsesPlainTypeForNonRepeatingElements() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", INTEGER_TYPE, 0, 1);

        final TypeName creationType = invokePrivate("getAttributeCreationType", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(INTEGER_TYPE.toString(), creationType.toString());
    }

    @Test
    public void testGetAttributeCollectionTypeHonoursRequestedCollectionType() throws Exception {
        final ITypeAttribute attribute = createAttribute("address", ADDRESS_TYPE, 0, 2);

        final TypeName listType = invokePrivate(
                "getAttributeCollectionType", COLLECTION_TYPE_PARAMETERS, attribute, ClassName.get(List.class));
        final TypeName arrayListType = invokePrivate(
                "getAttributeCollectionType", COLLECTION_TYPE_PARAMETERS, attribute, ClassName.get(ArrayList.class));

        assertEquals(ParameterizedTypeName.get(ClassName.get(List.class), ADDRESS_TYPE).toString(),
                listType.toString());
        assertEquals(ParameterizedTypeName.get(ClassName.get(ArrayList.class), ADDRESS_TYPE).toString(),
                arrayListType.toString());
    }

    @Test
    public void testGetAttributeAccessorGenerationModeForSingleTypeElements() throws Exception {
        final ITypeAttribute primitive = createAttribute("birthDate", STRING_TYPE, 0, 1);
        final ITypeAttribute element = createAttribute("address", ADDRESS_TYPE, 0, 1);
        final ITypeAttribute repeatingPrimitive = createAttribute("name", STRING_TYPE, 0, 3);
        final ITypeAttribute repeatingElement = createAttribute("address", ADDRESS_TYPE, 0, 3);

        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                invokePrivate("getAttributeAccessorGenerationMode", OPTIONAL_TYPE_PARAMETERS,
                        primitive, Optional.of(TypeName.get(String.class))));
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                invokePrivate("getAttributeAccessorGenerationMode", OPTIONAL_TYPE_PARAMETERS,
                        element, Optional.empty()));
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE,
                invokePrivate("getAttributeAccessorGenerationMode", OPTIONAL_TYPE_PARAMETERS,
                        repeatingPrimitive, Optional.of(TypeName.get(String.class))));
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT,
                invokePrivate("getAttributeAccessorGenerationMode", OPTIONAL_TYPE_PARAMETERS,
                        repeatingElement, Optional.empty()));
    }

    @Test
    public void testGetAttributeAccessorGenerationModeForMultiTypeElements() throws Exception {
        final ITypeAttribute multiType = createAttribute("value", STRING_TYPE, 0, 1);
        Mockito.when(multiType.getModelTypes()).thenReturn(ImmutableList.of(
                createMappedType(Optional.of("string"), Optional.of(STRING_TYPE)),
                createMappedType(Optional.of("integer"), Optional.of(INTEGER_TYPE))));

        final ITypeAttribute repeatingMultiType = createAttribute("value", STRING_TYPE, 0, 5);
        Mockito.when(repeatingMultiType.getModelTypes()).thenReturn(ImmutableList.of(
                createMappedType(Optional.of("string"), Optional.of(STRING_TYPE)),
                createMappedType(Optional.of("integer"), Optional.of(INTEGER_TYPE))));

        assertEquals(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING,
                invokePrivate("getAttributeAccessorGenerationMode", OPTIONAL_TYPE_PARAMETERS,
                        multiType, Optional.of(TypeName.get(String.class))));
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING,
                invokePrivate("getAttributeAccessorGenerationMode", OPTIONAL_TYPE_PARAMETERS,
                        repeatingMultiType, Optional.of(TypeName.get(String.class))));
    }

    @Test
    public void testGetPropertyTypesContainsOnlyPresentTypeCodes() throws Exception {
        final ITypeAttribute attribute = createAttribute("value", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(
                createMappedType(Optional.of("string"), Optional.of(STRING_TYPE)),
                createMappedType(Optional.empty(), Optional.empty()),
                createMappedType(Optional.of("integer"), Optional.of(INTEGER_TYPE))));

        final Iterable<String> propertyTypes =
                invokePrivate("getPropertyTypes", ATTRIBUTE_PARAMETERS, attribute);
        final List<String> collected = new ArrayList<>();
        propertyTypes.forEach(collected::add);

        assertEquals(Arrays.asList("string", "integer"), collected);
    }

    @Test
    public void testGetPropertyTypesIsEmptyWithoutTypeCodes() throws Exception {
        final ITypeAttribute attribute = createAttribute("value", STRING_TYPE, 0, 1);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(
                createMappedType(Optional.empty(), Optional.of(STRING_TYPE))));

        final Iterable<String> propertyTypes =
                invokePrivate("getPropertyTypes", ATTRIBUTE_PARAMETERS, attribute);
        final List<String> collected = new ArrayList<>();
        propertyTypes.forEach(collected::add);

        assertTrue(collected.isEmpty());
    }

    @Test
    public void testGetBaseCastingMethodDelegatesToFrameworkTypeLocator() throws Exception {
        final ITypeAttribute attribute = createAttribute("birthDate", STRING_TYPE, 0, 1);
        Mockito.when(this.frameworkTypeLocator.getBaseCastingMethod(STRING_TYPE))
                .thenReturn(Optional.of("castToString"));

        final Optional<String> castingMethod =
                invokePrivate("getBaseCastingMethod", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(Optional.of("castToString"), castingMethod);
        Mockito.verify(this.frameworkTypeLocator).getBaseCastingMethod(STRING_TYPE);
    }

    @Test
    public void testGetBaseCastingMethodIsOptional() throws Exception {
        final ITypeAttribute attribute = createAttribute("address", ADDRESS_TYPE, 0, 1);

        final Optional<String> castingMethod =
                invokePrivate("getBaseCastingMethod", ATTRIBUTE_PARAMETERS, attribute);

        assertEquals(Optional.empty(), castingMethod);
    }

    // ------------------------------------------------------------------
    // private helper: createFixedValueRule(...)
    // ------------------------------------------------------------------

    @Test
    public void testCreateFixedValueRuleForSimpleValue() throws Exception {
        final ITypeFixedValue fixedValue = createSimpleFixedValue(
                "TestStructure.status", "status", STRING_TYPE, "active", true);

        final IFixedValueRule rule = invokePrivate(
                "createFixedValueRule", FIXED_VALUE_RULE_PARAMETERS, fixedValue, Optional.empty());

        assertEquals("TestStructure.status", rule.getPath());
        assertEquals("status", rule.getPropertyName());
        assertEquals(Optional.empty(), rule.getPrefix());
        assertEquals(STRING_TYPE.toString(), rule.getPropertyType().toString());
        assertEquals(Optional.of("active"), rule.getValue());
        assertTrue(rule.isLiteral());
        assertTrue(rule.getProperties().isEmpty());
    }

    @Test
    public void testCreateFixedValueRuleKeepsProvidedPrefix() throws Exception {
        final ITypeFixedValue fixedValue = createSimpleFixedValue(
                "TestStructure.name.use", "use", STRING_TYPE, "official", false);

        final IFixedValueRule rule = invokePrivate(
                "createFixedValueRule", FIXED_VALUE_RULE_PARAMETERS, fixedValue, Optional.of("parent"));

        assertEquals(Optional.of("parent"), rule.getPrefix());
        assertEquals("use", rule.getPropertyName());
        assertEquals(Optional.of("official"), rule.getValue());
        assertFalse(rule.isLiteral());
    }

    @Test
    public void testCreateFixedValueRuleBuildsPrefixedComponentRulesForComplexValues() throws Exception {
        final ITypeFixedValue family = createSimpleFixedValue(
                "TestStructure.name.family", "family", STRING_TYPE, "Flintstone", false);
        final ITypeFixedValue parent = createComplexFixedValue(
                "TestStructure.name", "name", ADDRESS_TYPE, ImmutableList.of(family));

        final IFixedValueRule rule = invokePrivate(
                "createFixedValueRule", FIXED_VALUE_RULE_PARAMETERS, parent, Optional.empty());

        assertEquals(1, rule.getProperties().size());
        assertEquals(Optional.of("name"), rule.getProperties().get(0).getPrefix());
        assertEquals("family", rule.getProperties().get(0).getPropertyName());
        assertEquals(Optional.of("Flintstone"), rule.getProperties().get(0).getValue());
    }

    @Test
    public void testCreateFixedValueRuleNestsPrefixesForDeeplyComplexValues() throws Exception {
        final ITypeFixedValue leaf = createSimpleFixedValue(
                "TestStructure.name.family.given", "given", STRING_TYPE, "Fred", false);
        final ITypeFixedValue middle = createComplexFixedValue(
                "TestStructure.name.family", "family", ADDRESS_TYPE, ImmutableList.of(leaf));
        final ITypeFixedValue root = createComplexFixedValue(
                "TestStructure.name", "name", ADDRESS_TYPE, ImmutableList.of(middle));

        final IFixedValueRule rule = invokePrivate(
                "createFixedValueRule", FIXED_VALUE_RULE_PARAMETERS, root, Optional.of("outer"));

        assertEquals(Optional.of("outer"), rule.getPrefix());
        final IFixedValueRule family = rule.getProperties().get(0);
        assertEquals(Optional.of("outer_name"), family.getPrefix());
        assertEquals("name_family", family.getProperties().get(0).getPath());
        assertEquals(Optional.of("outer_name_family"), family.getProperties().get(0).getPrefix());
        assertEquals(Optional.of("Fred"), family.getProperties().get(0).getValue());
    }

    @Test
    public void testCreateFixedValueRuleWithoutStringifiedValue() throws Exception {
        final ITypeFixedValue fixedValue = createSimpleFixedValue(
                "TestStructure.status", "status", STRING_TYPE, "active", true);
        Mockito.when(fixedValue.getValue()).thenReturn(Optional.empty());

        final IFixedValueRule rule = invokePrivate(
                "createFixedValueRule", FIXED_VALUE_RULE_PARAMETERS, fixedValue, Optional.empty());

        assertFalse(rule.getValue().isPresent());
        assertEquals("status", rule.getPropertyName());
    }

    // ------------------------------------------------------------------
    // fixtures
    // ------------------------------------------------------------------

    private ITopLevelClass captureEmittedTopLevelClass() throws GeneratorException {
        final ArgumentCaptor<ITopLevelClass> captor = ArgumentCaptor.forClass(ITopLevelClass.class);
        Mockito.verify(this.codeEmitter).generate(captor.capture());
        return captor.getValue();
    }

    private static List<IClassAttributeAnnotation> toAnnotationList(
            final Collection<IClassAttributeAnnotation> annotations) {
        return new ArrayList<>(annotations);
    }

    private ITypeInformation createTopLevelTypeInformation(final TypeName typeName, final URI resourceUri) {
        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        final StructureDefinitionClassConfiguration configuration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(configuration.getInstantiation()).thenReturn(StructureClassInstantiation.DEFAULT);

        Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.of(configuration));
        Mockito.when(typeInformation.getNestedConfiguration()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getTypeName()).thenReturn(typeName);
        Mockito.when(typeInformation.getResourceURI()).thenReturn(resourceUri);
        Mockito.when(typeInformation.getParentTypeName()).thenReturn(Optional.of(SUPER_CLASS_NAME));
        Mockito.when(typeInformation.getDefinitionName()).thenReturn("TestStructure");
        Mockito.when(typeInformation.getDescription()).thenReturn(Optional.of("A test structure"));
        Mockito.when(typeInformation.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getElementId()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.isGenerated()).thenReturn(false);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());
        return typeInformation;
    }

    private ITypeInformation createNestedTypeInformation(final ClassName className, final String elementId) {
        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        final NestedClassConfiguration configuration = Mockito.mock(NestedClassConfiguration.class);
        Mockito.when(configuration.getInstantiation()).thenReturn(StructureClassInstantiation.DEFAULT);

        Mockito.when(typeInformation.getNestedConfiguration()).thenReturn(Optional.of(configuration));
        Mockito.when(typeInformation.getTypeName()).thenReturn(className);
        Mockito.when(typeInformation.getResourceURI()).thenReturn(STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getParentTypeName()).thenReturn(Optional.of(SUPER_CLASS_NAME));
        Mockito.when(typeInformation.getElementId()).thenReturn(Optional.of(elementId));
        Mockito.when(typeInformation.getDefinitionName()).thenReturn("TestStructureComponent");
        Mockito.when(typeInformation.getDescription()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());
        return typeInformation;
    }

    private ITypeAttribute createAttribute(final String fhirName, final TypeName attributeType,
            final int min, final int max) {
        final ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn(fhirName);
        Mockito.when(attribute.getFhirName()).thenReturn(fhirName);
        Mockito.when(attribute.getElementId()).thenReturn("ElementDefinition.id/" + fhirName);
        Mockito.when(attribute.getMin()).thenReturn(min);
        Mockito.when(attribute.getMax()).thenReturn(max);
        Mockito.when(attribute.getAttributeType()).thenReturn(attributeType);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of());
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifier()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getBindingValueSet()).thenReturn(Optional.empty());
        return attribute;
    }

    private IMappedType createMappedType(final Optional<String> typeCode, final Optional<TypeName> type) {
        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getTypeCode()).thenReturn(typeCode);
        Mockito.when(mappedType.getType()).thenReturn(type);
        return mappedType;
    }

    private ITypeFixedValue createSimpleFixedValue(final String elementPath, final String localName,
            final TypeName type, final String value, final boolean literal) {
        final ITypeFixedValue fixedValue = Mockito.mock(ITypeFixedValue.class);
        Mockito.when(fixedValue.isComplex()).thenReturn(false);
        Mockito.when(fixedValue.getElementId()).thenReturn(localName + ".id");
        Mockito.when(fixedValue.getElementPath()).thenReturn(elementPath);
        Mockito.when(fixedValue.getLocalName()).thenReturn(localName);
        Mockito.when(fixedValue.getType()).thenReturn(type);
        Mockito.when(fixedValue.getComponentValues()).thenReturn(ImmutableList.of());

        final StringifiedValue stringifiedValue = Mockito.mock(StringifiedValue.class);
        Mockito.when(stringifiedValue.getValue()).thenReturn(value);
        Mockito.when(stringifiedValue.isLiteral()).thenReturn(literal);
        Mockito.when(fixedValue.getValue()).thenReturn(Optional.of(stringifiedValue));
        return fixedValue;
    }

    private ITypeFixedValue createComplexFixedValue(final String elementPath, final String localName,
            final TypeName type, final List<ITypeFixedValue> componentValues) {
        final ITypeFixedValue fixedValue = Mockito.mock(ITypeFixedValue.class);
        Mockito.when(fixedValue.isComplex()).thenReturn(true);
        Mockito.when(fixedValue.getElementId()).thenReturn(localName + ".id");
        Mockito.when(fixedValue.getElementPath()).thenReturn(elementPath);
        Mockito.when(fixedValue.getLocalName()).thenReturn(localName);
        Mockito.when(fixedValue.getType()).thenReturn(type);
        Mockito.when(fixedValue.getValue()).thenReturn(Optional.empty());
        Mockito.when(fixedValue.getComponentValues()).thenReturn(ImmutableList.copyOf(componentValues));
        return fixedValue;
    }

    /**
     * Invokes a private method of {@link StructureDefinitionGenerator} and re-throws the original
     * exception thrown inside the method.
     */
    @SuppressWarnings("unchecked")
    private <T> T invokePrivate(final String methodName, final Class<?>[] parameterTypes,
            final Object... arguments) throws Exception {
        final Method method =
                StructureDefinitionGenerator.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return (T) method.invoke(this.generator, arguments);
        } catch (final InvocationTargetException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof Exception exception) {
                throw exception;
            }
            throw new IllegalStateException(cause);
        }
    }
}
