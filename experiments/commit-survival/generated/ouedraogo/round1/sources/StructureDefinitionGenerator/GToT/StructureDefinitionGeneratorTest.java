/*
 * JUnit 4 test suite for de.fhlintstone.generator.structuredefinition.StructureDefinitionGenerator.
 *
 * The class under test exposes exactly one public method (generate(..)) plus its DI
 * constructor. All other logic is private and therefore exercised exclusively through
 * generate(..). Results are observed through the public contract of the emitted code
 * model (TopLevelClass / ClassData / ClassAttribute / IFixedValueRule) and through the
 * collaborators' verifiable interactions.
 *
 * Collaborators for which the supplied API provides no constructor or factory are
 * obtained via Mockito (no hand written implementations of library interfaces).
 */
package de.fhlintstone.generator.structuredefinition;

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
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link StructureDefinitionGenerator}.
 */
public class StructureDefinitionGeneratorTest {

    private static final URI RESOURCE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/de-test-resource");
    private static final ClassName TARGET_CLASS_NAME =
            ClassName.get("de.fhlintstone.fhir.model", "DeTestResource");
    private static final ClassName SUPER_TYPE =
            ClassName.get("de.fhlintstone.fhir.model", "DomainResource");
    private static final ClassName BACKBONE_TYPE =
            ClassName.get("de.fhlintstone.fhir.model", "BackboneElement");
    private static final ClassName STRING_TYPE =
            ClassName.get("java.lang", "String");
    private static final ClassName BOOLEAN_TYPE =
            ClassName.get("java.lang", "Boolean");

    private IFrameworkTypeLocator frameworkTypeLocator;
    private ICodeEmitter codeEmitter;
    private ProcessConfiguration configuration;
    private ITypeInformation typeInformation;
    private StructureDefinitionGenerator generator;

    @Before
    public void setUp() {
        this.frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        this.codeEmitter = mock(ICodeEmitter.class);
        this.configuration = mock(ProcessConfiguration.class);
        this.typeInformation = mock(ITypeInformation.class);
        this.generator = new StructureDefinitionGenerator(this.frameworkTypeLocator, this.codeEmitter);

        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(any(TypeName.class))).thenReturn(false);
        when(this.frameworkTypeLocator.determinePrimitiveType(any(TypeName.class))).thenReturn(Optional.empty());
        when(this.frameworkTypeLocator.getBaseCastingMethod(any(TypeName.class))).thenReturn(Optional.empty());

        stubTopLevelTypeInformation(this.typeInformation, StructureClassInstantiation.DEFAULT);
    }

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    private void stubTopLevelTypeInformation(final ITypeInformation info,
                                             final StructureClassInstantiation instantiation) {
        final StructureDefinitionClassConfiguration classConfiguration =
                mock(StructureDefinitionClassConfiguration.class);
        when(classConfiguration.getInstantiation()).thenReturn(instantiation);

        when(info.getTypeName()).thenReturn(TARGET_CLASS_NAME);
        when(info.getResourceURI()).thenReturn(RESOURCE_URI);
        when(info.getDefinitionName()).thenReturn("DeTestResource");
        when(info.getDescription()).thenReturn(Optional.empty());
        when(info.getClassAnnotation()).thenReturn(Optional.empty());
        when(info.getTopLevelConfiguration()).thenReturn(Optional.of(classConfiguration));
        when(info.getParentTypeName()).thenReturn(Optional.of(SUPER_TYPE));
        when(info.getAttributes()).thenReturn(ImmutableList.<ITypeAttribute>of());
        when(info.getFixedValues()).thenReturn(ImmutableList.<ITypeFixedValue>of());
        when(info.getNestedTypes()).thenReturn(ImmutableList.<ITypeInformation>of());
    }

    private ITypeAttribute stubAttribute(final String javaName,
                                        final String fhirName,
                                        final int min,
                                        final int max,
                                        final TypeName attributeType,
                                        final int modelTypeCount) {
        final ITypeAttribute attribute = mock(ITypeAttribute.class);
        when(attribute.getJavaName()).thenReturn(javaName);
        when(attribute.getFhirName()).thenReturn(fhirName);
        when(attribute.getElementId()).thenReturn("StructureDefinition.snapshot.element[1]");
        when(attribute.getMin()).thenReturn(min);
        when(attribute.getMax()).thenReturn(max);
        when(attribute.getAttributeType()).thenReturn(attributeType);
        when(attribute.isExtension()).thenReturn(false);
        when(attribute.isModifier()).thenReturn(false);
        when(attribute.getExtensionUrl()).thenReturn(Optional.empty());
        when(attribute.getDefinition()).thenReturn(Optional.empty());
        when(attribute.getShortDefinition()).thenReturn(Optional.empty());
        when(attribute.getBindingValueSet()).thenReturn(Optional.empty());

        final ImmutableList.Builder<IMappedType> mappedTypes = ImmutableList.builder();
        for (int index = 0; index < modelTypeCount; index++) {
            final IMappedType mappedType = mock(IMappedType.class);
            when(mappedType.getTypeCode()).thenReturn(index == 0 ? Optional.of("boolean") : Optional.empty());
            when(mappedType.getType()).thenReturn(Optional.empty());
            mappedTypes.add(mappedType);
        }
        when(attribute.getModelTypes()).thenReturn(mappedTypes.build());
        return attribute;
    }

    private ITypeInformation stubNestedType(final StructureClassInstantiation instantiation,
                                            final TypeName typeName,
                                            final Optional<String> elementId) {
        final ITypeInformation nested = mock(ITypeInformation.class);
        final NestedClassConfiguration nestedConfiguration = mock(NestedClassConfiguration.class);
        when(nestedConfiguration.getInstantiation()).thenReturn(instantiation);

        when(nested.getTypeName()).thenReturn(typeName);
        when(nested.getResourceURI()).thenReturn(RESOURCE_URI);
        when(nested.getDefinitionName()).thenReturn("DeTestResource.NestedPart");
        when(nested.getClassAnnotation()).thenReturn(Optional.empty());
        when(nested.getNestedConfiguration()).thenReturn(Optional.of(nestedConfiguration));
        when(nested.getParentTypeName()).thenReturn(Optional.of(BACKBONE_TYPE));
        when(nested.getElementId()).thenReturn(elementId);
        when(nested.getAttributes()).thenReturn(ImmutableList.<ITypeAttribute>of());
        when(nested.getFixedValues()).thenReturn(ImmutableList.<ITypeFixedValue>of());
        when(nested.getNestedTypes()).thenReturn(ImmutableList.<ITypeInformation>of());
        return nested;
    }

    private ITypeFixedValue stubFixedValue(final boolean complex,
                                           final String localName,
                                           final String path,
                                           final TypeName type,
                                           final Optional<StringifiedValue> value) {
        final ITypeFixedValue fixedValue = mock(ITypeFixedValue.class);
        when(fixedValue.isComplex()).thenReturn(complex);
        when(fixedValue.getElementId()).thenReturn("StructureDefinition.snapshot.element[3]");
        when(fixedValue.getElementPath()).thenReturn(path);
        when(fixedValue.getLocalName()).thenReturn(localName);
        when(fixedValue.getType()).thenReturn(type);
        when(fixedValue.getValue()).thenReturn(value);
        when(fixedValue.getComponentValues()).thenReturn(ImmutableList.<ITypeFixedValue>of());
        return fixedValue;
    }

    private StringifiedValue stubStringifiedValue(final String value, final boolean literal) {
        final StringifiedValue stringifiedValue = mock(StringifiedValue.class);
        when(stringifiedValue.getValue()).thenReturn(Optional.of(value));
        when(stringifiedValue.isLiteral()).thenReturn(literal);
        return stringifiedValue;
    }

    private TopLevelClass captureGeneratedTopLevelClass() throws GeneratorException {
        final ArgumentCaptor<ITopLevelClass> captor = ArgumentCaptor.forClass(ITopLevelClass.class);
        verify(this.codeEmitter).generate(captor.capture());
        return (TopLevelClass) captor.getValue();
    }

    // -----------------------------------------------------------------------------------------
    // constructor
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorAcceptsInjectedCollaborators() {
        final StructureDefinitionGenerator instance =
                new StructureDefinitionGenerator(this.frameworkTypeLocator, this.codeEmitter);
        assertNotNull(instance);
    }

    // -----------------------------------------------------------------------------------------
    // generate(..) - typical use cases
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGenerateEmitsTopLevelClassForValidTypeInformation() throws Exception {
        this.generator.generate(this.configuration, this.typeInformation);

        final TopLevelClass generated = captureGeneratedTopLevelClass();
        assertNotNull(generated);
        assertThat(generated.getAttributes(), hasSize(0));
        assertThat(generated.getNestedClasses(), hasSize(0));
        assertThat(generated.getFixedValueRules(), hasSize(0));
    }

    @Test
    public void testGenerateHonoursAbstractInstantiationOfTopLevelClass() throws Exception {
        stubTopLevelTypeInformation(this.typeInformation, StructureClassInstantiation.ABSTRACT);

        this.generator.generate(this.configuration, this.typeInformation);

        assertNotNull(captureGeneratedTopLevelClass());
    }

    @Test
    public void testGenerateTransfersSingleTypeNonRepeatingAttribute() throws Exception {
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                stubAttribute("active", "active", 0, 1, BOOLEAN_TYPE, 1)));

        this.generator.generate(this.configuration, this.typeInformation);

        final TopLevelClass generated = captureGeneratedTopLevelClass();
        assertThat(generated.getAttributes(), hasSize(1));
        final ClassAttribute attribute = (ClassAttribute) generated.getAttributes().get(0);
        assertFalse(attribute.isRepeating());
        assertFalse(attribute.isMultiType());
        verify(this.frameworkTypeLocator).determinePrimitiveType(any(TypeName.class));
    }

    @Test
    public void testGenerateMarksRepeatingMultiTypeAttribute() throws Exception {
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                stubAttribute("identifier", "identifier", 0, 3, STRING_TYPE, 2)));

        this.generator.generate(this.configuration, this.typeInformation);

        final TopLevelClass generated = captureGeneratedTopLevelClass();
        assertThat(generated.getAttributes(), hasSize(1));
        final ClassAttribute attribute = (ClassAttribute) generated.getAttributes().get(0);
        assertTrue(attribute.isRepeating());
        assertTrue(attribute.isMultiType());
    }

    @Test
    public void testGeneratePreservesAllSourceAttributes() throws Exception {
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                stubAttribute("status", "status", 1, 1, STRING_TYPE, 1),
                stubAttribute("identifier", "identifier", 0, 3, STRING_TYPE, 1),
                stubAttribute("note", "note", 0, 1, BACKBONE_TYPE, 1)));

        this.generator.generate(this.configuration, this.typeInformation);

        assertThat(captureGeneratedTopLevelClass().getAttributes(), hasSize(3));
    }

    @Test
    public void testGenerateSupportsFullyAnnotatedExtensionAttribute() throws Exception {
        final ITypeAttribute extensionAttribute =
                stubAttribute("supportingInformation", "subject.extension", 0, 1, STRING_TYPE, 2);
        when(extensionAttribute.isExtension()).thenReturn(true);
        when(extensionAttribute.isModifier()).thenReturn(true);
        when(extensionAttribute.getExtensionUrl()).thenReturn(Optional.of("http://hl7.org/fhir/StructureDefinition/x"));
        when(extensionAttribute.getDefinition()).thenReturn(Optional.of("Additional information."));
        when(extensionAttribute.getShortDefinition()).thenReturn(Optional.of("More info"));
        when(extensionAttribute.getBindingValueSet())
                .thenReturn(Optional.of("http://hl7.org/fhir/ValueSet/document-classification"));
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(extensionAttribute));

        this.generator.generate(this.configuration, this.typeInformation);

        assertThat(captureGeneratedTopLevelClass().getAttributes(), hasSize(1));
    }

    @Test
    public void testGenerateCreatesNestedClasses() throws Exception {
        final ITypeInformation nested =
                stubNestedType(StructureClassInstantiation.ABSTRACT,
                        ClassName.get("de.fhlintstone.fhir.model", "DeTestResource", "NestedPart"),
                        Optional.of("StructureDefinition.snapshot.element[2]"));
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nested));

        this.generator.generate(this.configuration, this.typeInformation);

        assertThat(captureGeneratedTopLevelClass().getNestedClasses(), hasSize(1));
    }

    @Test
    public void testGenerateAddsSimpleFixedValueRule() throws Exception {
        final ITypeFixedValue fixedValue = stubFixedValue(false, "active", "DeTestResource.active",
                BOOLEAN_TYPE, Optional.of(stubStringifiedValue("true", true)));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(fixedValue));

        this.generator.generate(this.configuration, this.typeInformation);

        final TopLevelClass generated = captureGeneratedTopLevelClass();
        assertThat(generated.getFixedValueRules(), hasSize(1));
        final IFixedValueRule rule = generated.getFixedValueRules().get(0);
        assertEquals("DeTestResource.active", rule.getPath());
        assertEquals("active", rule.getPropertyName());
        assertEquals(Optional.empty(), rule.getPrefix());
        assertEquals(BOOLEAN_TYPE, rule.getPropertyType());
        assertEquals(Optional.of("true"), rule.getValue());
        assertTrue(rule.isLiteral());
        assertThat(rule.getProperties(), hasSize(0));
    }

    @Test
    public void testGenerateAddsPrefixedComponentFixedValueRules() throws Exception {
        final ITypeFixedValue urlComponent = stubFixedValue(false, "url", "DeTestResource.extension.url",
                STRING_TYPE, Optional.of(stubStringifiedValue("http://example.com", false)));
        final ITypeFixedValue extension = stubFixedValue(true, "extension", "DeTestResource.extension",
                BACKBONE_TYPE, Optional.empty());
        when(extension.getComponentValues()).thenReturn(ImmutableList.of(urlComponent));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(extension));

        this.generator.generate(this.configuration, this.typeInformation);

        final TopLevelClass generated = captureGeneratedTopLevelClass();
        assertThat(generated.getFixedValueRules(), hasSize(1));
        final IFixedValueRule outerRule = generated.getFixedValueRules().get(0);
        assertEquals("extension", outerRule.getPropertyName());
        assertEquals(Optional.empty(), outerRule.getPrefix());
        assertEquals(Optional.empty(), outerRule.getValue());
        assertThat(outerRule.getProperties(), hasSize(1));

        final IFixedValueRule componentRule = outerRule.getProperties().get(0);
        assertEquals("url", componentRule.getPropertyName());
        assertEquals(Optional.of("extension"), componentRule.getPrefix());
        assertEquals(Optional.of("http://example.com"), componentRule.getValue());
        assertFalse(componentRule.isLiteral());
    }

    @Test
    public void testGenerateBuildsNestedComponentPrefixes() throws Exception {
        final ITypeFixedValue systemComponent = stubFixedValue(false, "system",
                "DeTestResource.extension.url.system", STRING_TYPE,
                Optional.of(stubStringifiedValue("http://terminology.hl7.org/CodeSystem/v3-ActReason", true)));
        final ITypeFixedValue urlComponent = stubFixedValue(true, "url",
                "DeTestResource.extension.url", STRING_TYPE, Optional.empty());
        when(urlComponent.getComponentValues()).thenReturn(ImmutableList.of(systemComponent));
        final ITypeFixedValue extension = stubFixedValue(true, "extension", "DeTestResource.extension",
                BACKBONE_TYPE, Optional.empty());
        when(extension.getComponentValues()).thenReturn(ImmutableList.of(urlComponent));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(extension));

        this.generator.generate(this.configuration, this.typeInformation);

        final TopLevelClass generated = captureGeneratedTopLevelClass();
        final IFixedValueRule outerRule = generated.getFixedValueRules().get(0);
        assertThat(outerRule.getProperties(), hasSize(1));
        final IFixedValueRule middleRule = outerRule.getProperties().get(0);
        assertEquals(Optional.of("extension"), middleRule.getPrefix());
        assertThat(middleRule.getProperties(), hasSize(1));

        final IFixedValueRule leafRule = middleRule.getProperties().get(0);
        assertEquals("system", leafRule.getPropertyName());
        assertEquals(Optional.of("extension_url"), leafRule.getPrefix());
        assertEquals(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActReason"), leafRule.getValue());
        assertTrue(leafRule.isLiteral());
    }

    // -----------------------------------------------------------------------------------------
    // generate(..) - edge cases
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGenerateThrowsGeneratorExceptionWhenTargetTypeNameIsNotAClassName() throws Exception {
        when(this.typeInformation.getTypeName()).thenReturn(
                ParameterizedTypeName.get(ClassName.get(List.class), STRING_TYPE));

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected a GeneratorException for a non ClassName target type");
        } catch (final GeneratorException exception) {
            assertThat(exception.getMessage(), containsString("is not a ClassName"));
            assertThat(exception.getMessage(), containsString(RESOURCE_URI.toString()));
        }

        verify(this.codeEmitter, never()).generate(any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateDoesNotQueryPrimitiveTypeForRepeatingAttribute() throws Exception {
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(
                stubAttribute("given", "given", 0, 2, STRING_TYPE, 1)));

        this.generator.generate(this.configuration, this.typeInformation);

        assertThat(captureGeneratedTopLevelClass().getAttributes(), hasSize(1));
        verify(this.frameworkTypeLocator, never()).determinePrimitiveType(any(TypeName.class));
    }

    @Test
    public void testGenerateAddsFixedValueRuleWithoutStringifiedValue() throws Exception {
        final ITypeFixedValue fixedValue =
                stubFixedValue(false, "value", "DeTestResource.value", STRING_TYPE, Optional.empty());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(fixedValue));

        this.generator.generate(this.configuration, this.typeInformation);

        final TopLevelClass generated = captureGeneratedTopLevelClass();
        assertThat(generated.getFixedValueRules(), hasSize(1));
        final IFixedValueRule rule = generated.getFixedValueRules().get(0);
        assertEquals("value", rule.getPropertyName());
        assertEquals(Optional.empty(), rule.getValue());
        assertFalse(rule.isLiteral());
    }

    // -----------------------------------------------------------------------------------------
    // generate(..) - error scenarios
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGenerateThrowsWhenTopLevelConfigurationIsMissing() throws Exception {
        when(this.typeInformation.getTopLevelConfiguration()).thenReturn(Optional.empty());

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected a NoSuchElementException when the top level configuration is missing");
        } catch (final NoSuchElementException exception) {
            assertNotNull(exception);
        }

        verify(this.codeEmitter, never()).generate(any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateThrowsWhenParentTypeNameIsMissing() throws Exception {
        when(this.typeInformation.getParentTypeName()).thenReturn(Optional.empty());

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected a NoSuchElementException when the parent type name is missing");
        } catch (final NoSuchElementException exception) {
            assertNotNull(exception);
        }

        verify(this.codeEmitter, never()).generate(any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateThrowsWhenNestedConfigurationIsMissing() throws Exception {
        final ITypeInformation nested = stubNestedType(StructureClassInstantiation.DEFAULT,
                ClassName.get("de.fhlintstone.fhir.model", "DeTestResource", "NestedPart"),
                Optional.of("StructureDefinition.snapshot.element[2]"));
        when(nested.getNestedConfiguration()).thenReturn(Optional.empty());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nested));

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected a NoSuchElementException when the nested configuration is missing");
        } catch (final NoSuchElementException exception) {
            assertNotNull(exception);
        }

        verify(this.codeEmitter, never()).generate(any(ITopLevelClass.class));
    }

    @Test
    public void testGenerateThrowsWhenNestedElementIdIsMissing() throws Exception {
        final ITypeInformation nested = stubNestedType(StructureClassInstantiation.DEFAULT,
                ClassName.get("de.fhlintstone.fhir.model", "DeTestResource", "NestedPart"),
                Optional.empty());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nested));

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected a NoSuchElementException when the nested element id is missing");
        } catch (final NoSuchElementException exception) {
            assertNotNull(exception);
        }
    }

    @Test
    public void testGenerateThrowsClassCastExceptionForNonClassNameNestedType() throws Exception {
        final ITypeInformation nested = stubNestedType(StructureClassInstantiation.DEFAULT,
                ParameterizedTypeName.get(ClassName.get(List.class), STRING_TYPE),
                Optional.of("StructureDefinition.snapshot.element[2]"));
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nested));

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected a ClassCastException for a nested type without a ClassName");
        } catch (final ClassCastException exception) {
            assertNotNull(exception);
        }
    }

    @Test
    public void testGenerateThrowsWhenExtensionUrlIsMissing() throws Exception {
        final ITypeAttribute extensionAttribute =
                stubAttribute("supportingInformation", "subject.extension", 0, 1, STRING_TYPE, 1);
        when(extensionAttribute.isExtension()).thenReturn(true);
        when(extensionAttribute.getExtensionUrl()).thenReturn(Optional.empty());
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(extensionAttribute));

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected a NoSuchElementException when an extension attribute has no URL");
        } catch (final NoSuchElementException exception) {
            assertNotNull(exception);
        }

        verify(this.codeEmitter, never()).generate(any(ITopLevelClass.class));
    }

    @Test
    public void testGeneratePropagatesGeneratorExceptionFromCodeEmitter() throws Exception {
        doThrow(new GeneratorException("unable to emit class"))
                .when(this.codeEmitter).generate(any(ITopLevelClass.class));

        try {
            this.generator.generate(this.configuration, this.typeInformation);
            fail("expected the GeneratorException of the code emitter to propagate");
        } catch (final GeneratorException exception) {
            assertEquals("unable to emit class", exception.getMessage());
        }
    }
}
