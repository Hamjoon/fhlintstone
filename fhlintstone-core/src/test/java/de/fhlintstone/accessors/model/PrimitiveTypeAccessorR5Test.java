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

import de.fhlintstone.accessors.IAccessorCache;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.DateType;
import org.hl7.fhir.r5.model.DecimalType;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.IdType;
import org.hl7.fhir.r5.model.InstantType;
import org.hl7.fhir.r5.model.Integer64Type;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.MarkdownType;
import org.hl7.fhir.r5.model.OidType;
import org.hl7.fhir.r5.model.PositiveIntType;
import org.hl7.fhir.r5.model.PrimitiveType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.TimeType;
import org.hl7.fhir.r5.model.UnsignedIntType;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.UrlType;
import org.hl7.fhir.r5.model.UuidType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class PrimitiveTypeAccessorR5Test {

    MockitoSession mockito;

    @Mock
    IAccessorCache cache;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(PrimitiveTypeAccessorR5.class)
                .withRedefinedSuperclass()
                .withRedefinedSubclass(UriTypeAccessorR5.class)
                .withPrefabValues(Element.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(DataType.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(PrimitiveType.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"BASE64BINARY"})
    void test_IsType_Base64BinaryType(PrimitiveDatatype checkType) {
        final var wrappedValue = new Base64BinaryType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.BASE64BINARY)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"BOOLEAN"})
    void test_IsType_BooleanType(PrimitiveDatatype checkType) {
        final var wrappedValue = new BooleanType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"CANONICAL", "URI"})
    void test_IsType_CanonicalType(PrimitiveDatatype checkType) {
        final var wrappedValue = new CanonicalType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.CANONICAL)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"CODE", "STRING"})
    void test_IsType_CodeType(PrimitiveDatatype checkType) {
        final var wrappedValue = new CodeType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.CODE)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"DATE"})
    void test_IsType_DateType(PrimitiveDatatype checkType) {
        final var wrappedValue = new DateType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.DATE)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"DATETIME"})
    void test_IsType_DateTimeType(PrimitiveDatatype checkType) {
        final var wrappedValue = new DateTimeType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.DATETIME)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"DECIMAL"})
    void test_IsType_DecimalType(PrimitiveDatatype checkType) {
        final var wrappedValue = new DecimalType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.DECIMAL)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"ID", "URI"})
    void test_IsType_IdType(PrimitiveDatatype checkType) {
        final var wrappedValue = new IdType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.ID)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"INSTANT"})
    void test_IsType_InstantType(PrimitiveDatatype checkType) {
        final var wrappedValue = new InstantType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.INSTANT)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"INTEGER"})
    void test_IsType_IntegerType(PrimitiveDatatype checkType) {
        final var wrappedValue = new IntegerType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"INTEGER64"})
    void test_IsType_Integer64Type(PrimitiveDatatype checkType) {
        final var wrappedValue = new Integer64Type();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER64)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"MARKDOWN", "STRING"})
    void test_IsType_MarkdownType(PrimitiveDatatype checkType) {
        final var wrappedValue = new MarkdownType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.MARKDOWN)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"OID", "URI"})
    void test_IsType_OidType(PrimitiveDatatype checkType) {
        final var wrappedValue = new OidType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.OID)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"POSITIVEINT", "INTEGER"})
    void test_IsType_PositiveIntType(PrimitiveDatatype checkType) {
        final var wrappedValue = new PositiveIntType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.POSITIVEINT)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"STRING"})
    void test_IsType_StringType(PrimitiveDatatype checkType) {
        final var wrappedValue = new StringType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"TIME"})
    void test_IsType_TimeType(PrimitiveDatatype checkType) {
        final var wrappedValue = new TimeType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.TIME)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"UNSIGNEDINT", "INTEGER"})
    void test_IsType_UnsignedIntType(PrimitiveDatatype checkType) {
        final var wrappedValue = new UnsignedIntType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.UNSIGNEDINT)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"URI"})
    void test_IsType_UriType(PrimitiveDatatype checkType) {
        final var wrappedValue = new UriType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"URL", "URI"})
    void test_IsType_UrlType(PrimitiveDatatype checkType) {
        final var wrappedValue = new UrlType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.URL)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(
            value = PrimitiveDatatype.class,
            mode = Mode.EXCLUDE,
            names = {"UUID", "URI"})
    void test_IsType_UuidType(PrimitiveDatatype checkType) {
        final var wrappedValue = new UuidType();
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.isType(PrimitiveDatatype.UUID)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(accessor.isType(checkType)).isFalse();
    }

    @Test
    void test_StringifiedValue_BooleanType() {
        final var wrappedValue = new BooleanType(true);
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("true");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_StringifiedValue_CanonicalType() {
        final var wrappedValue = new CanonicalType("theValue");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CANONICAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theValue");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_CodeType() {
        final var wrappedValue = new CodeType("theCode");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theCode");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_DecimalType() {
        final var wrappedValue = new DecimalType(123.456);
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("123.456");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_StringifiedValue_IdType() {
        final var wrappedValue = new IdType("theId");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.ID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theId");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_IntegerType() {
        final var wrappedValue = new IntegerType(42);
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_StringifiedValue_MarkdownType() {
        final var wrappedValue = new MarkdownType("theText");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.MARKDOWN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theText");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_OidType() {
        final var wrappedValue = new OidType("theId");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.OID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theId");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_PositiveIntType() {
        final var wrappedValue = new PositiveIntType(42);
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.POSITIVEINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_StringifiedValue_StringType() {
        final var wrappedValue = new StringType("theString");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theString");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_UnsignedIntType() {
        final var wrappedValue = new UnsignedIntType(42);
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UNSIGNEDINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_StringifiedValue_UriType() {
        final var wrappedValue = new UriType("theURI");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theURI");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_UrlType() {
        final var wrappedValue = new UrlType("the://URL");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("the://URL");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_StringifiedValue_UuidType() {
        final var wrappedValue = new UuidType("theUUID");
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        assertThat(accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UUID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theUUID");
            assertThat(value.isLiteral()).isFalse();
        });
    }
}
