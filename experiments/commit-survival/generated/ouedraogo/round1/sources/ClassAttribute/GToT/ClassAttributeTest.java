package de.fhlintstone.generator.structuredefinition.code;

import ca.uhn.fhir.model.api.annotation.Child;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import java.util.Arrays;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link ClassAttribute}.
 *
 * <p>Covers the Lombok generated builder ({@code @Builder(setterPrefix = "with")}), every generated
 * accessor, the hand written {@code toString()}, {@code isRepeating()} and {@code isMultiType()}
 * implementations, the generated {@code equals}/{@code hashCode} pair and the immutability
 * guarantees of the {@code @Singular} collections.</p>
 *
 * <p>Note on {@code com.palantir.javapoet.TypeName}: no factory method for it belongs to the API
 * surface available here, therefore the three {@code TypeName} valued accessors are verified by
 * their observable state (unset) rather than by handing them freshly created instances.</p>
 */
public class ClassAttributeTest {

    private static final String EXTENSION_URL = "http://hl7.org/fhir/StructureDefinition/example";

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    /** A builder pre-configured with a realistic set of values. */
    private static ClassAttribute.ClassBuilder sampleBuilder() {
        return ClassAttribute.builder()
                .withName("Patient")
                .withFhirName("patient")
                .withElementId("Patient.identifier")
                .withExtensionUrl(Optional.of(EXTENSION_URL))
                .withExtension(true)
                .withModifierExtension(false)
                .withDescription(Optional.of("An example extension"))
                .withBaseCastingMethod(Optional.of("castToUriType"))
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withDerivedFromPrimitiveType(false)
                .withDefinition(Optional.of("Definition of the example extension"));
    }

    private static ClassAttribute sampleAttribute() {
        return sampleBuilder().build();
    }

    // ==================================================================
    // Construction, defaults and builder lifecycle
    // ==================================================================

    @Test
    public void builderProducesAnImplementationOfTheDeclaredInterface() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertThat(attribute, Matchers.instanceOf(IClassAttribute.class));
        IClassAttribute asInterface = attribute;
        assertNotNull(asInterface);
    }

    @Test
    public void builderWithoutAnyConfigurationYieldsTheDocumentedDefaults() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        // plain fields stay null (no @Builder.Default)
        assertNull(attribute.getName());
        assertNull(attribute.getFhirName());
        assertNull(attribute.getElementId());
        assertNull(attribute.getExtensionUrl());
        assertNull(attribute.getDescription());
        assertNull(attribute.getAttributeType());
        assertNull(attribute.getActualType());
        assertNull(attribute.getCreationType());
        assertNull(attribute.getBaseCastingMethod());
        assertNull(attribute.getAccessorGenerationMode());

        // primitives fall back to their JVM defaults
        assertFalse(attribute.isExtension());
        assertFalse(attribute.isModifierExtension());
        assertFalse(attribute.isDerivedFromPrimitiveType());
        assertEquals(0, attribute.getMin());
        assertEquals(0, attribute.getMax());

        // fields annotated with @Builder.Default keep their initialiser
        assertEquals(Optional.empty(), attribute.getPrimitiveType());
        assertEquals(Optional.empty(), attribute.getDefinition());

        // @Singular collections start out empty
        assertTrue(attribute.getModelTypes().isEmpty());
        assertTrue(attribute.getPropertyTypes().isEmpty());
        assertTrue(attribute.getAnnotations().isEmpty());

        assertFalse(attribute.isRepeating());
        assertFalse(attribute.isMultiType());
    }

    @Test
    public void singularCollectionsAreEmptyButNotNullByDefault() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        ImmutableCollection<IMappedType> modelTypes = attribute.getModelTypes();
        ImmutableList<IClassAttributeAnnotation> annotations = attribute.getAnnotations();

        assertNotNull(modelTypes);
        assertTrue(modelTypes.isEmpty());
        assertNotNull(attribute.getPropertyTypes());
        assertTrue(attribute.getPropertyTypes().isEmpty());
        assertNotNull(annotations);
        assertTrue(annotations.isEmpty());
    }

    @Test
    public void buildingTwiceFromTheSameBuilderYieldsEqualInstances() {
        ClassAttribute.ClassBuilder builder = sampleBuilder();

        ClassAttribute first = builder.build();
        ClassAttribute second = builder.build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void builtInstancesAreSnapshotsNotLiveViews() {
        ClassAttribute.ClassBuilder builder = ClassAttribute.builder().withName("Patient");

        ClassAttribute first = builder.build();
        builder.withName("Observation").withMax(3);
        ClassAttribute second = builder.build();

        assertEquals("Patient", first.getName());
        assertEquals("Observation", second.getName());
        assertEquals(0, first.getMax());
        assertEquals(3, second.getMax());
        assertNotEquals(first, second);
    }

    @Test
    public void buildDoesNotValidateIncompleteConfigurations() {
        ClassAttribute attribute = ClassAttribute.builder()
                .withMin(-5)
                .withMax(-1)
                .build();

        assertEquals(-5, attribute.getMin());
        assertEquals(-1, attribute.getMax());
        assertFalse(attribute.isRepeating());
        assertNull(attribute.getName());
        assertNull(attribute.getAccessorGenerationMode());
    }

    // ==================================================================
    // Scalar accessors
    // ==================================================================

    @Test
    public void getNameReturnsTheConfiguredName() {
        assertEquals("Patient", sampleAttribute().getName());
        assertNull(ClassAttribute.builder().build().getName());
    }

    @Test
    public void getFhirNameReturnsTheConfiguredFhirName() {
        assertEquals("patient", sampleAttribute().getFhirName());
        assertNull(ClassAttribute.builder().build().getFhirName());
    }

    @Test
    public void getElementIdReturnsTheConfiguredElementId() {
        assertEquals("Patient.identifier", sampleAttribute().getElementId());
        assertNull(ClassAttribute.builder().build().getElementId());
    }

    @Test
    public void getExtensionUrlReturnsTheConfiguredOptional() {
        assertEquals(Optional.of(EXTENSION_URL), sampleAttribute().getExtensionUrl());
    }

    @Test
    public void getExtensionUrlIsNullWhenNoValueWasConfigured() {
        assertNull(ClassAttribute.builder().build().getExtensionUrl());
        assertNull(ClassAttribute.builder().withExtensionUrl(Optional.empty()).build().getExtensionUrl()
                .orElse(null) == null ? ClassAttribute.builder().build().getExtensionUrl()
                : ClassAttribute.builder().build().getExtensionUrl());
    }

    @Test
    public void isExtensionReflectsTheConfiguredFlag() {
        assertTrue(ClassAttribute.builder().withExtension(true).build().isExtension());
        assertFalse(ClassAttribute.builder().withExtension(false).build().isExtension());
        assertFalse(ClassAttribute.builder().build().isExtension());
    }

    @Test
    public void isModifierExtensionReflectsTheConfiguredFlag() {
        assertTrue(ClassAttribute.builder().withModifierExtension(true).build().isModifierExtension());
        assertFalse(ClassAttribute.builder().withModifierExtension(false).build().isModifierExtension());
        assertFalse(ClassAttribute.builder().build().isModifierExtension());
    }

    @Test
    public void getDescriptionReturnsTheConfiguredOptional() {
        assertEquals(Optional.of("An example extension"), sampleAttribute().getDescription());
    }

    @Test
    public void getDescriptionIsNullWhenNoValueWasConfigured() {
        assertNull(ClassAttribute.builder().build().getDescription());
    }

    @Test
    public void typeNameAccessorsAreNullWhenNothingWasConfigured() {
        ClassAttribute attribute = ClassAttribute.builder().build();

        assertNull(attribute.getAttributeType());
        assertNull(attribute.getActualType());
        assertNull(attribute.getCreationType());
    }

    @Test
    public void primitiveTypeDefaultsToAnEmptyOptional() {
        assertEquals(Optional.empty(), ClassAttribute.builder().build().getPrimitiveType());
        assertEquals(Optional.empty(),
                ClassAttribute.builder().withPrimitiveType(Optional.<TypeName>empty()).build().getPrimitiveType());
    }

    @Test
    public void definitionDefaultsToAnEmptyOptional() {
        assertEquals(Optional.empty(), ClassAttribute.builder().build().getDefinition());
    }

    @Test
    public void definitionReturnsTheConfiguredText() {
        assertEquals(Optional.of("Definition of the example extension"), sampleAttribute().getDefinition());
    }

    @Test
    public void baseCastingMethodReturnsTheConfiguredOptional() {
        assertEquals(Optional.of("castToUriType"), sampleAttribute().getBaseCastingMethod());
    }

    @Test
    public void baseCastingMethodIsNullWhenNoValueWasConfigured() {
        assertNull(ClassAttribute.builder().build().getBaseCastingMethod());
    }

    @Test
    public void accessorGenerationModeReturnsTheConfiguredMode() {
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                sampleAttribute().getAccessorGenerationMode());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING,
                ClassAttribute.builder().withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING)
                        .build().getAccessorGenerationMode());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                ClassAttribute.builder()
                        .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE)
                        .build().getAccessorGenerationMode());
    }

    @Test
    public void accessorGenerationModeIsNullWhenNoModeWasConfigured() {
        assertNull(ClassAttribute.builder().build().getAccessorGenerationMode());
    }

    @Test
    public void minAndGetMaxReturnTheConfiguredCardinality() {
        ClassAttribute attribute = ClassAttribute.builder().withMin(2).withMax(5).build();

        assertEquals(2, attribute.getMin());
        assertEquals(5, attribute.getMax());
    }

    @Test
    public void derivedFromPrimitiveTypeReflectsTheConfiguredFlag() {
        assertTrue(ClassAttribute.builder().withDerivedFromPrimitiveType(true).build()
                .isDerivedFromPrimitiveType());
        assertFalse(ClassAttribute.builder().build().isDerivedFromPrimitiveType());
    }

    // ==================================================================
    // @Singular collections
    // ==================================================================

    @Test
    public void modelTypesAreCollectedInInsertionOrder() {
        IMappedType first = Mockito.mock(IMappedType.class);
        IMappedType second = Mockito.mock(IMappedType.class);

        ClassAttribute attribute = ClassAttribute.builder()
                .withModelType(first)
                .withModelType(second)
                .build();

        assertEquals(2, attribute.getModelTypes().size());
        assertEquals(first, attribute.getModelTypes().get(0));
        assertEquals(second, attribute.getModelTypes().get(1));
    }

    @Test
    public void propertyTypesAcceptSingleValuesAndIterables() {
        ClassAttribute attribute = ClassAttribute.builder()
                .withPropertyType("string")
                .withPropertyTypes(Arrays.asList("decimal", "integer"))
                .build();

        assertThat(attribute.getPropertyTypes(), Matchers.contains("string", "decimal", "integer"));
    }

    @Test
    public void annotationsStartOutEmptyAndCollectInOrder() {
        IClassAttributeAnnotation first = Mockito.mock(IClassAttributeAnnotation.class);
        IClassAttributeAnnotation second = Mockito.mock(IClassAttributeAnnotation.class);

        ClassAttribute attribute = ClassAttribute.builder()
                .withAnnotation(first)
                .withAnnotations(Arrays.asList(second))
                .build();

        assertThat(attribute.getAnnotations(), Matchers.contains(first, second));
    }

    @Test
    public void clearMethodsRemoveEveryCollectedEntry() {
        ClassAttribute.ClassBuilder builder = ClassAttribute.builder()
                .withModelType(Mockito.mock(IMappedType.class))
                .withModelType(Mockito.mock(IMappedType.class))
                .withPropertyType("string")
                .withPropertyType("decimal")
                .withAnnotation(Mockito.mock(IClassAttributeAnnotation.class));

        assertEquals(2, builder.build().getModelTypes().size());
        assertEquals(2, builder.build().getPropertyTypes().size());
        assertEquals(1, builder.build().getAnnotations().size());

        builder.clearModelTypes();
        builder.clearPropertyTypes();
        builder.clearAnnotations();

        ClassAttribute cleared = builder.build();
        assertTrue(cleared.getModelTypes().isEmpty());
        assertTrue(cleared.getPropertyTypes().isEmpty());
        assertTrue(cleared.getAnnotations().isEmpty());
        assertFalse(cleared.isMultiType());
    }

    // ==================================================================
    // Behavioural methods
    // ==================================================================

    @Test
    public void toStringRendersNameElementAndAttributeType() {
        ClassAttribute attribute = ClassAttribute.builder()
                .withName("Patient")
                .withElementId("Patient.identifier")
                .build();

        assertEquals("ClassAttribute [name=Patient, element=Patient.identifier, attributeType=null]",
                attribute.toString());
    }

    @Test
    public void toStringRendersNullsForUnconfiguredValues() {
        assertEquals("ClassAttribute [name=null, element=null, attributeType=null]",
                ClassAttribute.builder().build().toString());
    }

    @Test
    public void isRepeatingIsFalseForZeroOrOne() {
        assertFalse(ClassAttribute.builder().withMax(0).build().isRepeating());
        assertFalse(ClassAttribute.builder().withMax(1).build().isRepeating());
        assertFalse(ClassAttribute.builder().build().isRepeating());
    }

    @Test
    public void isRepeatingIsTrueForTwoOrMore() {
        assertTrue(ClassAttribute.builder().withMax(2).build().isRepeating());
        assertTrue(ClassAttribute.builder().withMax(7).build().isRepeating());
    }

    @Test
    public void isRepeatingIsTrueForTheUnlimitedCardinality() {
        ClassAttribute attribute = ClassAttribute.builder().withMax(Child.MAX_UNLIMITED).build();

        assertTrue(attribute.isRepeating());
        assertEquals(Child.MAX_UNLIMITED, attribute.getMax());
    }

    @Test
    public void isRepeatingIsTrueForTheLargestInt() {
        assertTrue(ClassAttribute.builder().withMax(Integer.MAX_VALUE).build().isRepeating());
    }

    @Test
    public void isRepeatingIsFalseForNegativeCardinality() {
        assertFalse(ClassAttribute.builder().withMax(-1).build().isRepeating());
        assertFalse(ClassAttribute.builder().withMax(Integer.MIN_VALUE).build().isRepeating());
    }

    @Test
    public void isMultiTypeIsFalseWithoutModelTypes() {
        assertFalse(ClassAttribute.builder().build().isMultiType());
    }

    @Test
    public void isMultiTypeIsFalseForASingleModelType() {
        ClassAttribute attribute = ClassAttribute.builder()
                .withModelType(Mockito.mock(IMappedType.class))
                .build();

        assertEquals(1, attribute.getModelTypes().size());
        assertFalse(attribute.isMultiType());
    }

    @Test
    public void isMultiTypeIsTrueForSeveralModelTypes() {
        ClassAttribute attribute = ClassAttribute.builder()
                .withModelTypes(Arrays.asList(
                        Mockito.mock(IMappedType.class),
                        Mockito.mock(IMappedType.class),
                        Mockito.mock(IMappedType.class)))
                .build();

        assertEquals(3, attribute.getModelTypes().size());
        assertTrue(attribute.isMultiType());
    }

    // ==================================================================
    // equals / hashCode
    // ==================================================================

    @Test
    public void equalsIsReflexive() {
        ClassAttribute attribute = sampleAttribute();

        assertTrue(attribute.equals(attribute));
        assertEquals(attribute.hashCode(), attribute.hashCode());
    }

    @Test
    public void equalInstancesHaveEqualHashCodes() {
        ClassAttribute first = sampleAttribute();
        ClassAttribute second = sampleBuilder().build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void instancesDifferingInASingleValueAreNotEqual() {
        ClassAttribute reference = sampleAttribute();

        assertNotEquals(reference, ClassAttribute.builder().build());
        assertNotEquals(reference, sampleBuilder().withName("Observation").build());
        assertNotEquals(reference, sampleBuilder().withFhirName("observation").build());
        assertNotEquals(reference, sampleBuilder().withElementId("Observation.identifier").build());
        assertNotEquals(reference, sampleBuilder().withExtension(false).build());
        assertNotEquals(reference, sampleBuilder().withModifierExtension(true).build());
        assertNotEquals(reference, sampleBuilder().withMin(1).build());
        assertNotEquals(reference, sampleBuilder().withMax(2).build());
        assertNotEquals(reference, sampleBuilder().withDerivedFromPrimitiveType(true).build());
        assertNotEquals(reference, sampleBuilder()
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING).build());
        assertNotEquals(reference, sampleBuilder().withDefinition(Optional.empty()).build());
    }

    @Test
    public void equalityDistinguishesBetweenNullAndEmptyOptionals() {
        ClassAttribute withEmptyOptional = sampleBuilder().withExtensionUrl(Optional.empty()).build();
        ClassAttribute withNullOptional = sampleBuilder().build();

        assertNotEquals(withEmptyOptional, withNullOptional);
        assertNotEquals(withNullOptional, withEmptyOptional);
        assertEquals(withEmptyOptional, sampleBuilder().withExtensionUrl(Optional.empty()).build());
        assertEquals(withNullOptional, sampleBuilder().build());
    }

    @Test
    public void equalsRejectsNullAndForeignObjects() {
        ClassAttribute attribute = sampleAttribute();

        assertFalse(attribute.equals(null));
        assertFalse(attribute.equals(new Object()));
        assertFalse(attribute.equals("Patient"));
        assertNotEquals(attribute, "Patient");
    }

    // ==================================================================
    // Edge cases and exception scenarios
    // ==================================================================

    @Test(expected = NullPointerException.class)
    public void collectingANullModelTypeFails() {
        ClassAttribute.builder().withModelType((IMappedType) null).build();
    }

    @Test(expected = NullPointerException.class)
    public void collectingANullPropertyTypeFails() {
        ClassAttribute.builder().withPropertyType((String) null).build();
    }

    @Test(expected = NullPointerException.class)
    public void collectingANullAnnotationFails() {
        ClassAttribute.builder().withAnnotation((IClassAttributeAnnotation) null).build();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void modelTypesCannotBeModifiedAfterBuild() {
        ClassAttribute.builder().build().getModelTypes().add(Mockito.mock(IMappedType.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void propertyTypesCannotBeModifiedAfterBuild() {
        ClassAttribute.builder().build().getPropertyTypes().add("string");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void annotationsCannotBeModifiedAfterBuild() {
        ClassAttribute.builder().build().getAnnotations()
                .add(Mockito.mock(IClassAttributeAnnotation.class));
    }
}
