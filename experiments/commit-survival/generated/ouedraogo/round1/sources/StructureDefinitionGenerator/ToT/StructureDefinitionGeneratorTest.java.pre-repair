package de.fhlintstone.generator.structuredefinition;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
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
import java.net.URI;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionGenerator}.
 *
 * <p>Only {@link StructureDefinitionGenerator#generate(ProcessConfiguration, ITypeInformation)} is part of the
 * public contract, therefore every private helper of the generator (class header creation, attribute transfer,
 * annotation building, nested type handling, fixed value rules) is exercised transitively through this method.
 */
public class StructureDefinitionGeneratorTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

    private static final ClassName TARGET_TYPE =
            ClassName.get("de.fhlintstone.fhir.model", "PatientResource");

    private static final ClassName NESTED_TARGET_TYPE =
            ClassName.get("de.fhlintstone.fhir.model.backbone", "PatientNameComponent");

    private static final ClassName SUPER_TYPE =
            ClassName.get("ca.uhn.fhir.model.api.base", "ModelResource");

    private static final ClassName BACKBONE_TYPE =
            ClassName.get("ca.uhn.fhir.model.api.base", "BackboneElement");

    private static final ClassName STRING_TYPE =
            ClassName.get("org.hl7.fhir.r4.model", "StringType");

    private static final ClassName NAME_TYPE =
            ClassName.get("de.fhlintstone.fhir.model.backbone", "HumanNameComponent");

    private static final ClassName JAVA_STRING_TYPE = ClassName.get(String.class);

    private static final ClassName BOOLEAN_TYPE = ClassName.get(Boolean.class);

    private IFrameworkTypeLocator frameworkTypeLocator;
    private ICodeEmitter codeEmitter;
    private ProcessConfiguration configuration;
    private StructureDefinitionGenerator generator;

    @Before
    public void setUp() {
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.codeEmitter = Mockito.mock(ICodeEmitter.class);
        this.configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(this.configuration.getOutputPath()).thenReturn(Path.of("src/main/java"));
        this.generator = new StructureDefinitionGenerator(this.frameworkTypeLocator, this.codeEmitter);
    }

    // ------------------------------------------------------------------
    // typical use cases
    // ------------------------------------------------------------------

    @Test
    public void generateEmitsTopLevelClassWithoutMembers() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);

        this.generator.generate(this.configuration, typeInformation);

        final var emitted = captureEmittedClass();
        assertNotNull(emitted);
        assertTrue(emitted.getAttributes().isEmpty());
        assertTrue(emitted.getFixedValueRules().isEmpty());
        assertTrue(emitted.getNestedClasses().isEmpty());
        Mockito.verify(this.frameworkTypeLocator).isDerivedFromPrimitiveType(SUPER_TYPE);
    }

    @Test
    public void generateEmitsTopLevelClassForAbstractStructureDefinition() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.ABSTRACT);

        this.generator.generate(this.configuration, typeInformation);

        assertNotNull(captureEmittedClass());
        Mockito.verify(this.frameworkTypeLocator).isDerivedFromPrimitiveType(SUPER_TYPE);
    }

    @Test
    public void generateCreatesSingleNonRepeatingPrimitiveAttribute() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                newAttribute("birthDate", "birthDate", 0, 1, STRING_TYPE, newMappedType(STRING_TYPE, "date"))));
        Mockito.when(this.frameworkTypeLocator.determinePrimitiveType(STRING_TYPE))
                .thenReturn(Optional.of(JAVA_STRING_TYPE));

        this.generator.generate(this.configuration, typeInformation);

        final var emitted = captureEmittedClass();
        assertEquals(1, emitted.getAttributes().size());
        final var attribute = (ClassAttribute) emitted.getAttributes().get(0);
        assertFalse(attribute.isRepeating());
        assertFalse(attribute.isMultiType());
        Mockito.verify(this.frameworkTypeLocator).determinePrimitiveType(STRING_TYPE);
        Mockito.verify(this.frameworkTypeLocator).getBaseCastingMethod(STRING_TYPE);
    }

    @Test
    public void generateCreatesRepeatingPrimitiveAttribute() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                newAttribute("identifier", "identifier", 0, -1, STRING_TYPE, newMappedType(STRING_TYPE, "Identifier"))));
        Mockito.when(this.frameworkTypeLocator.determinePrimitiveType(STRING_TYPE))
                .thenReturn(Optional.of(JAVA_STRING_TYPE));

        this.generator.generate(this.configuration, typeInformation);

        final var emitted = captureEmittedClass();
        assertEquals(1, emitted.getAttributes().size());
        assertTrue(((ClassAttribute) emitted.getAttributes().get(0)).isRepeating());
        // list attributes never have a primitive type, hence the locator is not asked
        Mockito.verify(this.frameworkTypeLocator, Mockito.never()).determinePrimitiveType(STRING_TYPE);
    }

    @Test
    public void generateCreatesRepeatingComplexAttribute() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                newAttribute("name", "name", 0, -1, NAME_TYPE, newMappedType(NAME_TYPE, "HumanName"))));
        Mockito.when(this.frameworkTypeLocator.determinePrimitiveType(NAME_TYPE)).thenReturn(Optional.empty());

        this.generator.generate(this.configuration, typeInformation);

        final var emitted = captureEmittedClass();
        final var attribute = (ClassAttribute) emitted.getAttributes().get(0);
        assertTrue(attribute.isRepeating());
        assertFalse(attribute.isMultiType());
    }

    @Test
    public void generateCreatesMultiTypeNonRepeatingAttribute() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "contact", "contact", 0, 1, NAME_TYPE,
                newMappedType(NAME_TYPE, "BackboneElement"),
                newMappedType(Optional.empty(), Optional.empty()))));

        this.generator.generate(this.configuration, typeInformation);

        final var attribute = (ClassAttribute) captureEmittedClass().getAttributes().get(0);
        assertTrue(attribute.isMultiType());
        assertFalse(attribute.isRepeating());
    }

    @Test
    public void generateCreatesMultiTypeRepeatingAttribute() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(newAttribute(
                "telecom", "telecom", 0, -1, NAME_TYPE,
                newMappedType(NAME_TYPE, "BackboneElement"),
                newMappedType(Optional.empty(), Optional.empty()))));

        this.generator.generate(this.configuration, typeInformation);

        final var attribute = (ClassAttribute) captureEmittedClass().getAttributes().get(0);
        assertTrue(attribute.isMultiType());
        assertTrue(attribute.isRepeating());
    }

    @Test
    public void generateCreatesAllAnnotationsForDescribedBoundExtensionAttribute() throws Exception {
        final var attribute = newAttribute("nationality", "nationality", 0, 1, NAME_TYPE,
                newMappedType(NAME_TYPE, "Extension"));
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.isModifier()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl())
                .thenReturn(Optional.of("http://hl7.org/fhir/StructureDefinition/patient-nationality"));
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("Nationality of the patient"));
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("The nationality of the patient."));
        Mockito.when(attribute.getBindingValueSet())
                .thenReturn(Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"));

        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(attribute));

        this.generator.generate(this.configuration, typeInformation);

        final var emitted = captureEmittedClass();
        assertEquals(1, emitted.getAttributes().size());
        Mockito.verify(this.frameworkTypeLocator).isDerivedFromPrimitiveType(NAME_TYPE);
    }

    @Test
    public void generateUsesFallbackDescriptionWhenNoTextIsProvided() throws Exception {
        final var attribute = newAttribute("unknown", "unknown", 0, 1, STRING_TYPE,
                newMappedType(STRING_TYPE, "string"));
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.empty());

        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(attribute));

        this.generator.generate(this.configuration, typeInformation);

        assertEquals(1, captureEmittedClass().getAttributes().size());
    }

    @Test
    public void generateCreatesSimpleFixedValueRules() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of(
                newSimpleFixedValue("active", "Patient.active", BOOLEAN_TYPE, "true", true)));

        this.generator.generate(this.configuration, typeInformation);

        final var rules = captureEmittedClass().getFixedValueRules();
        assertEquals(1, rules.size());
        final var rule = rules.get(0);
        assertEquals("Patient.active", rule.getPath());
        assertEquals("active", rule.getPropertyName());
        assertEquals(Optional.empty(), rule.getPrefix());
        assertEquals(BOOLEAN_TYPE, rule.getPropertyType());
        assertEquals(Optional.of("true"), rule.getValue());
        assertTrue(rule.isLiteral());
        assertTrue(rule.getProperties().isEmpty());
    }

    @Test
    public void generateCreatesNestedFixedValueRulesWithComposedPrefixes() throws Exception {
        final var grandChild = newSimpleFixedValue("given", "Patient.name.humanName.given",
                JAVA_STRING_TYPE, "Anna", false);
        final var child = newFixedValue("humanName", "Patient.name.humanName", NAME_TYPE, true,
                Optional.empty(), ImmutableList.of(grandChild));
        final var root = newFixedValue("name", "Patient.name", NAME_TYPE, true, Optional.empty(),
                ImmutableList.of(child));

        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of(root));

        this.generator.generate(this.configuration, typeInformation);

        final var rules = captureEmittedClass().getFixedValueRules();
        assertEquals(1, rules.size());
        final var nameRule = rules.get(0);
        assertEquals("name", nameRule.getPropertyName());
        assertEquals(Optional.empty(), nameRule.getPrefix());
        assertTrue(nameRule.getValue().isEmpty());

        final var humanNameRules = nameRule.getProperties();
        assertEquals(1, humanNameRules.size());
        final var humanNameRule = humanNameRules.get(0);
        assertEquals("humanName", humanNameRule.getPropertyName());
        assertEquals(Optional.of("name_humanName"), humanNameRule.getPrefix());

        final var givenRules = humanNameRule.getProperties();
        assertEquals(1, givenRules.size());
        final var givenRule = givenRules.get(0);
        assertEquals("given", givenRule.getPropertyName());
        assertEquals(Optional.of("name_humanName_given"), givenRule.getPrefix());
        assertEquals(Optional.of("Anna"), givenRule.getValue());
        assertFalse(givenRule.isLiteral());
    }

    @Test
    public void generateCreatesNestedClassesWithAttributesAndFixedValues() throws Exception {
        final var nestedFamily = newAttribute("family", "family", 1, 1, STRING_TYPE,
                newMappedType(STRING_TYPE, "string"));
        final var nestedFixedValue = newSimpleFixedValue("use", "Patient.name.use",
                JAVA_STRING_TYPE, "official", true);

        final var nestedInformation = newTypeInformation(NESTED_TARGET_TYPE);
        useNestedConfiguration(nestedInformation, StructureClassInstantiation.BUILDER);
        Mockito.when(nestedInformation.getElementId()).thenReturn(Optional.of("Patient.name"));
        Mockito.when(nestedInformation.getParentTypeName()).thenReturn(Optional.of(BACKBONE_TYPE));
        Mockito.when(nestedInformation.getAttributes()).thenReturn(ImmutableList.of(nestedFamily));
        Mockito.when(nestedInformation.getFixedValues()).thenReturn(ImmutableList.of(nestedFixedValue));

        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedInformation));

        this.generator.generate(this.configuration, typeInformation);

        final var emitted = captureEmittedClass();
        assertEquals(1, emitted.getNestedClasses().size());
        final var nested = (NestedClass) emitted.getNestedClasses().get(0);
        assertEquals(1, nested.getAttributes().size());
        assertFalse(((ClassAttribute) nested.getAttributes().get(0)).isRepeating());
        assertEquals(1, nested.getFixedValueRules().size());
        assertEquals("use", nested.getFixedValueRules().get(0).getPropertyName());
        Mockito.verify(this.frameworkTypeLocator).isDerivedFromPrimitiveType(BACKBONE_TYPE);
    }

    @Test
    public void generateTransfersMultipleAttributesInOrder() throws Exception {
        final var first = newAttribute("active", "active", 0, 1, STRING_TYPE,
                newMappedType(STRING_TYPE, "boolean"));
        final var second = newAttribute("name", "name", 0, -1, NAME_TYPE,
                newMappedType(NAME_TYPE, "HumanName"));

        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(first, second));

        this.generator.generate(this.configuration, typeInformation);

        final var emitted = captureEmittedClass();
        assertEquals(2, emitted.getAttributes().size());
        assertFalse(((ClassAttribute) emitted.getAttributes().get(0)).isRepeating());
        assertTrue(((ClassAttribute) emitted.getAttributes().get(1)).isRepeating());
    }

    // ------------------------------------------------------------------
    // edge cases
    // ------------------------------------------------------------------

    @Test
    public void generateSkipsValueWhenFixedValueCannotBeStringified() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of(
                newFixedValue("active", "Patient.active", BOOLEAN_TYPE, false, Optional.empty(),
                        ImmutableList.of())));

        this.generator.generate(this.configuration, typeInformation);

        final var rules = captureEmittedClass().getFixedValueRules();
        assertEquals(1, rules.size());
        assertTrue(rules.get(0).getValue().isEmpty());
        assertEquals("Patient.active", rules.get(0).getPath());
    }

    @Test
    public void generateHandlesAttributesWithoutModelTypes() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                newAttribute("text", "text", 0, 1, STRING_TYPE)));

        this.generator.generate(this.configuration, typeInformation);

        final var attribute = (ClassAttribute) captureEmittedClass().getAttributes().get(0);
        assertFalse(attribute.isMultiType());
        assertFalse(attribute.isRepeating());
    }

    // ------------------------------------------------------------------
    // error scenarios
    // ------------------------------------------------------------------

    @Test
    public void generateRejectsTargetTypeThatIsNotAClassName() throws Exception {
        final var typeName = ParameterizedTypeName.get(ClassName.get(java.util.List.class), JAVA_STRING_TYPE);
        final var typeInformation = newTypeInformation(typeName);

        try {
            this.generator.generate(this.configuration, typeInformation);
            fail("Expected a GeneratorException for a non-ClassName target type");
        } catch (final GeneratorException exception) {
            assertThat(exception.getMessage(), containsString("is not a ClassName"));
            assertThat(exception.getMessage(), containsString(STRUCTURE_DEFINITION_URI.toString()));
        }
        Mockito.verifyNoMoreInteractions(this.codeEmitter);
    }

    @Test(expected = NoSuchElementException.class)
    public void generateFailsWhenTopLevelConfigurationIsMissing() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        // no top level configuration provided -> Optional.empty()

        this.generator.generate(this.configuration, typeInformation);
    }

    @Test(expected = NoSuchElementException.class)
    public void generateFailsWhenParentTypeNameIsMissing() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getParentTypeName()).thenReturn(Optional.empty());

        this.generator.generate(this.configuration, typeInformation);
    }

    @Test(expected = NoSuchElementException.class)
    public void generateFailsWhenNestedConfigurationIsMissing() throws Exception {
        final var nestedInformation = newTypeInformation(NESTED_TARGET_TYPE);
        Mockito.when(nestedInformation.getElementId()).thenReturn(Optional.of("Patient.name"));
        Mockito.when(nestedInformation.getParentTypeName()).thenReturn(Optional.of(BACKBONE_TYPE));

        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedInformation));

        this.generator.generate(this.configuration, typeInformation);
    }

    @Test(expected = NoSuchElementException.class)
    public void generateFailsWhenNestedElementIdIsMissing() throws Exception {
        final var nestedInformation = newTypeInformation(NESTED_TARGET_TYPE);
        useNestedConfiguration(nestedInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(nestedInformation.getElementId()).thenReturn(Optional.empty());
        Mockito.when(nestedInformation.getParentTypeName()).thenReturn(Optional.of(BACKBONE_TYPE));

        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedInformation));

        this.generator.generate(this.configuration, typeInformation);
    }

    @Test(expected = GeneratorException.class)
    public void generatePropagatesEmitterFailures() throws Exception {
        final var typeInformation = newTypeInformation(TARGET_TYPE);
        useTopLevelConfiguration(typeInformation, StructureClassInstantiation.DEFAULT);
        Mockito.doThrow(new GeneratorException("Unable to write source file"))
                .when(this.codeEmitter).generate(Mockito.any(ITopLevelClass.class));

        this.generator.generate(this.configuration, typeInformation);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private TopLevelClass captureEmittedClass() throws GeneratorException {
        final var captor = ArgumentCaptor.forClass(TopLevelClass.class);
        Mockito.verify(this.codeEmitter).generate(captor.capture());
        return captor.getValue();
    }

    private ITypeInformation newTypeInformation(final TypeName typeName) {
        final var typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.when(typeInformation.getResourceURI()).thenReturn(STRUCTURE_DEFINITION_URI);
        Mockito.when(typeInformation.getDefinitionName()).thenReturn("Patient");
        Mockito.when(typeInformation.getDescription()).thenReturn(Optional.of("The Patient resource"));
        Mockito.when(typeInformation.getElementId()).thenReturn(Optional.of("Patient"));
        Mockito.when(typeInformation.getTypeName()).thenReturn(typeName);
        Mockito.when(typeInformation.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getNestedConfiguration()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getParentTypeName()).thenReturn(Optional.of(SUPER_TYPE));
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());
        return typeInformation;
    }

    private void useTopLevelConfiguration(final ITypeInformation typeInformation,
            final StructureClassInstantiation instantiation) {
        final var classConfiguration = Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(classConfiguration.getInstantiation()).thenReturn(instantiation);
        Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.of(classConfiguration));
    }

    private void useNestedConfiguration(final ITypeInformation typeInformation,
            final StructureClassInstantiation instantiation) {
        final var classConfiguration = Mockito.mock(NestedClassConfiguration.class);
        Mockito.when(classConfiguration.getInstantiation()).thenReturn(instantiation);
        Mockito.when(typeInformation.getNestedConfiguration()).thenReturn(Optional.of(classConfiguration));
    }

    private ITypeAttribute newAttribute(final String javaName, final String fhirName, final int min, final int max,
            final TypeName attributeType, final IMappedType... modelTypes) {
        final var attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn(javaName);
        Mockito.when(attribute.getFhirName()).thenReturn(fhirName);
        Mockito.when(attribute.getElementId()).thenReturn("Patient." + fhirName);
        Mockito.when(attribute.getMin()).thenReturn(min);
        Mockito.when(attribute.getMax()).thenReturn(max);
        Mockito.when(attribute.getAttributeType()).thenReturn(attributeType);
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifier()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getBindingValueSet()).thenReturn(Optional.empty());
        Mockito.when(attribute.getModelTypes()).thenReturn(toImmutableCollection(modelTypes));
        return attribute;
    }

    private IMappedType newMappedType(final TypeName type, final String typeCode) {
        return newMappedType(Optional.ofNullable(type), Optional.ofNullable(typeCode));
    }

    private IMappedType newMappedType(final Optional<TypeName> type, final Optional<String> typeCode) {
        final var mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getType()).thenReturn(type);
        Mockito.when(mappedType.getTypeCode()).thenReturn(typeCode);
        return mappedType;
    }

    private ITypeFixedValue newSimpleFixedValue(final String localName, final String path, final TypeName type,
            final String value, final boolean literal) {
        return newFixedValue(localName, path, type, false, Optional.of(newStringifiedValue(value, literal)),
                ImmutableList.of());
    }

    private ITypeFixedValue newFixedValue(final String localName, final String path, final TypeName type,
            final boolean complex, final Optional<StringifiedValue> value,
            final ImmutableList<ITypeFixedValue> componentValues) {
        final var fixedValue = Mockito.mock(ITypeFixedValue.class);
        Mockito.when(fixedValue.getLocalName()).thenReturn(localName);
        Mockito.when(fixedValue.getElementPath()).thenReturn(path);
        Mockito.when(fixedValue.getElementId()).thenReturn(path);
        Mockito.when(fixedValue.getType()).thenReturn(type);
        Mockito.when(fixedValue.isComplex()).thenReturn(complex);
        Mockito.when(fixedValue.getValue()).thenReturn(value);
        Mockito.when(fixedValue.getComponentValues()).thenReturn(componentValues);
        return fixedValue;
    }

    private StringifiedValue newStringifiedValue(final String value, final boolean literal) {
        final var stringifiedValue = Mockito.mock(StringifiedValue.class);
        Mockito.when(stringifiedValue.getValue()).thenReturn(value);
        Mockito.when(stringifiedValue.isLiteral()).thenReturn(literal);
        return stringifiedValue;
    }

    private static ImmutableCollection<IMappedType> toImmutableCollection(final IMappedType... modelTypes) {
        return ImmutableList.copyOf(Arrays.asList(modelTypes));
    }
}
