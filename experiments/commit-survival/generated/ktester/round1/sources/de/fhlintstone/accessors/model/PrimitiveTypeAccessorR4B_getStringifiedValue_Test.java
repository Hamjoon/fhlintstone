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
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import org.hl7.fhir.r4b.model.Base64BinaryType;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeType;
import org.hl7.fhir.r4b.model.DateTimeType;
import org.hl7.fhir.r4b.model.DateType;
import org.hl7.fhir.r4b.model.DecimalType;
import org.hl7.fhir.r4b.model.IdType;
import org.hl7.fhir.r4b.model.InstantType;
import org.hl7.fhir.r4b.model.Integer64Type;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.MarkdownType;
import org.hl7.fhir.r4b.model.OidType;
import org.hl7.fhir.r4b.model.PositiveIntType;
import org.hl7.fhir.r4b.model.PrimitiveType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.TimeType;
import org.hl7.fhir.r4b.model.UnsignedIntType;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.UrlType;
import org.hl7.fhir.r4b.model.UuidType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class PrimitiveTypeAccessorR4B_getStringifiedValue_Test {

    /**
     * The only external dependency of the class under test.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Accessor under test – re-created for every single test case.
     */
    private PrimitiveTypeAccessorR4B<?> accessorUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // given: a primitive type without any value (used by the "empty value" test)
        this.accessorUnderTest = newAccessor(new StringType());
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessorUnderTest = null;
    }

    /**
     * Creates a fresh accessor around the given (wrapped) primitive type.
     */
    private <T> PrimitiveTypeAccessorR4B<T> newAccessor(final PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4B<>(this.cache, type);
    }

    /**
     * Supplies all primitive types which are currently <em>not</em> handled by
     * {@code getStringifiedValue()} and therefore must lead to an
     * {@link UnsupportedTypeException}.
     */
//     static Stream<arguments> ignoredPlaceholder() {
//         return Stream.of();
//     }

    /**
     * Supplies all primitive types which are currently <em>not</em> handled by
     * {@code getStringifiedValue()} and therefore must lead to an
     * {@link UnsupportedTypeException}.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> unsupportedPrimitiveTypes() {
        return Stream.of(arguments("Base64BinaryType", new Base64BinaryType("dGVzdA==")), arguments("DateType", new DateType(LocalDate.of(2025, 1, 1).toString())), arguments("DateTimeType", new DateTimeType(Instant.parse("2025-01-01T00:00:00Z").toString())), arguments("InstantType", new InstantType(Instant.parse("2025-01-01T00:00:00Z").toString())), arguments("TimeType", new TimeType("12:00:00")));
    }

    @Test
    void test_GetStringifiedValue_EmptyPrimitiveType() throws Exception {
        // given: the accessor created in @BeforeEach wraps a value-less StringType
        // when/then: no StringifiedValue can be built
        assertThat(this.accessorUnderTest.getStringifiedValue()).isEmpty();
    }

    @Test
    void test_GetStringifiedValue_BooleanType() throws Exception {
        final var accessor = newAccessor(new BooleanType(true));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("true");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_CanonicalType() throws Exception {
        final var accessor = newAccessor(new CanonicalType("theCanonical"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CANONICAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theCanonical");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_CodeType() throws Exception {
        final var accessor = newAccessor(new CodeType("theCode"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theCode");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_DecimalType() throws Exception {
        final var accessor = newAccessor(new DecimalType(new BigDecimal("42")));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_IdType() throws Exception {
        final var accessor = newAccessor(new IdType("theId"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.ID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theId");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_MarkdownType() throws Exception {
        final var accessor = newAccessor(new MarkdownType("theMarkdown"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.MARKDOWN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theMarkdown");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_OidType() throws Exception {
        final var accessor = newAccessor(new OidType("theOid"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.OID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theOid");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_PositiveIntType() throws Exception {
        final var accessor = newAccessor(new PositiveIntType(42));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.POSITIVEINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_UnsignedIntType() throws Exception {
        final var accessor = newAccessor(new UnsignedIntType(42));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UNSIGNEDINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_UrlType() throws Exception {
        final var accessor = newAccessor(new UrlType("the://URL"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("the://URL");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_UuidType() throws Exception {
        final var accessor = newAccessor(new UuidType("theUUID"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UUID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theUUID");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_StringType() throws Exception {
        final var accessor = newAccessor(new StringType("theString"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theString");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_Integer64Type() throws Exception {
        final var accessor = newAccessor(new Integer64Type(42L));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER64);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_IntegerType() throws Exception {
        final var accessor = newAccessor(new IntegerType(42));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_UriType() throws Exception {
        final var accessor = newAccessor(new UriType("theURI"));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theURI");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_Base64BinaryType_IsUnsupported() throws Exception {
        final var accessor = newAccessor(new Base64BinaryType("dGVzdA=="));
        assertThrows(UnsupportedTypeException.class, () -> accessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_DateTimeType_IsUnsupported() throws Exception {
        final var accessor = newAccessor(new DateTimeType(Instant.parse("2025-01-01T00:00:00Z").toString()));
        assertThrows(UnsupportedTypeException.class, () -> accessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_DateType_IsUnsupported() throws Exception {
        final var accessor = newAccessor(new DateType(LocalDate.of(2025, 1, 1).toString()));
        assertThrows(UnsupportedTypeException.class, () -> accessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_InstantType_IsUnsupported() throws Exception {
        final var accessor = newAccessor(new InstantType(Instant.parse("2025-01-01T00:00:00Z").toString()));
        assertThrows(UnsupportedTypeException.class, () -> accessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_TimeType_IsUnsupported() throws Exception {
        final var accessor = newAccessor(new TimeType("12:00:00"));
        assertThrows(UnsupportedTypeException.class, () -> accessor.getStringifiedValue());
    }

    @Test
    @DisplayName("A primitive type holding an empty string is treated as 'no value'")
    void test_GetStringifiedValue_EmptyStringValue() throws Exception {
        // given
        final var accessor = newAccessor(new StringType(""));
        // when / then
        assertThat(accessor.getStringifiedValue()).isEmpty();
    }

    @Test
    @DisplayName("A null value of a numeric primitive type is treated as 'no value'")
    void test_GetStringifiedValue_NullNumericValue() throws Exception {
        // given: a DecimalType whose value was never set
        final var accessor = newAccessor(new DecimalType());
        // when / then
        assertThat(accessor.getStringifiedValue()).isEmpty();
    }

    @Test
    @DisplayName("A boolean 'false' is stringified as 'false' and stays a literal")
    void test_GetStringifiedValue_BooleanTypeFalse() throws Exception {
        final var accessor = newAccessor(new BooleanType(false));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("false");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    @DisplayName("The scale of a decimal value is kept in the stringified representation")
    void test_GetStringifiedValue_DecimalTypeKeepsScale() throws Exception {
        final var accessor = newAccessor(new DecimalType(new BigDecimal("42.50")));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(value.getValue()).isEqualTo("42.50");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @ParameterizedTest(name = "IntegerType({0}) is stringified as \"{0}\"")
    @CsvSource({ "0", "42", "-42", "2147483647", "-2147483648" })
    @DisplayName("Integer values – including boundaries and negative numbers – become literals")
    void test_GetStringifiedValue_IntegerType_Boundaries(final int value) throws Exception {
        final var accessor = newAccessor(new IntegerType(value));
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(Integer.toString(value));
            assertThat(stringified.isLiteral()).isTrue();
        });
    }

    @ParameterizedTest(name = "{0} is not supported for string conversion")
    @MethodSource("unsupportedPrimitiveTypes")
    @DisplayName("Every primitive type outside the switch statement raises an UnsupportedTypeException")
    void test_GetStringifiedValue_UnsupportedPrimitiveTypes(final String typeName, final PrimitiveType<?> type) {
        // given
        final var accessor = newAccessor(type);
        // when / then
        final var exception = assertThrows(UnsupportedTypeException.class, () -> accessor.getStringifiedValue());
        assertThat(exception).isNotNull();
    }

    @Test
    @DisplayName("Converting a value does not modify the wrapped primitive type")
    void test_GetStringifiedValue_LeavesWrappedTypeUnchanged() throws Exception {
        // given
        final var stringType = new StringType("theString");
        final var accessor = newAccessor(stringType);
        // when
        accessor.getStringifiedValue();
        // then
        assertThat(stringType.getValue()).isEqualTo("theString");
    }
}