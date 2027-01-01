
package de.fhlintstone.generator.structuredefinition;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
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
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link StructureDefinitionGenerator}.
 */
public class StructureDefinitionGeneratorTest {

    private static final URI RESOURCE_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

    private static final TypeName BASE_TYPE =
            ClassName.get("de.fhlintstone.fhir.resources", "BaseResource");
    private static final TypeName PATIENT_TYPE =
            ClassName.get("de.fhlintstone.fhir.resources", "Patient");
    private static final TypeName BOOLEAN_TYPE =
            ClassName.get("ca.uhn.fhir.model.primitive", "BooleanDt");
    private static final TypeName STRING_TYPE =
            ClassName.get("ca.uhn.fhir.model.primitive", "StringDt");
    private static final TypeName IDENTIFIER_TYPE =
            ClassName.get("ca.uhn.fhir.model.dstu2.composite", "IdentifierDt");
    private static final TypeName HUMAN_NAME_TYPE =
            ClassName.get("ca.uhn.fhir.model.dstu2.composite", "HumanNameDt");
    private static final TypeName CODING_TYPE =
            ClassName.get("ca.uhn.fhir.model.dstu2.composite", "CodingDt");
    private static final TypeName MARITAL_STATUS_TYPE =
            ClassName.get("de.fhlintstone.fhir.types", "MaritalStatusComponent");

    private IFrameworkTypeLocator frameworkTypeLocator;
    private ICodeEmitter codeEmitter;
    private StructureDefinitionGenerator generator;

    @Before
    public void setUp() {
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.codeEmitter = Mockito.mock(ICodeEmitter.class);
        this.generator = new StructureDefinitionGenerator(this.frameworkTypeLocator, this.codeEmitter);

        Mockito.when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(Mockito.any(TypeName.class)))
                .thenReturn(false);
        Mockito.when(this.frameworkTypeLocator.determinePrimitiveType(Mockito.any(TypeName.class)))
                .thenReturn(Optional.empty());
        Mockito.when(this.frameworkTypeLocator.getBaseCastingMethod(Mockito.any(TypeName.class)))
                .thenReturn(Optional.of("castToDstu2"));
    }

    @Test
    public void testGenerateThrowsGeneratorExceptionWhenTargetTypeNameIsNotAClassName() {
        final ProcessConfiguration configuration = createProcessConfiguration();

        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.when(typeInformation.getTypeName()).thenReturn(
                ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(String.class)));
        Mockito.when(typeInformation.getResourceURI()).thenReturn(RESOURCE_URI);

        try {
            this.generator.generate(configuration, typeInformation);
            fail("Expected a GeneratorException to be thrown");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("is not a ClassName"));
            assertTrue(e.getMessage(), e.getMessage().contains(RESOURCE_URI.toString()));
        }

        Mockito.verifyNoInteractions(this.codeEmitter);
    }

    @Test
    public void testGenerateThrowsNoSuchElementExceptionWhenTopLevelConfigurationIsMissing() throws Exception {
        final ProcessConfiguration configuration = createProcessConfiguration();

        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.when(typeInformation.getTypeName()).thenReturn(PATIENT_TYPE);
        Mockito.when(typeInformation.getResourceURI()).thenReturn(RESOURCE_URI);
        Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.empty());

        try {
            this.generator.generate(configuration, typeInformation);
            fail("Expected a NoSuchElementException to be thrown");
        } catch (NoSuchElementException e) {
            // expected: the top level configuration is mandatory
        }

        Mockito.verifyNoInteractions(this.codeEmitter);
    }

    @Test
    public void testGenerateThrowsNoSuchElementExceptionWhenNestedElementIdIsMissing() throws Exception {
        final ProcessConfiguration configuration = createProcessConfiguration();

        final NestedClassConfiguration nestedConfig = Mockito.mock(NestedClassConfiguration.class);
        Mockito.when(nestedConfig.getInstantiation()).thenReturn(StructureClassInstantiation.DEFAULT);

        final ITypeInformation nestedType = Mockito.mock(ITypeInformation.class);
        Mockito.when(nestedType.getTypeName()).thenReturn(MARITAL_STATUS_TYPE);
        Mockito.when(nestedType.getElementId()).thenReturn(Optional.empty());
        Mockito.when(nestedType.getNestedConfiguration()).thenReturn(Optional.of(nestedConfig));
        Mockito.when(nestedType.getParentTypeName()).thenReturn(Optional.of(BASE_TYPE));
        Mockito.when(nestedType.getResourceURI()).thenReturn(RESOURCE_URI);
        Mockito.when(nestedType.getDefinitionName()).thenReturn("Patient.maritalStatus");
        Mockito.when(nestedType.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(nestedType.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(nestedType.getFixedValues()).thenReturn(ImmutableList.of());
        Mockito.when(nestedType.getNestedTypes()).thenReturn(ImmutableList.of());

        final ITypeInformation typeInformation = createEmptyTypeInformation(
                StructureClassInstantiation.ABSTRACT, ImmutableList.of(nestedType));

        try {
            this.generator.generate(configuration, typeInformation);
            fail("Expected a NoSuchElementException to be thrown");
        } catch (NoSuchElementException e) {
            // expected: the element id of a nested type is mandatory
        }

        Mockito.verifyNoInteractions(this.codeEmitter);
    }

    @Test
    public void testGenerateEmitsEmptyTopLevelClassForAbstractStructureDefinition() throws Exception {
        final ProcessConfiguration configuration = createProcessConfiguration();
        final ITypeInformation typeInformation = createEmptyTypeInformation(
                StructureClassInstantiation.ABSTRACT, ImmutableList.of());

        this.generator.generate(configuration, typeInformation);

        final ArgumentCaptor<ITopLevelClass> captor = ArgumentCaptor.forClass(ITopLevelClass.class);
        Mockito.verify(this.codeEmitter).generate(captor.capture());

        final ITopLevelClass emittedClass = captor.getValue();
        assertThat(emittedClass, instanceOf(TopLevelClass.class));

        final ClassData classData = (ClassData) emittedClass;
        assertThat(classData.getAttributes(), hasSize(0));
        assertThat(classData.getFixedValueRules(), hasSize(0));
        assertThat(((TopLevelClass) emittedClass).getNestedClasses(), hasSize(0));

        Mockito.verify(this.frameworkTypeLocator).isDerivedFromPrimitiveType(BASE_TYPE);
    }

    @Test
    public void testGenerateCreatesTopLevelClassWithAttributesFixedValuesAndNestedTypes() throws Exception {
        final ProcessConfiguration configuration = createProcessConfiguration();

        final StructureDefinitionClassConfiguration topLevelConfig =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(topLevelConfig.getInstantiation()).thenReturn(StructureClassInstantiation.BUILDER);

        Mockito.when(this.frameworkTypeLocator.determinePrimitiveType(BOOLEAN_TYPE))
                .thenReturn(Optional.of(TypeName.BOOLEAN));

        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.when(typeInformation.getTypeName()).thenReturn(PATIENT_TYPE);
        Mockito.when(typeInformation.getResourceURI()).thenReturn(RESOURCE_URI);
        Mockito.when(typeInformation.getDefinitionName()).thenReturn("Patient");
        Mockito.when(typeInformation.getDescription()).thenReturn(Optional.of("A patient."));
        Mockito.when(typeInformation.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.of(topLevelConfig));
        Mockito.when(typeInformation.getParentTypeName()).thenReturn(Optional.of(BASE_TYPE));
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                createActiveAttribute(),
                createIdentifierAttribute(),
                createTelecomAttribute(),
                createIntegerAttribute()));
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of(
                createSimpleFixedValue("Patient.active", "active", BOOLEAN_TYPE, "true", true),
                createComplexFixedValue("Patient.maritalStatus", "maritalStatus", MARITAL_STATUS_TYPE,
                        createSimpleFixedValue("Patient.maritalStatus.coding", "coding", CODING_TYPE,
                                "http://terminology.hl7.org/CodeSystem/v3-MaritalStatus", true)),
                createSimpleFixedValue("Patient.note", "note", STRING_TYPE, null, false)));
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(
                ImmutableList.of(createNestedTypeInformation()));

        this.generator.generate(configuration, typeInformation);

        final ArgumentCaptor<ITopLevelClass> captor = ArgumentCaptor.forClass(ITopLevelClass.class);
        Mockito.verify(this.codeEmitter).generate(captor.capture());

        final ITopLevelClass emittedClass = captor.getValue();
        assertThat(emittedClass, instanceOf(TopLevelClass.class));

        final TopLevelClass topLevelClass = (TopLevelClass) emittedClass;
        assertThat(topLevelClass.getAttributes(), hasSize(4));
        assertThat(topLevelClass.getFixedValueRules(), hasSize(3));
        assertThat(topLevelClass.getNestedClasses(), hasSize(1));

        // simple fixed value
        final IFixedValueRule activeRule = topLevelClass.getFixedValueRules().get(0);
        assertEquals("Patient.active", activeRule.getPath());
        assertEquals("active", activeRule.getPropertyName());
        assertEquals(Optional.empty(), activeRule.getPrefix());
        assertEquals(Optional.of("true"), activeRule.getValue());
        assertTrue(activeRule.isLiteral());
        assertThat(activeRule.getProperties(), hasSize(0));

        // complex fixed value with a nested component
        final IFixedValueRule maritalStatusRule = topLevelClass.getFixedValueRules().get(1);
        assertEquals("Patient.maritalStatus", maritalStatusRule.getPath());
        assertEquals("maritalStatus", maritalStatusRule.getPropertyName());
        assertEquals(Optional.empty(), maritalStatusRule.getPrefix());
        assertThat(maritalStatusRule.getProperties(), hasSize(1));

        final IFixedValueRule codingRule = maritalStatusRule.getProperties().get(0);
        assertEquals("Patient.maritalStatus.coding", codingRule.getPath());
        assertEquals("coding", codingRule.getPropertyName());
        assertEquals(Optional.of("maritalStatus"), codingRule.getPrefix());
        assertEquals(Optional.of("http://terminology.hl7.org/CodeSystem/v3-MaritalStatus"),
                codingRule.getValue());
        assertTrue(codingRule.isLiteral());

        // fixed value without a stringified value
        final IFixedValueRule noteRule = topLevelClass.getFixedValueRules().get(2);
        assertEquals("Patient.note", noteRule.getPath());
        assertEquals("note", noteRule.getPropertyName());
        assertEquals(Optional.empty(), noteRule.getValue());
        assertFalse(noteRule.isLiteral());

        // nested class
        final INestedClass nestedClass = topLevelClass.getNestedClasses().get(0);
        assertThat(nestedClass, instanceOf(NestedClass.class));
        final ClassData nestedClassData = (ClassData) nestedClass;
        assertThat(nestedClassData.getAttributes(), hasSize(1));
        assertThat(nestedClassData.getFixedValueRules(), hasSize(0));

        Mockito.verify(this.frameworkTypeLocator).getBaseCastingMethod(BOOLEAN_TYPE);
    }

    private ITypeInformation createEmptyTypeInformation(
            StructureClassInstantiation instantiation, ImmutableList<ITypeInformation> nestedTypes) {
        final StructureDefinitionClassConfiguration classConfig =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(classConfig.getInstantiation()).thenReturn(instantiation);

        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);
        Mockito.when(typeInformation.getTypeName()).thenReturn(PATIENT_TYPE);
        Mockito.when(typeInformation.getResourceURI()).thenReturn(RESOURCE_URI);
        Mockito.when(typeInformation.getDefinitionName()).thenReturn("Patient");
        Mockito.when(typeInformation.getDescription()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(typeInformation.getTopLevelConfiguration()).thenReturn(Optional.of(classConfig));
        Mockito.when(typeInformation.getParentTypeName()).thenReturn(Optional.of(BASE_TYPE));
        Mockito.when(typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        Mockito.when(typeInformation.getNestedTypes()).thenReturn(nestedTypes);
        return typeInformation;
    }

    private ITypeInformation createNestedTypeInformation() {
        final NestedClassConfiguration nestedConfig = Mockito.mock(NestedClassConfiguration.class);
        Mockito.when(nestedConfig.getInstantiation()).thenReturn(StructureClassInstantiation.DEFAULT);

        final ITypeInformation nestedType = Mockito.mock(ITypeInformation.class);
        Mockito.when(nestedType.getTypeName()).thenReturn(MARITAL_STATUS_TYPE);
        Mockito.when(nestedType.getElementId()).thenReturn(Optional.of("Patient.maritalStatus"));
        Mockito.when(nestedType.getNestedConfiguration()).thenReturn(Optional.of(nestedConfig));
        Mockito.when(nestedType.getParentTypeName()).thenReturn(Optional.of(BASE_TYPE));
        Mockito.when(nestedType.getResourceURI()).thenReturn(RESOURCE_URI);
        Mockito.when(nestedType.getDefinitionName()).thenReturn("Patient.maritalStatus");
        Mockito.when(nestedType.getClassAnnotation()).thenReturn(Optional.empty());
        Mockito.when(nestedType.getAttributes()).thenReturn(ImmutableList.of(createTextAttribute()));
        Mockito.when(nestedType.getFixedValues()).thenReturn(ImmutableList.of());
        Mockito.when(nestedType.getNestedTypes()).thenReturn(ImmutableList.of());
        return nestedType;
    }

    private ITypeAttribute createActiveAttribute() {
        final ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn("active");
        Mockito.when(attribute.getFhirName()).thenReturn("active");
        Mockito.when(attribute.getElementId()).thenReturn("ElementDefinition.Patient.active");
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(1);
        Mockito.when(attribute.getAttributeType()).thenReturn(BOOLEAN_TYPE);
        Mockito.when(attribute.getModelTypes()).thenReturn(
                ImmutableList.of(createMappedType(Optional.empty(), Optional.of("boolean"))));
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifier()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition())
                .thenReturn(Optional.of("Whether this patient record is in active use."));
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("Active"));
        Mockito.when(attribute.getBindingValueSet()).thenReturn(Optional.empty());
        return attribute;
    }

    private ITypeAttribute createIdentifierAttribute() {
        final ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn("identifier");
        Mockito.when(attribute.getFhirName()).thenReturn("identifier");
        Mockito.when(attribute.getElementId()).thenReturn("ElementDefinition.Patient.identifier");
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(-1);
        Mockito.when(attribute.getAttributeType()).thenReturn(IDENTIFIER_TYPE);
        Mockito.when(attribute.getModelTypes()).thenReturn(ImmutableList.of(
                createMappedType(Optional.of(IDENTIFIER_TYPE), Optional.of("Identifier")),
                createMappedType(Optional.of(HUMAN_NAME_TYPE), Optional.empty())));
        Mockito.when(attribute.isExtension()).thenReturn(true);
        Mockito.when(attribute.isModifier()).thenReturn(true);
        Mockito.when(attribute.getExtensionUrl())
                .thenReturn(Optional.of("http://hl7.org/fhir/StructureDefinition/patient-identifier"));
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("An identifier for this patient."));
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getBindingValueSet())
                .thenReturn(Optional.of("http://hl7.org/fhir/ValueSet/identifier-use"));
        return attribute;
    }

    private ITypeAttribute createTelecomAttribute() {
        final ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn("telecom");
        Mockito.when(attribute.getFhirName()).thenReturn("telecom");
        Mockito.when(attribute.getElementId()).thenReturn("ElementDefinition.Patient.telecom");
        Mockito.when(attribute.getMin()).thenReturn(1);
        Mockito.when(attribute.getMax()).thenReturn(1);
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getModelTypes()).thenReturn(
                ImmutableList.of(createMappedType(Optional.of(STRING_TYPE), Optional.of("string"))));
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifier()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getBindingValueSet()).thenReturn(Optional.empty());
        return attribute;
    }

    private ITypeAttribute createIntegerAttribute() {
        final ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn("count");
        Mockito.when(attribute.getFhirName()).thenReturn("count");
        Mockito.when(attribute.getElementId()).thenReturn("ElementDefinition.count");
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(-1);
        Mockito.when(attribute.getAttributeType()).thenReturn(TypeName.INT);
        Mockito.when(attribute.getModelTypes()).thenReturn(
                ImmutableList.of(createMappedType(Optional.of(TypeName.INT), Optional.of("integer"))));
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifier()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.empty());
        Mockito.when(attribute.getBindingValueSet()).thenReturn(Optional.empty());
        return attribute;
    }

    private ITypeAttribute createTextAttribute() {
        final ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        Mockito.when(attribute.getJavaName()).thenReturn("text");
        Mockito.when(attribute.getFhirName()).thenReturn("text");
        Mockito.when(attribute.getElementId()).thenReturn("ElementDefinition.Patient.maritalStatus.text");
        Mockito.when(attribute.getMin()).thenReturn(0);
        Mockito.when(attribute.getMax()).thenReturn(1);
        Mockito.when(attribute.getAttributeType()).thenReturn(STRING_TYPE);
        Mockito.when(attribute.getModelTypes()).thenReturn(
                ImmutableList.of(createMappedType(Optional.of(STRING_TYPE), Optional.of("string"))));
        Mockito.when(attribute.isExtension()).thenReturn(false);
        Mockito.when(attribute.isModifier()).thenReturn(false);
        Mockito.when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        Mockito.when(attribute.getDefinition()).thenReturn(Optional.of("A text representation."));
        Mockito.when(attribute.getShortDefinition()).thenReturn(Optional.of("Text"));
        Mockito.when(attribute.getBindingValueSet()).thenReturn(Optional.empty());
        return attribute;
    }

    private IMappedType createMappedType(Optional<TypeName> type, Optional<String> typeCode) {
        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getType()).thenReturn(type);
        Mockito.when(mappedType.getTypeCode()).thenReturn(typeCode);
        return mappedType;
    }

    private ITypeFixedValue createSimpleFixedValue(
            String path, String localName, TypeName type, String value, boolean literal) {
        final ITypeFixedValue fixedValue = Mockito.mock(ITypeFixedValue.class);
        Mockito.when(fixedValue.isComplex()).thenReturn(false);
        Mockito.when(fixedValue.getElementId()).thenReturn(localName);
        Mockito.when(fixedValue.getElementPath()).thenReturn(path);
        Mockito.when(fixedValue.getLocalName()).thenReturn(localName);
        Mockito.when(fixedValue.getType()).thenReturn(type);
        Mockito.when(fixedValue.getComponentValues()).thenReturn(ImmutableList.of());

        if (value == null) {
            Mockito.when(fixedValue.getValue()).thenReturn(Optional.empty());
        } else {
            final StringifiedValue stringifiedValue = Mockito.mock(StringifiedValue.class);
            Mockito.when(stringifiedValue.getValue()).thenReturn(value);
            Mockito.when(stringifiedValue.isLiteral()).thenReturn(literal);
            Mockito.when(fixedValue.getValue()).thenReturn(Optional.of(stringifiedValue));
        }
        return fixedValue;
    }

    private ITypeFixedValue createComplexFixedValue(
            String path, String localName, TypeName type, ITypeFixedValue... componentValues) {
        final ITypeFixedValue fixedValue = Mockito.mock(ITypeFixedValue.class);
        Mockito.when(fixedValue.isComplex()).thenReturn(true);
        Mockito.when(fixedValue.getElementId()).thenReturn(localName);
        Mockito.when(fixedValue.getElementPath()).thenReturn(path);
        Mockito.when(fixedValue.getLocalName()).thenReturn(localName);
        Mockito.when(fixedValue.getType()).thenReturn(type);
        Mockito.when(fixedValue.getValue()).thenReturn(Optional.empty());
        Mockito.when(fixedValue.getComponentValues())
                .thenReturn(ImmutableList.copyOf(Arrays.asList(componentValues)));
        return fixedValue;
    }

    /**
     * Creates a process configuration mock that answers every getter with a sensible default value,
     * so that the exact return type of the configuration getters is irrelevant here.
     */
    private ProcessConfiguration createProcessConfiguration() {
        final Answer<Object> defaultAnswer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                final Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType == String.class) {
                    return "/src/main/generated/java";
                }
                if (returnType == Path.class) {
                    return Paths.get("/src/main/generated/java");
                }
                if (returnType == URI.class) {
                    return URI.create("file:/src/main/generated/java");
                }
                if (returnType == Optional.class) {
                    return Optional.empty();
                }
                if (returnType == boolean.class) {
                    return Boolean.FALSE;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock(ProcessConfiguration.class, defaultAnswer);
    }
}

