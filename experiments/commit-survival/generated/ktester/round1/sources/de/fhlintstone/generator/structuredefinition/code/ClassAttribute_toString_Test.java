/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ClassAttribute_toString_Test {

    private static final String ATTRIBUTE_NAME = "birthDate";

    private static final String ELEMENT_ID = "Patient.birthDate";

    /**
     * Shared, immutable fixtures - created once for all test cases.
     */
    private static TypeName sharedClassName;

    private static TypeName sharedPrimitiveType;

    /**
     * Fresh instance under test for every single test case.
     */
    private ClassAttribute attribute;

    private IMappedType modelType;

    /**
     * Number of characters that {@code toString()} contributes through its fixed literals
     * ("ClassAttribute [name=", ", element=", ", attributeType=", "]"). Used to verify that no
     * truncation happens for very large field values.
     */
    private static final int FORMAT_OVERHEAD = "ClassAttribute [name=".length() + ", element=".length() + ", attributeType=".length() + "]".length();

    @BeforeAll
    static void setupBeforeAll() {
        // Types are immutable / stateless, therefore they can safely be reused across tests.
        sharedClassName = ClassName.get("de.fhlintstone.model", "HumanName");
        sharedPrimitiveType = TypeName.BOOLEAN;
    }

    @BeforeEach
    void setupBeforeEach() {
        modelType = mock(IMappedType.class, "type 1");
        attribute = ClassAttribute.builder().withName(ATTRIBUTE_NAME).withElementId(ELEMENT_ID).withAttributeType(sharedClassName).build();
    }

    @AfterEach
    void teardownAfterEach() {
        attribute = null;
        modelType = null;
    }

    /**
     * Isolates the (verbose) builder invocations from the actual assertions.
     *
     * @param name          value for the {@code name} field, may be {@code null}
     * @param elementId     value for the {@code elementId} field, may be {@code null}
     * @param attributeType value for the {@code attributeType} field, may be {@code null}
     * @return a freshly built {@link ClassAttribute}
     */
    private static ClassAttribute attributeWith(final String name, final String elementId, final TypeName attributeType) {
        return ClassAttribute.builder().withName(name).withElementId(elementId).withAttributeType(attributeType).build();
    }

    static Stream<Arguments> fullyPopulatedAttributes() {
        return // Typical object type - rendered with its fully qualified name.
        Stream.// Typical object type - rendered with its fully qualified name.
        of(// Primitive type - rendered using the simple primitive representation.
        Arguments.of("firstName", "Patient.name", TypeName.get(String.class), "ClassAttribute [name=firstName, element=Patient.name, " + "attributeType=java.lang.String]"), Arguments.of("age", "Patient.age", TypeName.INT, "ClassAttribute [name=age, element=Patient.age, attributeType=int]"));
    }

    static Stream<Arguments> attributesWithNullFields() {
        return // Completely empty builder - every field is null.
        Stream.// Completely empty builder - every field is null.
        of(// Only the first field is missing.
        Arguments.of(null, null, null, "ClassAttribute [name=null, element=null, attributeType=null]"), // Only the middle field is missing - surrounding delimiters stay intact.
        Arguments.of(null, "onlyElement", TypeName.BOOLEAN, "ClassAttribute [name=null, element=onlyElement, attributeType=boolean]"), // Only the last field is missing - the trailing ']' is still appended.
        Arguments.of("birthDate", null, TypeName.get(Date.class), "ClassAttribute [name=birthDate, element=null, attributeType=java.util.Date]"), Arguments.of("identifier", "Identifier.value", null, "ClassAttribute [name=identifier, element=Identifier.value, " + "attributeType=null]"));
    }

    static Stream<Arguments> emptyOrBlankValues() {
        return Stream.of(Arguments.of("", "", TypeName.get(Object.class), "ClassAttribute [name=, element=, attributeType=java.lang.Object]"), Arguments.of("   ", "   ", TypeName.VOID, "ClassAttribute [name=   , element=   , attributeType=void]"));
    }

    static Stream<Arguments> complexTypeNames() {
        final TypeName listOfString = ParameterizedTypeName.get(ClassName.get(List.class), TypeName.get(String.class));
        final TypeName selfReference = ClassName.get(ClassAttribute.class);
        final TypeName intArray = TypeName.get(int[].class);
        return Stream.of(Arguments.of("names", "Patient.name", listOfString, "ClassAttribute [name=names, element=Patient.name, " + "attributeType=java.util.List<java.lang.String>]"), Arguments.of("deputy", "Practitioner.deputy", selfReference, "ClassAttribute [name=deputy, element=Practitioner.deputy, " + "attributeType=de.fhlintstone.generator.structuredefinition.code." + "ClassAttribute]"), Arguments.of("arrayField", "Observation.value", intArray, "ClassAttribute [name=arrayField, element=Observation.value, " + "attributeType=int[]]"));
    }

    static Stream<Arguments> specialCharactersAndUnicode() {
        return Stream.of(Arguments.of("weird]name,with=brackets", "a[b]{c}", TypeName.get(String.class), "ClassAttribute [name=weird]name,with=brackets, element=a[b]{c}, " + "attributeType=java.lang.String]"), Arguments.of("n\u00e4me\t\n\u00dcn\u00efcode", "Element-ID_123", TypeName.get(String.class), "ClassAttribute [name=n\u00e4me\t\n\u00dcn\u00efcode, " + "element=Element-ID_123, attributeType=java.lang.String]"));
    }

    @Test
    void test_ToString_FollowsDocumentedFormat() {
        final var result = attribute.toString();
        assertThat(result).isEqualTo("ClassAttribute [name=" + ATTRIBUTE_NAME + ", element=" + ELEMENT_ID + ", attributeType=" + sharedClassName + "]");
    }

    @Test
    void test_ToString_ContainsNameAndElementId() {
        final var result = attribute.toString();
        assertThat(result).startsWith("ClassAttribute [name=").contains("name=" + ATTRIBUTE_NAME).contains(", element=" + ELEMENT_ID).contains(", attributeType=" + sharedClassName).endsWith("]");
    }

    @Test
    void test_ToString_ForPrimitiveAttributeType() {
        final var primitiveAttribute = ClassAttribute.builder().withName("active").withElementId("Patient.active").withAttributeType(sharedPrimitiveType).build();
        assertThat(primitiveAttribute.toString()).isEqualTo("ClassAttribute [name=active, element=Patient.active, attributeType=" + sharedPrimitiveType + "]");
    }

    @Test
    void test_ToString_ForParameterizedAttributeType() {
        final ParameterizedTypeName listType = ParameterizedTypeName.get(ClassName.get(List.class), sharedClassName);
        final var parameterizedAttribute = ClassAttribute.builder().withName("telecom").withElementId("Patient.telecom").withAttributeType(listType).build();
        assertThat(parameterizedAttribute.toString()).isEqualTo("ClassAttribute [name=telecom, element=Patient.telecom, attributeType=" + listType + "]");
    }

    @Test
    void test_ToString_IgnoresModelTypes() {
        final var multiTypeAttribute = ClassAttribute.builder().withName(ATTRIBUTE_NAME).withElementId(ELEMENT_ID).withAttributeType(sharedClassName).withModelType(modelType).withModelType(mock(IMappedType.class, "type 2")).build();
        assertThat(multiTypeAttribute.toString()).isEqualTo("ClassAttribute [name=" + ATTRIBUTE_NAME + ", element=" + ELEMENT_ID + ", attributeType=" + sharedClassName + "]");
    }

    @Test
    void test_ToString_ForUnsetOptionalValues() {
        final var emptyAttribute = ClassAttribute.builder().build();
        assertThat(emptyAttribute.toString()).isEqualTo("ClassAttribute [name=null, element=null, attributeType=null]");
    }

    @ParameterizedTest
    @CsvSource({ "'', '', ''", "'name with spaces', 'element id', ''", "'special.chars$1', 'a.b.c', ''" })
    void test_ToString_ForArbitraryNames(final String name, final String elementId, final String ignored) {
        final var customAttribute = ClassAttribute.builder().withName(name).withElementId(elementId).withAttributeType(sharedClassName).build();
        assertThat(customAttribute.toString()).isEqualTo("ClassAttribute [name=" + name + ", element=" + elementId + ", attributeType=" + sharedClassName + "]");
    }

    @Test
    void test_ToString_IsStableAndRepeatable() {
        final var firstCall = attribute.toString();
        final var secondCall = attribute.toString();
        assertThat(secondCall).isEqualTo(firstCall);
    }

    @Test
    void test_ToString_OfDifferentInstancesWithSameState() {
        final var other = ClassAttribute.builder().withName(ATTRIBUTE_NAME).withElementId(ELEMENT_ID).withAttributeType(sharedClassName).build();
        assertThat(other.toString()).isEqualTo(attribute.toString());
    }

    @Test
    void test_ToString_DoesNotExposeInternalCollections() {
        final var repeatingAttribute = ClassAttribute.builder().withName(ATTRIBUTE_NAME).withElementId(ELEMENT_ID).withAttributeType(sharedClassName).withModelType(modelType).withMax(2).build();
        assertThat(repeatingAttribute.toString()).doesNotContain("[").doesNotContain("ImmutableCollection").doesNotContain("mock");
        assertThat(ImmutableList.of(repeatingAttribute)).hasSize(1);
    }

    /**
     * Normal case: all three fields are populated with typical values. {@code toString()} must
     * concatenate them in the documented order using {@code ", "} as delimiter and must render the
     * {@link TypeName} through its own textual representation.
     */
    @ParameterizedTest(name = "[{index}] name={0}, elementId={1}")
    @MethodSource("fullyPopulatedAttributes")
    void testToStringWithAllFieldsPopulated(final String name, final String elementId, final TypeName attributeType, final String expected) {
        // When
        final String result = attributeWith(name, elementId, attributeType).toString();
        // Then
        assertThat(result).isEqualTo(expected);
    }

    /**
     * Sanity check that the instance prepared by {@code @BeforeEach} follows the documented format.
     */
    @Test
    void testToStringOfFixtureProvidedByBeforeEach() {
        assertThat(attribute.toString()).isEqualTo("ClassAttribute [name=" + ATTRIBUTE_NAME + ", element=" + ELEMENT_ID + ", attributeType=" + sharedClassName + "]");
    }

    /**
     * Boundary case: unset fields must be rendered as the literal {@code "null"} (result of plain
     * string concatenation) instead of raising a {@link NullPointerException}. Partial population
     * (single, middle or trailing field being {@code null}) is covered as well.
     */
    @ParameterizedTest(name = "[{index}] name={0}, elementId={1}, type={2}")
    @MethodSource("attributesWithNullFields")
    void testToStringWithNullFields(final String name, final String elementId, final TypeName attributeType, final String expected) {
        // Given / When
        final ClassAttribute candidate = attributeWith(name, elementId, attributeType);
        // Then - no exception, exact format with "null" placeholders
        assertThat(candidate.toString()).isEqualTo(expected);
    }

    /**
     * Boundary case: empty strings produce empty segments between the delimiters (they are *not*
     * replaced by "null") and whitespace is preserved verbatim (no trimming occurs).
     */
    @ParameterizedTest(name = "[{index}] name='{0}', elementId='{1}'")
    @MethodSource("emptyOrBlankValues")
    void testToStringWithEmptyAndBlankValues(final String name, final String elementId, final TypeName attributeType, final String expected) {
        assertThat(attributeWith(name, elementId, attributeType).toString()).isEqualTo(expected);
    }

    /**
     * Complex {@link TypeName}s (parameterized, self referencing, array) are embedded using their
     * complete textual signature - no recursion problems occur for the enclosing class itself.
     */
    @ParameterizedTest(name = "[{index}] name={0}, type={2}")
    @MethodSource("complexTypeNames")
    void testToStringWithComplexTypeNames(final String name, final String elementId, final TypeName attributeType, final String expected) {
        assertThat(attributeWith(name, elementId, attributeType).toString()).isEqualTo(expected);
    }

    /**
     * Structural characters (brackets, commas, '='), unicode letters as well as tab/newline
     * characters are emitted verbatim - {@code toString()} performs no escaping nor normalization.
     */
    @ParameterizedTest(name = "[{index}] name={0}")
    @MethodSource("specialCharactersAndUnicode")
    void testToStringWithSpecialCharactersAndUnicode(final String name, final String elementId, final TypeName attributeType, final String expected) {
        assertThat(attributeWith(name, elementId, attributeType).toString()).isEqualTo(expected);
    }

    /**
     * A very large field value is handled without truncation: the resulting string consists
     * exactly of the fixed format overhead plus the lengths of all field values.
     */
    @Test
    void testToStringDoesNotTruncateVeryLargeFieldValues() {
        // Given
        final String hugeName = "x".repeat(10_000);
        final String elementId = "longElement";
        final TypeName attributeType = TypeName.get(String.class);
        // When
        final String result = attributeWith(hugeName, elementId, attributeType).toString();
        // Then
        assertThat(result).contains(hugeName).startsWith("ClassAttribute [name=").endsWith("]");
        assertThat(result).hasSize(FORMAT_OVERHEAD + hugeName.length() + elementId.length() + attributeType.toString().length());
    }

    /**
     * {@code toString()} is idempotent and must not mutate the instance: repeated invocations
     * return identical strings and all getters still deliver the original values afterwards.
     */
    @Test
    void testToStringIsStableAndSideEffectFree() {
        // Given
        final ClassAttribute stableAttribute = attributeWith("stable", "Stable.element", TypeName.LONG);
        // When
        final String firstCall = stableAttribute.toString();
        final String secondCall = stableAttribute.toString();
        // Then
        assertThat(secondCall).isEqualTo(firstCall).isEqualTo("ClassAttribute [name=stable, element=Stable.element, attributeType=long]");
        assertThat(stableAttribute.getName()).isEqualTo("stable");
        assertThat(stableAttribute.getElementId()).isEqualTo("Stable.element");
        assertThat(stableAttribute.getAttributeType()).isEqualTo(TypeName.LONG);
    }

    /**
     * Two structurally equivalent instances (consistent with {@code @EqualsAndHashCode}) produce
     * the very same textual representation.
     */
    @Test
    void testToStringOfEquivalentInstancesIsIdentical() {
        // Given
        final ClassAttribute instanceA = attributeWith("x", "y", TypeName.INT);
        final ClassAttribute instanceB = attributeWith("x", "y", TypeName.INT);
        // When / Then
        assertThat(instanceA.toString()).isEqualTo(instanceB.toString());
        assertThat(instanceA).isEqualTo(instanceB);
    }

    /**
     * Changing any single field changes the resulting string - proof that every field participates
     * in the output.
     */
    @Test
    void testToStringChangesWhenAnyFieldChanges() {
        // Given
        final ClassAttribute instanceA = attributeWith("x", "y", TypeName.INT);
        final ClassAttribute instanceB = attributeWith("x", "z", TypeName.INT);
        // When
        final String textA = instanceA.toString();
        final String textB = instanceB.toString();
        // Then
        assertThat(textA).isNotEqualTo(textB).isEqualTo("ClassAttribute [name=x, element=y, attributeType=int]");
        assertThat(textB).isEqualTo("ClassAttribute [name=x, element=z, attributeType=int]");
    }

    /**
     * Implicit invocation through string concatenation (typical logging/debug output) yields the
     * expected formatted representation embedded into the surrounding text.
     */
    @Test
    void testToStringUsedInLoggingContext() {
        // Given
        final ClassAttribute loggedAttribute = attributeWith("n", "e", TypeName.CHAR);
        // When
        final String expression = "prefix " + loggedAttribute + " suffix";
        // Then
        assertThat(expression).isEqualTo("prefix ClassAttribute [name=n, element=e, attributeType=char] suffix");
    }

    /**
     * Exception scenario: building the string requires invoking {@code attributeType.toString()}.
     * If that collaborator fails, the failure must bubble up unchanged - there is no defensive
     * try/catch in the implementation.
     */
    @Test
    void testToStringPropagatesRuntimeExceptionThrownByAttributeType() {
        // Given
        final TypeName brokenType = mock(TypeName.class, "broken");
        doThrow(new IllegalStateException("boom")).when(brokenType).toString();
        final ClassAttribute brokenAttribute = attributeWith("broken", "Element.broken", brokenType);
        // When / Then
        assertThatThrownBy(brokenAttribute::toString).isInstanceOf(IllegalStateException.class).hasMessage("boom");
    }

    /**
     * Exception scenario: only a {@code null} <em>reference</em> is rendered as the literal
     * "null"; an exception raised inside a collaborator's {@code toString()} is rethrown instead of
     * being converted into text.
     */
    @Test
    void testToStringPropagatesNullPointerExceptionThrownByAttributeType() {
        // Given
        final TypeName failingType = mock(TypeName.class, "npeSource");
        doThrow(new NullPointerException()).when(failingType).toString();
        final ClassAttribute failingAttribute = attributeWith("npeSource", "Element.npe", failingType);
        // When / Then
        assertThatThrownBy(failingAttribute::toString).isInstanceOf(NullPointerException.class);
    }

    /**
     * Exception scenario: {@link Error}s raised while rendering the attribute type are not masked -
     * {@code toString()} declares/catches no {@link Throwable}.
     */
    @Test
    void testToStringPropagatesErrorThrownByAttributeType() {
        // Given
        final TypeName errorType = mock(TypeName.class, "errSource");
        doThrow(new OutOfMemoryError("simulated")).when(errorType).toString();
        final ClassAttribute errorAttribute = attributeWith("errSource", "Element.err", errorType);
        // When / Then
        assertThatThrownBy(errorAttribute::toString).isInstanceOf(OutOfMemoryError.class).hasMessage("simulated");
    }

    /**
     * Behavioral boundary: a collaborator whose own {@code toString()} returns {@code null} is
     * rendered as the literal "null" by string concatenation instead of failing.
     */
    @Test
    void testToStringRendersNullReturningAttributeTypeAsLiteralNull() {
        // Given
        final TypeName nullRenderer = mock(TypeName.class, "nullRenderer");
        doReturn(null).when(nullRenderer).toString();
        final ClassAttribute nullRendererAttribute = attributeWith("nullRenderer", "Element.nullRenderer", nullRenderer);
        // When
        final String result = nullRendererAttribute.toString();
        // Then
        assertThat(result).isEqualTo("ClassAttribute [name=nullRenderer, element=Element.nullRenderer, attributeType=null]");
    }
}
