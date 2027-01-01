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
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import static org.assertj.core.api.Assertions.assertThatCode;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import com.palantir.javapoet.ParameterizedTypeName;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_determinePrimitiveType_Test {

    /**
     * Mock of the external dependency (context provider) used by the target class.
     */
    @Mock
    IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private FrameworkTypeLocatorR4 locator;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the type locator is instantiated with its only dependency (mocked context provider)
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test; mocks are handled by the JUnit extension.
        this.locator = null;
    }

    /**
     * Data for the group "numeric and boolean primitives": every integral/boolean FHIR primitive is
     * mapped onto the according Java primitive {@code TypeName}. The already converted target type
     * {@code java.math.BigDecimal} acts as a boundary case and must NOT be matched.
     */
    static Stream<Arguments> numericAndBooleanPrimitiveMappings() {
        return Stream.of(Arguments.of("BooleanType -> boolean", ClassName.get(BooleanType.class), Optional.of(TypeName.BOOLEAN)), Arguments.of("IntegerType -> int", ClassName.get(IntegerType.class), Optional.of(TypeName.INT)), Arguments.of("dstu2 PositiveIntType -> int (cross-version mapping)", ClassName.get(PositiveIntType.class), Optional.of(TypeName.INT)), Arguments.of("UnsignedIntType -> int", ClassName.get(UnsignedIntType.class), Optional.of(TypeName.INT)), Arguments.of("java.math.BigDecimal is not a FHIR source type -> empty", ClassName.get(BigDecimal.class), Optional.empty()));
    }

    /**
     * Data for the group "string based primitives": all textual FHIR primitives collapse to
     * {@code java.lang.String}. Note that {@code TimeType} belongs to this group although it is a
     * temporal type - it is represented as a String, not as a {@code java.util.Date}.
     */
    static Stream<Arguments> stringBasedPrimitiveMappings() {
        return Stream.of(Arguments.of("StringType", ClassName.get(StringType.class)), Arguments.of("CodeType", ClassName.get(CodeType.class)), Arguments.of("CanonicalType", ClassName.get(CanonicalType.class)), Arguments.of("MarkdownType", ClassName.get(MarkdownType.class)), Arguments.of("IdType", ClassName.get(IdType.class)), Arguments.of("UriType", ClassName.get(UriType.class)), Arguments.of("OidType", ClassName.get(OidType.class)), Arguments.of("UuidType", ClassName.get(UuidType.class)), Arguments.of("TimeType (String, not Date)", ClassName.get(TimeType.class)));
    }

    /**
     * Data for the group "date and decimal primitives": temporal types map to {@code java.util.Date}
     * while {@code DecimalType} maps to {@code java.math.BigDecimal}.
     */
    static Stream<Arguments> dateAndDecimalPrimitiveMappings() {
        return Stream.of(Arguments.of("DateType -> java.util.Date", ClassName.get(DateType.class), Optional.of(ClassName.get(Date.class))), Arguments.of("DateTimeType -> java.util.Date", ClassName.get(DateTimeType.class), Optional.of(ClassName.get(Date.class))), Arguments.of("InstantType -> java.util.Date", ClassName.get(InstantType.class), Optional.of(ClassName.get(Date.class))), Arguments.of("DecimalType -> java.math.BigDecimal", ClassName.get(DecimalType.class), Optional.of(ClassName.get(BigDecimal.class))));
    }

    /**
     * Data for the group "unmapped and invalid input": complex datatypes, arbitrary user defined
     * types, parameterized types and even {@code null} must fall through the lookup table and yield
     * an empty {@code Optional} without raising an exception.
     */
    static Stream<Arguments> unmappedTypeNames() {
        return Stream.of(Arguments.of("complex FHIR type Identifier", ClassName.get(Identifier.class)), Arguments.of("complex FHIR datatype Quantity", ClassName.get(Quantity.class)), Arguments.of("arbitrary user defined type", ClassName.get("com.example", "CustomType")), Arguments.of("parameterized type Bundle.Bundle<Entry>", ParameterizedTypeName.get(ClassName.get(Bundle.class), ClassName.get(Bundle.BundleEntryComponent.class))), Arguments.of("null input (reference comparisons only)", null));
    }

    @Test
    void test_DeterminePrimitiveType_Base64BinaryType_ReturnsByteArray() {
        // GIVEN: the very first branch of the lookup chain
        final TypeName frameworkType = ClassName.get(Base64BinaryType.class);
        // WHEN
        final Optional<TypeName> result = this.locator.determinePrimitiveType(frameworkType);
        // THEN: an present Optional wrapping ArrayTypeName.of(Types.BYTE), i.e. 'byte[]'
        assertTrue(result.isPresent(), "the Optional must be present for Base64BinaryType");
        assertEquals(ArrayTypeName.of(TypeName.BYTE), result.get());
        assertThat(result).contains(ArrayTypeName.of(TypeName.BYTE));
    }

    @Test
    void test_DeterminePrimitiveType_BooleanType_ReturnsBoolean() {
        // GIVEN
        final TypeName frameworkType = ClassName.get(BooleanType.class);
        // WHEN
        final Optional<TypeName> result = this.locator.determinePrimitiveType(frameworkType);
        // THEN
        assertThat(result).contains(TypeName.BOOLEAN);
    }

    @Test
    void test_DeterminePrimitiveType_StringBasedTypes_ReturnString() {
        // GIVEN / WHEN / THEN
        assertThat(this.locator.determinePrimitiveType(ClassName.get(CanonicalType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(CodeType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(IdType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(MarkdownType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(OidType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(StringType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(TimeType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(UriType.class))).contains(ClassName.get(String.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(UuidType.class))).contains(ClassName.get(String.class));
    }

    @Test
    void test_DeterminePrimitiveType_DateLikeTypes_ReturnDate() {
        // GIVEN / WHEN / THEN
        assertThat(this.locator.determinePrimitiveType(ClassName.get(DateTimeType.class))).contains(ClassName.get(Date.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(DateType.class))).contains(ClassName.get(Date.class));
        assertThat(this.locator.determinePrimitiveType(ClassName.get(InstantType.class))).contains(ClassName.get(Date.class));
    }

    @Test
    void test_DeterminePrimitiveType_IntegralTypes_ReturnInt() {
        // GIVEN / WHEN / THEN
        assertThat(this.locator.determinePrimitiveType(ClassName.get(IntegerType.class))).contains(TypeName.INT);
        assertThat(this.locator.determinePrimitiveType(ClassName.get(PositiveIntType.class))).contains(TypeName.INT);
        assertThat(this.locator.determinePrimitiveType(ClassName.get(UnsignedIntType.class))).contains(TypeName.INT);
    }

    @Test
    void test_DeterminePrimitiveType_DecimalType_ReturnsBigDecimal() {
        // GIVEN
        final TypeName frameworkType = ClassName.get(DecimalType.class);
        // WHEN
        final Optional<TypeName> result = this.locator.determinePrimitiveType(frameworkType);
        // THEN
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(BigDecimal.class), result.get());
    }

    @Test
    void test_DeterminePrimitiveType_NonPrimitiveType_ReturnsEmptyOptional() {
        // GIVEN
        final TypeName frameworkType = ClassName.get(Patient.class);
        // WHEN
        final Optional<TypeName> result = this.locator.determinePrimitiveType(frameworkType);
        // THEN
        assertFalse(result.isPresent());
        assertThat(result).isEqualTo(Optional.empty());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4_determinePrimitiveType_Test#" + "numericAndBooleanPrimitiveMappings")
    @DisplayName("Group 2: numeric and boolean primitives map to Java primitives (BigDecimal boundary -> empty)")
    void test_DeterminePrimitiveType_NumericAndBooleanPrimitives(final String scenario, final TypeName frameworkType, final Optional<TypeName> expected) {
        // GIVEN: a TypeName representing a numeric/boolean FHIR primitive (or the boundary case)
        // WHEN
        final Optional<TypeName> result = this.locator.determinePrimitiveType(frameworkType);
        // THEN: the expected mapping (present Optional with primitive TypeName, or empty)
        assertThat(result).as("mapping for '%s'", scenario).isEqualTo(expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4_determinePrimitiveType_Test#" + "dateAndDecimalPrimitiveMappings")
    @DisplayName("Group 4: date/time primitives map to java.util.Date, DecimalType to BigDecimal")
    void test_DeterminePrimitiveType_DateAndDecimalTypes(final String scenario, final TypeName frameworkType, final Optional<TypeName> expected) {
        // GIVEN: a temporal or decimal FHIR primitive type
        // WHEN
        final Optional<TypeName> result = this.locator.determinePrimitiveType(frameworkType);
        // THEN: java.util.Date for temporal types, java.math.BigDecimal for DecimalType
        assertThat(result).as("mapping for '%s'", scenario).isEqualTo(expected);
    }

    @ParameterizedTest(name = "[{index}] {0} -> Optional.empty()")
    @MethodSource("de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4_determinePrimitiveType_Test#" + "unmappedTypeNames")
    @DisplayName("Group 5: unmapped, generic and null inputs yield an empty Optional without exceptions")
    void test_DeterminePrimitiveType_UnmappedOrInvalidInput_ReturnsEmptyOptional(final String scenario, final TypeName frameworkType) {
        // GIVEN: a TypeName that is part of the fallback 'else' branch (possibly null)
        // WHEN / THEN: no exception is thrown and the result is an empty Optional
        assertThatCode(() -> this.locator.determinePrimitiveType(frameworkType)).as("'%s' must not cause an exception", scenario).doesNotThrowAnyException();
        final Optional<TypeName> result = this.locator.determinePrimitiveType(frameworkType);
        assertFalse(result.isPresent(), String.format("the Optional must be empty for '%s'", scenario));
        assertThat(result).as("mapping for '%s'", scenario).isEqualTo(Optional.empty());
    }

    @Test
    @DisplayName("Group 6: the lookup is stateless/idempotent and returns canonical TypeNames")
    void test_DeterminePrimitiveType_IsConsistentAndPure() {
        // CASE 1: two consecutive invocations with the same argument return equal results and the
        //         method does not modify any internal state
        final TypeName booleanType = ClassName.get(BooleanType.class);
        final Optional<TypeName> firstCall = this.locator.determinePrimitiveType(booleanType);
        final Optional<TypeName> secondCall = this.locator.determinePrimitiveType(booleanType);
        assertThat(firstCall).contains(TypeName.BOOLEAN);
        assertThat(secondCall).isEqualTo(firstCall);
        // subsequent lookups of other types are unaffected => no hidden state changes
        assertThat(this.locator.determinePrimitiveType(ClassName.get(IntegerType.class))).contains(TypeName.INT);
        // CASE 2: the returned TypeName for StringType is the canonical java.lang.String ClassName
        final Optional<TypeName> stringMapping = this.locator.determinePrimitiveType(ClassName.get(StringType.class));
        assertThat(stringMapping).isPresent();
        assertEquals(ClassName.get(String.class), stringMapping.get());
        assertThat(stringMapping.get()).isEqualTo(ClassName.get(String.class));
        // Purity: the focal method is a pure lookup and never touches its dependencies
        org.mockito.Mockito.verifyNoInteractions(this.contextProvider);
    }
}
