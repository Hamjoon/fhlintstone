package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.accessors.implementations.IMappedType;


import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.util.Collections;
import java.util.Optional;

import org.junit.Test;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;

import ca.uhn.fhir.model.api.annotation.Child;

/**
 * Comprehensive JUnit‑4 test suite for {@link ClassAttribute}.
 *
 * <p>The test class follows the collaborative‑expert workflow described in the prompt:
 * <ol>
 *   <li>All public methods (including getters) are listed with their signatures.</li>
 *   <li>For each method a basic functional test is provided.</li>
 *   <li>Potential edge‑cases and exception scenarios are identified.</li>
 *   <li>Additional tests target those edge‑cases.</li>
 *   <li>All tests are merged into this single file.</li>
 * </ol>
 *
 * <p>Only APIs that appear in the supplied source code or the declared dependency signatures are used.
 * No mocking frameworks are employed; simple concrete implementations of the required interfaces are
 * provided locally.
 */
public class ClassAttributeTest {

    // ------------------------------------------------------------------------
    // Helper concrete implementations for the interfaces used by ClassAttribute
    // ------------------------------------------------------------------------

    /** Minimal {@link IMappedType} implementation – all optional fields are empty. */
    private static final class SimpleMappedType implements IMappedType {
        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return Optional.empty(); }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    }

    /** Minimal {@link IClassAttributeAnnotation} implementation – returns dummy values. */
    private static final class SimpleAnnotation implements IClassAttributeAnnotation {
        @Override public com.squareup.javapoet.ClassName getAnnotation() {
            return com.squareup.javapoet.ClassName.get(String.class);
        }
        @Override public com.google.common.collect.ImmutableMap<String, Object> getParameters() {
            return com.google.common.collect.ImmutableMap.of();
        }
    }

    // ------------------------------------------------------------------------
    // 1. List of public methods (including getters) with signatures
    // ------------------------------------------------------------------------
    // getName() : String
    // getFhirName() : String
    // getElementId() : String
    // getExtensionUrl() : Optional<String>
    // isExtension() : boolean
    // isModifierExtension() : boolean
    // getDescription() : Optional<String>
    // getAttributeType() : TypeName
    // getActualType() : TypeName
    // getCreationType() : TypeName
    // getPrimitiveType() : Optional<TypeName>
    // getModelTypes() : ImmutableCollection<IMappedType>
    // getPropertyTypes() : ImmutableCollection<String>
    // getBaseCastingMethod() : Optional<String>
    // getAccessorGenerationMode() : AccessorGenerationMode
    // getMin() : int
    // getMax() : int
    // isDerivedFromPrimitiveType() : boolean
    // getDefinition() : Optional<String>
    // getAnnotations() : ImmutableList<IClassAttributeAnnotation>
    // toString() : String
    // isRepeating() : boolean
    // isMultiType() : boolean

    // ------------------------------------------------------------------------
    // 2. Basic functional tests for each public method
    // ------------------------------------------------------------------------

    /** Builds a fully populated {@link ClassAttribute} and checks that every getter returns the supplied value. */
    @Test
    public void testBuilderAndAllGetters() {
        // Arrange – create sample values
        String name = "myName";
        String fhirName = "myFhirName";
        String elementId = "elem123";
        Optional<String> extensionUrl = Optional.of("http://example.org/ext");
        boolean extension = true;
        boolean modifierExtension = false;
        Optional<String> description = Optional.of("A description");
        TypeName attributeType = TypeName.get(String.class);
        TypeName actualType = TypeName.get(Integer.class);
        TypeName creationType = TypeName.get(Long.class);
        Optional<TypeName> primitiveType = Optional.of(TypeName.get(Boolean.class));
        Optional<String> baseCastingMethod = Optional.of("castMethod");
        AccessorGenerationMode mode = AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT;
        int min = 0;
        int max = 1;
        boolean derivedFromPrimitive = true;
        Optional<String> definition = Optional.of("def");
        SimpleMappedType mt1 = new SimpleMappedType();
        SimpleMappedType mt2 = new SimpleMappedType();
        SimpleAnnotation ann1 = new SimpleAnnotation();

        // Act – build the object
        ClassAttribute attr = ClassAttribute.builder()
                .withName(name)
                .withFhirName(fhirName)
                .withElementId(elementId)
                .withExtensionUrl(extensionUrl)
                .withExtension(extension)
                .withModifierExtension(modifierExtension)
                .withDescription(description)
                .withAttributeType(attributeType)
                .withActualType(actualType)
                .withCreationType(creationType)
                .withPrimitiveType(primitiveType)
                .withBaseCastingMethod(baseCastingMethod)
                .withAccessorGenerationMode(mode)
                .withMin(min)
                .withMax(max)
                .withDerivedFromPrimitiveType(derivedFromPrimitive)
                .withDefinition(definition)
                .withModelTypes(mt1)
                .withModelTypes(mt2)
                .withPropertyTypes("typeA")
                .withPropertyTypes("typeB")
                .withAnnotations(ann1)
                .build();

        // Assert – each getter reflects the supplied value
        assertEquals(name, attr.getName());
        assertEquals(fhirName, attr.getFhirName());
        assertEquals(elementId, attr.getElementId());
        assertEquals(extensionUrl, attr.getExtensionUrl());
        assertTrue(attr.isExtension());
        assertFalse(attr.isModifierExtension());
        assertEquals(description, attr.getDescription());
        assertEquals(attributeType, attr.getAttributeType());
        assertEquals(actualType, attr.getActualType());
        assertEquals(creationType, attr.getCreationType());
        assertEquals(primitiveType, attr.getPrimitiveType());
        assertEquals(baseCastingMethod, attr.getBaseCastingMethod());
        assertEquals(mode, attr.getAccessorGenerationMode());
        assertEquals(min, attr.getMin());
        assertEquals(max, attr.getMax());
        assertTrue(attr.isDerivedFromPrimitiveType());
        assertEquals(definition, attr.getDefinition());

        // Collections – order does not matter for ImmutableCollection
        assertThat(attr.getModelTypes(), containsInAnyOrder(mt1, mt2));
        assertThat(attr.getPropertyTypes(), containsInAnyOrder("typeA", "typeB"));
        assertThat(attr.getAnnotations(), contains(ann1));
    }

    /** {@link ClassAttribute#toString()} must contain the three core fields. */
    @Test
    public void testToStringContainsCoreFields() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE)
                .withMin(0)
                .withMax(0)
                .build();

        String s = attr.toString();
        assertThat(s, containsString("name=n"));
        assertThat(s, containsString("element=eid"));
        assertThat(s, containsString("attributeType=" + TypeName.get(String.class)));
    }

    /** {@link ClassAttribute#isRepeating()} – true when max > 1. */
    @Test
    public void testIsRepeatingWhenMaxGreaterThanOne() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(5)               // > 1
                .build();

        assertTrue(attr.isRepeating());
    }

    /** {@link ClassAttribute#isRepeating()} – true when max equals {@link Child#MAX_UNLIMITED}. */
    @Test
    public void testIsRepeatingWhenMaxUnlimited() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(Child.MAX_UNLIMITED)   // sentinel value
                .build();

        assertTrue(attr.isRepeating());
    }

    /** {@link ClassAttribute#isRepeating()} – false for max 0 or 1. */
    @Test
    public void testIsRepeatingWhenMaxOneOrZero() {
        ClassAttribute attrZero = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(0)
                .build();

        ClassAttribute attrOne = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .build();

        assertFalse(attrZero.isRepeating());
        assertFalse(attrOne.isRepeating());
    }

    /** {@link ClassAttribute#isMultiType()} – true when more than one model type is present. */
    @Test
    public void testIsMultiTypeWhenMultipleModelTypes() {
        SimpleMappedType mt1 = new SimpleMappedType();
        SimpleMappedType mt2 = new SimpleMappedType();

        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING)
                .withMin(0)
                .withMax(Child.MAX_UNLIMITED)
                .withModelTypes(mt1)
                .withModelTypes(mt2)
                .build();

        assertTrue(attr.isMultiType());
    }

    /** {@link ClassAttribute#isMultiType()} – false when zero or one model type is present. */
    @Test
    public void testIsMultiTypeWhenZeroOrOneModelType() {
        // Zero model types
        ClassAttribute attrZero = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .build();

        // One model type
        SimpleMappedType mt = new SimpleMappedType();
        ClassAttribute attrOne = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .withModelTypes(mt)
                .build();

        assertFalse(attrZero.isMultiType());
        assertFalse(attrOne.isMultiType());
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case & exception handling tests
    // ------------------------------------------------------------------------

    /** Builder should reject null for required non‑optional fields – expect NPE. */
    @Test(expected = NullPointerException.class)
    public void testBuilderRejectsNullName() {
        ClassAttribute.builder()
                .withName(null)               // mandatory field
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .build();
    }

    /** Optional fields default to {@link Optional#empty()} when not supplied. */
    @Test
    public void testOptionalDefaultsWhenNotProvided() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .build();

        assertEquals(Optional.empty(), attr.getExtensionUrl());
        assertEquals(Optional.empty(), attr.getDescription());
        assertEquals(Optional.empty(), attr.getPrimitiveType());
        assertEquals(Optional.empty(), attr.getBaseCastingMethod());
        assertEquals(Optional.empty(), attr.getDefinition());
    }

    /** Verify that singular collection builders correctly handle empty collections. */
    @Test
    public void testSingularBuildersWithNoElements() {
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(0)
                .withMax(1)
                .build();

        assertTrue(attr.getModelTypes().isEmpty());
        assertTrue(attr.getPropertyTypes().isEmpty());
        assertTrue(attr.getAnnotations().isEmpty());
    }

    /** Ensure that {@code max} values lower than {@code min} do not affect {@code isRepeating()} logic (the class does not validate the relationship). */
    @Test
    public void testMaxLessThanMinDoesNotThrow() {
        // This is an illegal FHIR cardinality, but ClassAttribute does not enforce it.
        ClassAttribute attr = ClassAttribute.builder()
                .withName("n")
                .withFhirName("f")
                .withElementId("eid")
                .withAttributeType(TypeName.get(String.class))
                .withActualType(TypeName.get(String.class))
                .withCreationType(TypeName.get(String.class))
                .withExtension(false)
                .withModifierExtension(false)
                .withAccessorGenerationMode(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT)
                .withMin(5)
                .withMax(3)                // max < min
                .build();

        // The method only looks at max, so it should return false (3 <= 1 is false, 3 > 1 is true)
        assertTrue(attr.isRepeating()); // because max > 1
    }

    // ------------------------------------------------------------------------
    // 4. Comprehensive test covering typical usage and all identified edge cases
    // ------------------------------------------------------------------------

    /** End‑to‑end test that combines typical values with edge‑case collections. */
    @Test
    public void testCombinedTypicalAndEdgeCases() {
        SimpleMappedType mtA = new SimpleMappedType();
        SimpleMappedType mtB = new SimpleMappedType();

        SimpleAnnotation annA = new SimpleAnnotation();

        ClassAttribute attr = ClassAttribute.builder()
                .withName("combined")
                .withFhirName("combinedFhir")
                .withElementId("combinedId")
                .withExtensionUrl(Optional.empty())
                .withExtension(false)
                .withModifierExtension(true)
                .withDescription(Optional.of("combined description"))
                .withAttributeType(TypeName.get(java.math.BigDecimal.class))
                .withActualType(TypeName.get(java.math.BigDecimal.class))
                .withCreationType(TypeName.get(java.math.BigDecimal.class))
                .withPrimitiveType(Optional.of(TypeName.get(double.class)))
                .withBaseCastingMethod(Optional.of("toBigDecimal"))
                .withAccessorGenerationMode(AccessorGenerationMode.MULTI_TYPE_REPEATING)
                .withMin(0)
                .withMax(Child.MAX_UNLIMITED)
                .withDerivedFromPrimitiveType(false)
                .withDefinition(Optional.of("combined definition"))
                .withModelTypes(mtA)
                .withModelTypes(mtB)
                .withPropertyTypes("typeX")
                .withPropertyTypes("typeY")
                .withAnnotations(annA)
                .build();

        // Verify getters
        assertEquals("combined", attr.getName());
        assertEquals("combinedFhir", attr.getFhirName());
        assertEquals("combinedId", attr.getElementId());
        assertEquals(Optional.empty(), attr.getExtensionUrl());
        assertFalse(attr.isExtension());
        assertTrue(attr.isModifierExtension());
        assertEquals(Optional.of("combined description"), attr.getDescription());
        assertEquals(TypeName.get(java.math.BigDecimal.class), attr.getAttributeType());
        assertEquals(TypeName.get(java.math.BigDecimal.class), attr.getActualType());
        assertEquals(TypeName.get(java.math.BigDecimal.class), attr.getCreationType());
        assertEquals(Optional.of(TypeName.get(double.class)), attr.getPrimitiveType());
        assertEquals(Optional.of("toBigDecimal"), attr.getBaseCastingMethod());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING, attr.getAccessorGenerationMode());
        assertEquals(0, attr.getMin());
        assertEquals(Child.MAX_UNLIMITED, attr.getMax());
        assertFalse(attr.isDerivedFromPrimitiveType());
        assertEquals(Optional.of("combined definition"), attr.getDefinition());

        // Collections
        assertThat(attr.getModelTypes(), containsInAnyOrder(mtA, mtB));
        assertThat(attr.getPropertyTypes(), containsInAnyOrder("typeX", "typeY"));
        assertThat(attr.getAnnotations(), contains(annA));

        // Behavioural methods
        assertTrue(attr.isRepeating());   // unlimited => repeating
        assertTrue(attr.isMultiType());   // two model types
    }
}
