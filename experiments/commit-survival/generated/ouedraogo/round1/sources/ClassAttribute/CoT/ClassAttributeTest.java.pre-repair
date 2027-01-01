package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link ClassAttribute}.
 *
 * <p>No mocking framework is used: the collaborator interfaces of the library
 * ({@link IMappedType}, {@link IClassAttributeAnnotation}) are realised by small
 * concrete test doubles declared below, and all {@code ClassAttribute} instances are
 * created through the Lombok generated builder.</p>
 */
public class ClassAttributeTest {

    private static final TypeName TYPE_STRING = TypeName.get(String.class);
    private static final TypeName TYPE_BOOLEAN = TypeName.get(Boolean.class);
    private static final TypeName TYPE_INTEGER = TypeName.get(Integer.class);

    private static final String EXTENSION_URL =
            "http://hl7.org/fhir/StructureDefinition/patient-birthTime";

    /** Shared instance so that two "identical" builders really produce equal objects. */
    private static final IMappedType SHARED_MODEL_TYPE = simpleMappedType("boolean");
    private static final IClassAttributeAnnotation SHARED_ANNOTATION =
            new TestAnnotation(ImmutableMap.<String, Object>of("value", "true"));

    // -----------------------------------------------------------------------------------------
    // Test doubles / helpers
    // -----------------------------------------------------------------------------------------

    private static final class TestMappedType implements IMappedType {

        private final String profile;
        private final URI profileUri;
        private final String typeCode;
        private final URI typeCodeUri;
        private final TypeName preferredType;
        private final TypeName frameworkType;
        private final TypeName type;

        private TestMappedType(String profile, URI profileUri, String typeCode, URI typeCodeUri,
                TypeName preferredType, TypeName frameworkType, TypeName type) {
            this.profile = profile;
            this.profileUri = profileUri;
            this.typeCode = typeCode;
            this.typeCodeUri = typeCodeUri;
            this.preferredType = preferredType;
            this.frameworkType = frameworkType;
            this.type = type;
        }

        @Override
        public Optional<String> getProfile() {
            return Optional.ofNullable(profile);
        }

        @Override
        public Optional<URI> getProfileURI() {
            return Optional.ofNullable(profileUri);
        }

        @Override
        public Optional<String> getTypeCode() {
            return Optional.ofNullable(typeCode);
        }

        @Override
        public Optional<URI> getTypeCodeURI() {
            return Optional.ofNullable(typeCodeUri);
        }

        @Override
        public Optional<TypeName> getPreferredType() {
            return Optional.ofNullable(preferredType);
        }

        @Override
        public Optional<TypeName> getFrameworkType() {
            return Optional.ofNullable(frameworkType);
        }

        @Override
        public Optional<TypeName> getType() {
            return Optional.ofNullable(type);
        }

        @Override
        public String toString() {
            return "TestMappedType[" + typeCode + "]";
        }
    }

    private static final class TestAnnotation implements IClassAttributeAnnotation {

        private final ImmutableMap<String, Object> parameters;

        private TestAnnotation(ImmutableMap<String, Object> parameters) {
            this.parameters = parameters;
        }

        @Override
        public com.palantir.javapoet.ClassName getAnnotation() {
            // Not relevant for ClassAttribute, which only stores and hands out the annotation.
            return null;
        }

        @Override
        public ImmutableMap<String, Object> getParameters() {
            return parameters;
        }
    }

    private static IMappedType simpleMappedType(String typeCode) {
        return new TestMappedType(null, null, typeCode, null, null, null, null);
    }

    private static List<String> typeCodesOf(ImmutableCollection<IMappedType> modelTypes) {
        List<String> codes = new ArrayList<String>();
        for (IMappedType mappedType : modelTypes) {
            codes.add(mappedType.getTypeCode().orElse(null));
        }
        return codes;
    }

    /** A fully populated attribute used by the majority of the tests. */
    private static ClassAttribute.ClassAttributeBuilder baselineBuilder() {
        return ClassAttribute.builder()
                .withName("active")
                .withFhirName("Patient.active")
                .withElementId("Patient.active")
                .withExtensionUrl(Optional.of(EXTENSION_URL))
                .withExtension(true)
                .withModifierExtension(false)
                .withDescription(Optional.of("Whether the patient record is active"))
                .withAttributeType(TYPE_STRING)
                .withActualType(TYPE_BOOLEAN)
                .withCreationType(TYPE_BOOLEAN)
                .modelType(SHARED_MODEL_TYPE)
                .propertyType("BooleanType")
                .withPrimitiveType(Optional.of(TYPE_BOOLEAN))
                .withBaseCastingMethod(Optional.of("(Boolean) base.get(\"active\")"))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(true)
                .withDefinition(Optional.of("Patient.active"))
                .annotation(SHARED_ANNOTATION);
    }

    private static ClassAttribute baseline() {
        return baselineBuilder().build();
    }

    // -----------------------------------------------------------------------------------------
    // Basic getter functionality
    // -----------------------------------------------------------------------------------------

    @Test
    public void getNameReturnsConfiguredValue() {
        assertEquals("active", baseline().getName());
    }

    @Test
    public void getFhirNameReturnsConfiguredValue() {
        assertEquals("Patient.active", baseline().getFhirName());
    }

    @Test
    public void getElementIdReturnsConfiguredValue() {
        assertEquals("Patient.active", baseline().getElementId());
    }

    @Test
    public void getExtensionUrlReturnsConfiguredOptional() {
        assertEquals(Optional.of(EXTENSION_URL), baseline().getExtensionUrl());
    }

    @Test
    public void extensionFlagIsExposed() {
        assertTrue(baseline().isExtension());
        assertFalse(ClassAttribute.builder().withExtension(false).build().isExtension());
    }

    @Test
    public void modifierExtensionFlagIsExposed() {
        ClassAttribute modifier = ClassAttribute.builder()
                .withExtension(true)
                .withModifierExtension(true)
                .build();
        assertTrue(modifier.isModifierExtension());
        assertTrue(modifier.isExtension());
        assertFalse(baseline().isModifierExtension());
    }

    @Test
    public void getDescriptionReturnsConfiguredOptional() {
        assertEquals(Optional.of("Whether the patient record is active"), baseline().getDescription());
    }

    @Test
    public void typeGettersReturnConfiguredTypeNames() {
        ClassAttribute attribute = baseline();
        assertSame(TYPE_STRING, attribute.getAttributeType());
        assertSame(TYPE_BOOLEAN, attribute.getActualType());
        assertSame(TYPE_BOOLEAN, attribute.getCreationType());
        assertEquals(Optional.of(TYPE_BOOLEAN), attribute.getPrimitiveType());
    }

    @Test
    public void getBaseCastingMethodReturnsConfiguredOptional() {
        assertEquals(Optional.of("(Boolean) base.get(\"active\")"), baseline().getBaseCastingMethod());
    }

    @Test
    public void getAccessorGenerationModeReturnsEveryDeclaredMode() {
        assertEquals(6, AccessorGenerationMode.values().length);
        for (AccessorGenerationMode mode : AccessorGenerationMode.values()) {
            ClassAttribute attribute = ClassAttribute.builder()
                    .withAccessorGenerationMode(mode)
                    .build();
            assertSame(mode, attribute.getAccessorGenerationMode());
            assertEquals(mode.name(), attribute.getAccessorGenerationMode().name());
        }
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING,
                AccessorGenerationMode.valueOf("MULTI_TYPE_REPEATING"));
    }

    @Test
    public void cardinalityAndGettersForFlags() {
        ClassAttribute attribute = baseline();
        assertThat(attribute.getMin(), is(0));
        assertThat(attribute.getMax(), is(1));
        assertTrue(attribute.isDerivedFromPrimitiveType());
        assertFalse(ClassAttribute.builder().withDerivedFromPrimitiveType(false).build()
                .isDerivedFromPrimitiveType());
    }

    @Test
    public void getDefinitionReturnsConfiguredOptional() {
        assertEquals(Optional.of("Patient.active"), baseline().getDefinition());
    }

    @Test
    public void modelTypesAreExposedInInsertionOrder() {
        ClassAttribute attribute = ClassAttribute.builder()
                .modelType(simpleMappedType("boolean"))
                .modelType(simpleMappedType("string"))
                .build();

        ImmutableCollection<IMappedType> modelTypes = attribute.getModelTypes();
        assertEquals(2, modelTypes.size());
        assertEquals(Arrays.asList("boolean", "string"), typeCodesOf(modelTypes));
    }

    @Test
    public void modelTypesExposeTheirOwnAccessors() {
        IMappedType mappedType = new TestMappedType(
                "http://hl7.org/fhir/StructureDefinition/boolean",
                URI.create("http://hl7.org/fhir/StructureDefinition/boolean"),
                "boolean",
                URI.create("http://example.org/type/boolean"),
                TYPE_BOOLEAN, TYPE_BOOLEAN, TYPE_INTEGER);

        ClassAttribute attribute = ClassAttribute.builder().modelType(mappedType).build();

        assertEquals(1, attribute.getModelTypes().size());
        IMappedType stored = attribute.getModelTypes().iterator().next();
        assertSame(mappedType, stored);
        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/boolean"), stored.getProfile());
        assertEquals(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/boolean")),
                stored.getProfileURI());
        assertEquals(Optional.of("boolean"), stored.getTypeCode());
        assertEquals(Optional.of(URI.create("http://example.org/type/boolean")), stored.getTypeCodeURI());
        assertEquals(Optional.of(TYPE_BOOLEAN), stored.getPreferredType());
        assertEquals(Optional.of(TYPE_BOOLEAN), stored.getFrameworkType());
        assertEquals(Optional.of(TYPE_INTEGER), stored.getType());
    }

    @Test
    public void propertyTypesAreExposedInInsertionOrder() {
        ClassAttribute attribute = ClassAttribute.builder()
                .propertyType("StringType")
                .propertyType("BooleanType")
                .build();

        ImmutableList<String> propertyTypes = attribute.getPropertyTypes();
        assertEquals(2, propertyTypes.size());
        assertEquals("StringType", propertyTypes.get(0));
        assertEquals("BooleanType", propertyTypes.get(1));
    }

    @Test
    public void annotationsAreExposedInInsertionOrder() {
        IClassAttributeAnnotation second =
                new TestAnnotation(ImmutableMap.<String, Object>of("value", "false"));

        ClassAttribute attribute = ClassAttribute.builder()
                .annotation(SHARED_ANNOTATION)
                .annotation(second)
                .build();

        ImmutableList<IClassAttributeAnnotation> annotations = attribute.getAnnotations();
        assertEquals(2, annotations.size());
        assertSame(SHARED_ANNOTATION, annotations.get(0));
        assertSame(second, annotations.get(1));
        assertEquals(ImmutableMap.of("value", "true"), annotations.get(0).getParameters());
    }

    @Test
    public void attributeIsUsableThroughItsInterface() {
        IClassAttribute attribute = baseline();

        assertEquals("active", attribute.getName());
        assertEquals("Patient.active", attribute.getFhirName());
        assertEquals("Patient.active", attribute.getElementId());
        assertEquals(Optional.of(EXTENSION_URL), attribute.getExtensionUrl());
        assertTrue(attribute.isExtension());
        assertFalse(attribute.isModifierExtension());
        assertEquals(Optional.of("Whether the patient record is active"), attribute.getDescription());
        assertSame(TYPE_STRING, attribute.getAttributeType());
        assertSame(TYPE_BOOLEAN, attribute.getActualType());
        assertEquals(Optional.of(TYPE_BOOLEAN), attribute.getPrimitiveType());
        assertEquals(1, attribute.getModelTypes().size());
        assertEquals(1, attribute.getPropertyTypes().size());
        assertEquals(Optional.of("(Boolean) base.get(\"active\")"), attribute.getBaseCastingMethod());
        assertFalse(attribute.isMultiType());
        assertFalse(attribute.isRepeating());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                attribute.getAccessorGenerationMode());
        assertEquals(0, attribute.getMin());
        assertEquals(1, attribute.getMax());
        assertTrue(attribute.isDerivedFromPrimitiveType());
        assertEquals(Optional.of("Patient.active"), attribute.getDefinition());
        assertEquals(1, attribute.getAnnotations().size());
    }

    // -----------------------------------------------------------------------------------------
    // Defaults applied by the builder
    // -----------------------------------------------------------------------------------------

    @Test
    public void primitiveDefaultsAreAppliedWhenNothingIsSet() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertThat(attribute.getName(), nullValue());
        assertThat(attribute.getFhirName(), nullValue());
        assertThat(attribute.getElementId(), nullValue());
        assertThat(attribute.getAttributeType(), nullValue());
        assertThat(attribute.getActualType(), nullValue());
        assertThat(attribute.getCreationType(), nullValue());
        assertThat(attribute.getAccessorGenerationMode(), nullValue());

        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifierExtension());
        assertFalse(attribute.isDerivedFromPrimitiveType());
        assertEquals(0, attribute.getMin());
        assertEquals(0, attribute.getMax());

        assertTrue(attribute.getModelTypes().isEmpty());
        assertTrue(attribute.getPropertyTypes().isEmpty());
        assertTrue(attribute.getAnnotations().isEmpty());
        assertFalse(attribute.isMultiType());
        assertFalse(attribute.isRepeating());
    }

    @Test
    public void builderDefaultedOptionalsAreEmptyButNeverNull() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertThat(attribute.getPrimitiveType(), notNullValue());
        assertEquals(Optional.empty(), attribute.getPrimitiveType());
        assertThat(attribute.getDefinition(), notNullValue());
        assertEquals(Optional.empty(), attribute.getDefinition());
    }

    @Test
    public void optionalFieldsWithoutBuilderDefaultStayNull() {
        // Only primitiveType and definition carry @Builder.Default, therefore the remaining
        // Optional fields are null when the builder never touches them.
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertNull(attribute.getExtensionUrl());
        assertNull(attribute.getDescription());
        assertNull(attribute.getBaseCastingMethod());
    }

    // -----------------------------------------------------------------------------------------
    // isRepeating()
    // -----------------------------------------------------------------------------------------

    @Test
    public void isRepeatingIsTrueForMaxGreaterThanOne() {
        assertTrue(ClassAttribute.builder().withMax(2).build().isRepeating());
        assertTrue(ClassAttribute.builder().withMax(5).build().isRepeating());
        assertTrue(ClassAttribute.builder().withMax(Integer.MAX_VALUE).build().isRepeating());
    }

    @Test
    public void isRepeatingIsFalseForMaxOfOne() {
        assertFalse(ClassAttribute.builder().withMax(1).build().isRepeating());
    }

    @Test
    public void isRepeatingIsFalseForMaxOfZero() {
        assertFalse(ClassAttribute.builder().build().isRepeating());
        assertFalse(ClassAttribute.builder().withMin(0).withMax(0).build().isRepeating());
    }

    @Test
    public void negativeCardinalityIsAcceptedWithoutValidation() {
        ClassAttribute attribute = ClassAttribute.builder().withMin(-1).withMax(-1).build();

        assertEquals(-1, attribute.getMin());
        assertEquals(-1, attribute.getMax());
        assertFalse(attribute.isRepeating());
    }

    // -----------------------------------------------------------------------------------------
    // isMultiType()
    // -----------------------------------------------------------------------------------------

    @Test
    public void isMultiTypeIsFalseWithoutModelTypes() {
        assertFalse(ClassAttribute.builder().build().isMultiType());
        assertFalse(baseline().isMultiType());
    }

    @Test
    public void isMultiTypeIsTrueForTwoOrMoreModelTypes() {
        ClassAttribute attribute = ClassAttribute.builder()
                .modelType(simpleMappedType("boolean"))
                .modelType(simpleMappedType("string"))
                .build();

        assertEquals(2, attribute.getModelTypes().size());
        assertTrue(attribute.isMultiType());
    }

    @Test
    public void duplicateModelTypesStillMakeTheAttributeMultiType() {
        ClassAttribute attribute = ClassAttribute.builder()
                .modelType(SHARED_MODEL_TYPE)
                .modelType(SHARED_MODEL_TYPE)
                .build();

        assertEquals(2, attribute.getModelTypes().size());
        assertTrue(attribute.isMultiType());
    }

    @Test
    public void isMultiTypeIgnoresPropertyTypesAndAnnotations() {
        ClassAttribute attribute = ClassAttribute.builder()
                .modelType(SHARED_MODEL_TYPE)
                .propertyType("BooleanType")
                .propertyType("ElementType")
                .propertyType("StringType")
                .annotation(SHARED_ANNOTATION)
                .build();

        assertEquals(3, attribute.getPropertyTypes().size());
        assertEquals(1, attribute.getAnnotations().size());
        assertFalse(attribute.isMultiType());
    }

    // -----------------------------------------------------------------------------------------
    // toString()
    // -----------------------------------------------------------------------------------------

    @Test
    public void toStringFollowsTheDocumentedFormat() {
        ClassAttribute attribute = baseline();

        String rendered = attribute.toString();
        assertThat(rendered, containsString("ClassAttribute [name="));
        assertThat(rendered, containsString(", element=Patient.active"));
        assertThat(rendered, endsWith("]"));
        assertEquals("ClassAttribute [name=" + attribute.getName()
                + ", element=" + attribute.getElementId()
                + ", attributeType=" + attribute.getAttributeType() + "]", rendered);
    }

    @Test
    public void toStringRendersNullForUnsetFields() {
        assertEquals("ClassAttribute [name=null, element=null, attributeType=null]",
                ClassAttribute.builder().build().toString());
    }

    @Test
    public void equalAttributesRenderIdenticalStrings() {
        ClassAttribute first = baseline();
        ClassAttribute second = baseline();

        assertEquals(first, second);
        assertEquals(first.toString(), second.toString());
    }

    // -----------------------------------------------------------------------------------------
    // Collection semantics (immutability, defensive copies, clearing, replacing)
    // -----------------------------------------------------------------------------------------

    @Test
    public void returnedCollectionsAreUnmodifiable() {
        ClassAttribute attribute = baseline();

        try {
            attribute.getModelTypes().add(simpleMappedType("string"));
            fail("Expected UnsupportedOperationException while mutating modelTypes");
        } catch (UnsupportedOperationException expected) {
            // expected - Guava immutable collection
        }
        try {
            attribute.getPropertyTypes().add("IntegerType");
            fail("Expected UnsupportedOperationException while mutating propertyTypes");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            attribute.getAnnotations().add(SHARED_ANNOTATION);
            fail("Expected UnsupportedOperationException while mutating annotations");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void collectionGettersReturnTheSameInstanceOnEveryCall() {
        ClassAttribute attribute = baseline();

        assertSame(attribute.getModelTypes(), attribute.getModelTypes());
        assertSame(attribute.getPropertyTypes(), attribute.getPropertyTypes());
        assertSame(attribute.getAnnotations(), attribute.getAnnotations());
    }

    @Test
    public void collectionsAreCopiedDefensivelyAtBuildTime() {
        List<String> propertyTypes = new ArrayList<String>(Arrays.asList("StringType", "BooleanType"));
        List<IClassAttributeAnnotation> annotations =
                new ArrayList<IClassAttributeAnnotation>(Arrays.asList(SHARED_ANNOTATION));

        ClassAttribute attribute = ClassAttribute.builder()
                .propertyTypes(propertyTypes)
                .annotations(annotations)
                .build();

        propertyTypes.add("IntegerType");
        annotations.clear();

        assertEquals(2, attribute.getPropertyTypes().size());
        assertEquals(1, attribute.getAnnotations().size());
        assertSame(SHARED_ANNOTATION, attribute.getAnnotations().get(0));
    }

    @Test
    public void pluralAdderReplacesPreviouslyCollectedElements() {
        ClassAttribute attribute = ClassAttribute.builder()
                .modelType(simpleMappedType("first"))
                .modelTypes(Arrays.asList(simpleMappedType("second"), simpleMappedType("third")))
                .build();

        assertEquals(Arrays.asList("second", "third"), typeCodesOf(attribute.getModelTypes()));
    }

    @Test
    public void singularAdderAppendsAfterPluralAdder() {
        ClassAttribute attribute = ClassAttribute.builder()
                .modelTypes(Arrays.asList(simpleMappedType("first")))
                .modelType(simpleMappedType("second"))
                .build();

        assertEquals(Arrays.asList("first", "second"), typeCodesOf(attribute.getModelTypes()));
    }

    @Test
    public void clearMethodsRemoveAllCollectedElements() {
        ClassAttribute attribute = baselineBuilder()
                .clearModelTypes()
                .clearPropertyTypes()
                .clearAnnotations()
                .build();

        assertTrue(attribute.getModelTypes().isEmpty());
        assertTrue(attribute.getPropertyTypes().isEmpty());
        assertTrue(attribute.getAnnotations().isEmpty());
        assertFalse(attribute.isMultiType());
    }

    @Test
    public void scalarSettersOverrideEarlierValues() {
        ClassAttribute attribute = baselineBuilder()
                .withName("changed")
                .withMin(1)
                .withMax(3)
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING)
                .build();

        assertEquals("changed", attribute.getName());
        assertEquals(1, attribute.getMin());
        assertEquals(3, attribute.getMax());
        assertTrue(attribute.isRepeating());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING, attribute.getAccessorGenerationMode());
    }

    @Test
    public void singularAdderBehaviourOnNullElementIsVersionIndependent() {
        ClassAttribute.ClassAttributeBuilder builder = ClassAttribute.builder();
        try {
            builder.modelType((IMappedType) null);
            // Some Lombok versions accept null elements - the build must still work.
            assertNotNull(builder.build());
        } catch (NullPointerException expected) {
            // Other Lombok versions reject null elements in @Singular adders - also acceptable.
        }
    }

    // -----------------------------------------------------------------------------------------
    // equals() / hashCode()
    // -----------------------------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndHashCodesMatch() {
        ClassAttribute attribute = baseline();

        assertEquals(attribute, attribute);
        assertEquals(attribute, baseline());
        assertEquals(attribute.hashCode(), baseline().hashCode());
    }

    @Test
    public void equalsIsNullAndOtherTypesSafe() {
        ClassAttribute attribute = baseline();

        assertFalse(attribute.equals(null));
        assertFalse(attribute.equals("not a ClassAttribute"));
        assertTrue(attribute.equals(new Object() {
        }.equals(attribute) || !attribute.equals(new Object()));
    }

    @Test
    public void equalsIsSymmetric() {
        ClassAttribute first = baseline();
        ClassAttribute second = baseline();

        assertEquals(first, second);
        assertEquals(second, first);
    }

    @Test
    public void equalsDetectsDifferenceInEveryField() {
        ClassAttribute baseline = baseline();

        assertFalse("name", baseline.equals(baselineBuilder().withName("other").build()));
        assertFalse("fhirName", baseline.equals(baselineBuilder().withFhirName("other").build()));
        assertFalse("elementId", baseline.equals(baselineBuilder().withElementId("other").build()));
        assertFalse("extensionUrl",
                baseline.equals(baselineBuilder().withExtensionUrl(Optional.of("http://other")).build()));
        assertFalse("extension", baseline.equals(baselineBuilder().withExtension(false).build()));
        assertFalse("modifierExtension",
                baseline.equals(baselineBuilder().withModifierExtension(true).build()));
        assertFalse("description",
                baseline.equals(baselineBuilder().withDescription(Optional.of("other")).build()));
        assertFalse("attributeType",
                baseline.equals(baselineBuilder().withAttributeType(TYPE_INTEGER).build()));
        assertFalse("actualType",
                baseline.equals(baselineBuilder().withActualType(TYPE_INTEGER).build()));
        assertFalse("creationType",
                baseline.equals(baselineBuilder().withCreationType(TYPE_INTEGER).build()));
        assertFalse("modelTypes", baseline.equals(
                ClassAttribute.builder().modelType(simpleMappedType("other")).build()));
        assertFalse("propertyTypes",
                baseline.equals(baselineBuilder().propertyType("OtherType").build()));
        assertFalse("primitiveType",
                baseline.equals(baselineBuilder().withPrimitiveType(Optional.empty()).build()));
        assertFalse("baseCastingMethod", baseline.equals(
                baselineBuilder().withBaseCastingMethod(Optional.of("other")).build()));
        assertFalse("accessorGenerationMode", baseline.equals(baselineBuilder()
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING).build()));
        assertFalse("min", baseline.equals(baselineBuilder().withMin(1).build()));
        assertFalse("max", baseline.equals(baselineBuilder().withMax(2).build()));
        assertFalse("derivedFromPrimitiveType",
                baseline.equals(baselineBuilder().withDerivedFromPrimitiveType(false).build()));
        assertFalse("definition",
                baseline.equals(baselineBuilder().withDefinition(Optional.of("other")).build()));
        assertFalse("annotations", baseline.equals(
                ClassAttribute.builder().annotation(SHARED_ANNOTATION).build()));
    }

    @Test
    public void equalsDistinguishesUnsetFromExplicitlyEmptyOptional() {
        ClassAttribute unset = baselineBuilder().withDescription((Optional<String>) null).build();
        ClassAttribute empty = baselineBuilder().withDescription(Optional.<String>empty()).build();

        assertNotEquals(unset, empty);
        assertNull(unset.getDescription());
        assertEquals(Optional.empty(), empty.getDescription());
    }

    @Test
    public void structurallyEqualCollectionsDoNotBreakEquality() {
        ClassAttribute first = ClassAttribute.builder()
                .propertyTypes(Arrays.asList("StringType", "BooleanType"))
                .modelTypes(Arrays.asList(simpleMappedType("boolean")))
                .build();
        ClassAttribute second = ClassAttribute.builder()
                .propertyTypes(new ArrayList<String>(Arrays.asList("StringType", "BooleanType")))
                .modelTypes(Arrays.asList(simpleMappedType("boolean")))
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void hashCodeDiffersForDistinctAttributes() {
        ClassAttribute first = baseline();
        ClassAttribute second = baselineBuilder().withName("deceased").build();

        assertNotEquals(first, second);
        assertNotEquals(first.hashCode(), second.hashCode());
    }
}
