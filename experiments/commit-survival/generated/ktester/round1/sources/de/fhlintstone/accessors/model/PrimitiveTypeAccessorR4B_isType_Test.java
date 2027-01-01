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
 * See the License PrimitiveTypeAccessorR4B_isType_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Base64BinaryType;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeType;
import org.hl7.fhir.r4b.model.DateType;
import org.hl7.fhir.r4b.model.DateTimeType;
import org.hl7.fhir.r4b.model.DecimalType;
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
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.IdType;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PrimitiveTypeAccessorR4B_isType_Test {

    /**
     * Shared fixture: every wrappable primitive datatype mapped to a fresh wrapped value.
     */
    private static Map<PrimitiveDatatype, Supplier<? extends PrimitiveType<?>>> wrappedValues;

    @Mock
    private IAccessorCache cache;

    private PrimitiveTypeAccessorR4B<?> accessor;

    @BeforeAll
    static void setupBeforeAll() {
        final Map<PrimitiveDatatype, Supplier<? extends PrimitiveType<?>>> suppliers = new EnumMap<>(PrimitiveDatatype.class);
        suppliers.put(PrimitiveDatatype.BASE64BINARY, Base64BinaryType::new);
        suppliers.put(PrimitiveDatatype.BOOLEAN, BooleanType::new);
        suppliers.put(PrimitiveDatatype.CANONICAL, CanonicalType::new);
        suppliers.put(PrimitiveDatatype.CODE, CodeType::new);
        suppliers.put(PrimitiveDatatype.DATE, DateType::new);
        suppliers.put(PrimitiveDatatype.DATETIME, DateTimeType::new);
        suppliers.put(PrimitiveDatatype.DECIMAL, DecimalType::new);
        suppliers.put(PrimitiveDatatype.INSTANT, InstantType::new);
        suppliers.put(PrimitiveDatatype.INTEGER64, Integer64Type::new);
        suppliers.put(PrimitiveDatatype.INTEGER, IntegerType::new);
        suppliers.put(PrimitiveDatatype.MARKDOWN, MarkdownType::new);
        suppliers.put(PrimitiveDatatype.OID, OidType::new);
        suppliers.put(PrimitiveDatatype.POSITIVEINT, PositiveIntType::new);
        suppliers.put(PrimitiveDatatype.STRING, StringType::new);
        suppliers.put(PrimitiveDatatype.TIME, TimeType::new);
        suppliers.put(PrimitiveDatatype.UNSIGNEDINT, UnsignedIntType::new);
        suppliers.put(PrimitiveDatatype.URI, UriType::new);
        suppliers.put(PrimitiveDatatype.URL, UrlType::new);
        suppliers.put(PrimitiveDatatype.UUID, UuidType::new);
        wrappedValues = Collections.unmodifiableMap(suppliers);
    }

    @BeforeEach
    void setupBeforeEach() {
        // the mocked IAccessorCache is injected by the Mockito extension
        assertNotNull(this.cache, "the accessor cache mock must be initialised");
        // given: a default accessor wrapping a plain string value
        this.accessor = createAccessor(this.cache, new StringType("default"));
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        wrappedValues = null;
    }

    /**
     * Realistic payload / datatype pairs that must all be recognised (positive matrix).
     */
    static Stream<Arguments> realisticWrappableValues() {
        return Stream.of(Arguments.of(new Base64BinaryType(), PrimitiveDatatype.BASE64BINARY), Arguments.of(new BooleanType(true), PrimitiveDatatype.BOOLEAN), Arguments.of(new CanonicalType("http://example.com/fhir/StructureDefinition/patient"), PrimitiveDatatype.CANONICAL), Arguments.of(new CodeType("active"), PrimitiveDatatype.CODE), Arguments.of(new DateType(), PrimitiveDatatype.DATE), Arguments.of(new DateTimeType(), PrimitiveDatatype.DATETIME), Arguments.of(new DecimalType(), PrimitiveDatatype.DECIMAL), Arguments.of(new InstantType(), PrimitiveDatatype.INSTANT), Arguments.of(new Integer64Type(9007199254740991L), PrimitiveDatatype.INTEGER64), Arguments.of(new IntegerType(42), PrimitiveDatatype.INTEGER), Arguments.of(new MarkdownType("**bold**"), PrimitiveDatatype.MARKDOWN), Arguments.of(new OidType("1.2.276.0.76.11.701"), PrimitiveDatatype.OID), Arguments.of(new PositiveIntType(7), PrimitiveDatatype.POSITIVEINT), Arguments.of(new StringType("hello world"), PrimitiveDatatype.STRING), Arguments.of(new TimeType(), PrimitiveDatatype.TIME), Arguments.of(new UnsignedIntType(5), PrimitiveDatatype.UNSIGNEDINT), Arguments.of(new UriType("http://example.com/fhir/Patient/1"), PrimitiveDatatype.URI), Arguments.of(new UrlType("https://example.com/index.html"), PrimitiveDatatype.URL), Arguments.of(new UuidType("9a1c4d5e-6f70-8192-a3b4-c5d6e7f80912"), PrimitiveDatatype.UUID));
    }

    /**
     * Payload / datatype pairs that must all be rejected (negative matrix, false path of every
     * remaining switch branch).
     */
    static Stream<Arguments> mismatchingPayloadAndDatatypePairs() {
        return Stream.of(Arguments.of(new StringType("true"), PrimitiveDatatype.BOOLEAN), Arguments.of(new BooleanType(false), PrimitiveDatatype.STRING), Arguments.of(new IntegerType(11), PrimitiveDatatype.DECIMAL), Arguments.of(new DecimalType(), PrimitiveDatatype.INTEGER), Arguments.of(new DateType(), PrimitiveDatatype.DATETIME), Arguments.of(new Base64BinaryType(), PrimitiveDatatype.STRING), Arguments.of(new MarkdownType("# title"), PrimitiveDatatype.CODE), Arguments.of(new StringType("ZGlkOnhzYmE6MTIz"), PrimitiveDatatype.BASE64BINARY), Arguments.of(new UriType("http://example.com/fhir/StructureDefinition/patient"), PrimitiveDatatype.CANONICAL), Arguments.of(new StringType("active"), PrimitiveDatatype.CODE), Arguments.of(new StringType("2024-01-31"), PrimitiveDatatype.DATE), Arguments.of(new StringType("2024-01-31T12:00:00Z"), PrimitiveDatatype.DATETIME), Arguments.of(new Integer64Type(123L), PrimitiveDatatype.DECIMAL), Arguments.of(new StringType("patient-123"), PrimitiveDatatype.ID), Arguments.of(new StringType("2024-01-31T12:00:00Z"), PrimitiveDatatype.INSTANT), Arguments.of(new StringType("**bold**"), PrimitiveDatatype.MARKDOWN), Arguments.of(new StringType("1.2.276.0.76.11.701"), PrimitiveDatatype.OID), Arguments.of(new IntegerType(7), PrimitiveDatatype.POSITIVEINT), Arguments.of(new UriType("http://example.com/fhir/Patient/1"), PrimitiveDatatype.STRING), Arguments.of(new StringType("12:30:00"), PrimitiveDatatype.TIME), Arguments.of(new IntegerType(5), PrimitiveDatatype.UNSIGNEDINT), Arguments.of(new StringType("http://example.com/fhir/Patient/1"), PrimitiveDatatype.URI), Arguments.of(new UriType("http://example.com/fhir/Patient/1"), PrimitiveDatatype.URL), Arguments.of(new StringType("9a1c4d5e-6f70-8192-a3b4-c5d6e7f80912"), PrimitiveDatatype.UUID), Arguments.of(new IntegerType(1), PrimitiveDatatype.BOOLEAN));
    }

    /**
     * Payload / datatype pairs documenting the polymorphic semantics of the {@code instanceof} based
     * check: a payload that is a subtype of the requested type satisfies the check.
     */
    static Stream<Arguments> subtypePayloads() {
        return Stream.of(// UrlType extends UriType
        Arguments.of(new UrlType("https://example.com/index.html"), PrimitiveDatatype.URI), // ... and the exact declared type still matches
        Arguments.of(new UrlType("https://example.com/index.html"), PrimitiveDatatype.URL), // CodeType extends UriType
        Arguments.of(new CodeType("active"), PrimitiveDatatype.URI), // CanonicalType extends UriType
        Arguments.of(new CanonicalType("http://example.com/fhir/StructureDefinition/patient"), PrimitiveDatatype.URI), // OidType extends UriType
        Arguments.of(new OidType("1.2.276.0.76.11.701"), PrimitiveDatatype.URI), // UuidType extends OidType
        Arguments.of(new UuidType("9a1c4d5e-6f70-8192-a3b4-c5d6e7f80912"), PrimitiveDatatype.OID), // MarkdownType extends StringType
        Arguments.of(new MarkdownType("**bold**"), PrimitiveDatatype.STRING), // PositiveIntType extends UnsignedIntType
        Arguments.of(new PositiveIntType(7), PrimitiveDatatype.UNSIGNEDINT));
    }

    /**
     * Best effort reflective injection of an arbitrary object into the {@code primitiveType} field of
     * the given accessor (searched along the whole class hierarchy).
     *
     * @param accessor the accessor whose wrapped value field shall be overwritten
     * @param value    the value to inject
     * @return {@code true} if the injection succeeded, {@code false} otherwise (e.g. the field is
     *         declared with a type that cannot hold the given value)
     */
    private static boolean trySetPrimitiveType(final Object accessor, final Object value) {
        Class<?> type = accessor.getClass();
        while (type != null) {
            try {
                final Field field = type.getDeclaredField("primitiveType");
                field.setAccessible(true);
                field.set(accessor, value);
                return true;
            } catch (final NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (final IllegalAccessException | IllegalArgumentException e) {
                return false;
            }
        }
        return false;
    }

    @Test
    void test_IsType_Base64BinaryType() {
        final var subject = createAccessor(this.cache, new Base64BinaryType());
        assertThat(subject.isType(PrimitiveDatatype.BASE64BINARY)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_BooleanType() {
        final var subject = createAccessor(this.cache, new BooleanType(true));
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.INTEGER)).isFalse();
    }

    @Test
    void test_IsType_CanonicalType() {
        final var subject = createAccessor(this.cache, new CanonicalType("theCanonical"));
        assertThat(subject.isType(PrimitiveDatatype.CANONICAL)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_CodeType() {
        final var subject = createAccessor(this.cache, new CodeType("theCode"));
        assertThat(subject.isType(PrimitiveDatatype.CODE)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_DateType() {
        final var subject = createAccessor(this.cache, new DateType());
        assertThat(subject.isType(PrimitiveDatatype.DATE)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_DateTimeType() {
        final var subject = createAccessor(this.cache, new DateTimeType());
        assertThat(subject.isType(PrimitiveDatatype.DATETIME)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_DecimalType() {
        final var subject = createAccessor(this.cache, new DecimalType());
        assertThat(subject.isType(PrimitiveDatatype.DECIMAL)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_InstantType() {
        final var subject = createAccessor(this.cache, new InstantType());
        assertThat(subject.isType(PrimitiveDatatype.INSTANT)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_Integer64Type() {
        final var subject = createAccessor(this.cache, new Integer64Type(42L));
        assertThat(subject.isType(PrimitiveDatatype.INTEGER64)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_IntegerType() {
        final var subject = createAccessor(this.cache, new IntegerType(42));
        assertThat(subject.isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_MarkdownType() {
        final var subject = createAccessor(this.cache, new MarkdownType("theMarkdown"));
        assertThat(subject.isType(PrimitiveDatatype.MARKDOWN)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.INTEGER)).isFalse();
    }

    @Test
    void test_IsType_OidType() {
        final var subject = createAccessor(this.cache, new OidType("theOID"));
        assertThat(subject.isType(PrimitiveDatatype.OID)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_PositiveIntType() {
        final var subject = createAccessor(this.cache, new PositiveIntType(42));
        assertThat(subject.isType(PrimitiveDatatype.POSITIVEINT)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_StringType() {
        final var subject = createAccessor(this.cache, new StringType("theString"));
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.INTEGER)).isFalse();
    }

    @Test
    void test_IsType_TimeType() {
        final var subject = createAccessor(this.cache, new TimeType());
        assertThat(subject.isType(PrimitiveDatatype.TIME)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_UnsignedIntType() {
        final var subject = createAccessor(this.cache, new UnsignedIntType(42));
        assertThat(subject.isType(PrimitiveDatatype.UNSIGNEDINT)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_UriType() {
        final var subject = createAccessor(this.cache, new UriType("theURI"));
        assertThat(subject.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_UrlType() {
        final var subject = createAccessor(this.cache, new UrlType("the://URL"));
        assertThat(subject.isType(PrimitiveDatatype.URL)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_UuidType() {
        final var subject = createAccessor(this.cache, new UuidType("theUUID"));
        assertThat(subject.isType(PrimitiveDatatype.UUID)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_IdType_NeverMatchesAPrimitiveWrapper() {
        // IdType is not a PrimitiveType, hence it can never be the wrapped value
        assertThat(this.accessor.isType(PrimitiveDatatype.ID)).isFalse();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = PrimitiveDatatype.class, mode = Mode.EXCLUDE, names = { "ID" })
    void test_IsType_WrappedValueMatchesItsOwnDatatype(final PrimitiveDatatype checkType) {
        // given
        final var supplier = wrappedValues.get(checkType);
        assertNotNull(supplier, "no wrapped value registered PrimitiveTypeAccessorR4B_isType_Test" + checkType);
        final var subject = createAccessor(this.cache, supplier.get());
        // when / then
        assertThat(subject.isType(checkType)).isTrue();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = PrimitiveDatatype.class, mode = Mode.EXCLUDE, names = { "STRING", "MARKDOWN" })
    void test_IsType_StringTypeRejectsOtherDatatypes(final PrimitiveDatatype checkType) {
        final var subject = createAccessor(this.cache, new StringType("theString"));
        assertThat(subject.isType(checkType)).isFalse();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = PrimitiveDatatype.class, mode = Mode.EXCLUDE, names = { "URI", "CANONICAL", "URL", "OID" })
    void test_IsType_UriTypeRejectsOtherDatatypes(final PrimitiveDatatype checkType) {
        final var subject = createAccessor(this.cache, new UriType("theURI"));
        assertThat(subject.isType(checkType)).isFalse();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = PrimitiveDatatype.class, mode = Mode.EXCLUDE, names = { "UNSIGNEDINT", "POSITIVEINT" })
    void test_IsType_UnsignedIntTypeRejectsOtherDatatypes(final PrimitiveDatatype checkType) {
        final var subject = createAccessor(this.cache, new UnsignedIntType(42));
        assertThat(subject.isType(checkType)).isFalse();
    }

    @SuppressWarnings("rawtypes")
    private static PrimitiveTypeAccessorR4B createAccessor(final IAccessorCache cache, final PrimitiveType<?> wrappedValue) {
        return new PrimitiveTypeAccessorR4B(cache, wrappedValue);
    }

    @ParameterizedTest(name = "[{index}] {0} must be reported as {1}")
    @MethodSource("realisticWrappableValues")
    void test_IsType_PositiveMatchWithRealisticValues(final PrimitiveType<?> payload, final PrimitiveDatatype checkType) {
        // given: an accessor holding a realistically valued primitive type
        final var subject = createAccessor(this.cache, payload);
        // when / then: the matching switch branch must return true
        assertThat(subject.isType(checkType)).isTrue();
    }

    @ParameterizedTest(name = "[{index}] {0} must not be reported as {1}")
    @MethodSource("mismatchingPayloadAndDatatypePairs")
    void test_IsType_NegativeResultForMismatchedDatatypes(final PrimitiveType<?> payload, final PrimitiveDatatype checkType) {
        // given
        final var subject = createAccessor(this.cache, payload);
        // when / then: the instanceof comparison of the corresponding switch branch fails
        assertThat(subject.isType(checkType)).isFalse();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(PrimitiveDatatype.class)
    void test_IsType_NullPayloadReturnsFalseForEveryDatatype(final PrimitiveDatatype checkType) {
        // given: an accessor without any wrapped primitive type
        final var subject = createAccessor(this.cache, null);
        // when / then: no exception, every branch evaluates to false
        assertThatCode(() -> subject.isType(checkType)).doesNotThrowAnyException();
        assertThat(subject.isType(checkType)).isFalse();
    }

    @Test
    void test_IsType_NullPayloadReturnsFalseForFirstAndLastSwitchLabel() {
        // given
        final var subject = createAccessor(this.cache, null);
        // when / then: first label (BASE64BINARY) and last label (UUID) plus the STRING branch
        assertThat(subject.isType(PrimitiveDatatype.BASE64BINARY)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.UUID)).isFalse();
    }

    @Test
    void test_IsType_NullCheckTypeThrowsNullPointerException() {
        // given
        final var subject = createAccessor(this.cache, new StringType("any"));
        // when / then: the enum switch dereferences its argument, so no boolean result is produced
        assertThatThrownBy(() -> subject.isType(null)).isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(PrimitiveDatatype.class)
    void test_IsType_NoSupportedDatatypeTriggersTheDefaultBranch(final PrimitiveDatatype checkType) {
        // The default branch throws an IllegalArgumentException for anything that is not one of the
        // handled constants. Since PrimitiveDatatype declares exactly those constants, no existing
        // value may trigger it - the method must never fail fast for a supported datatype.
        final var subject = createAccessor(this.cache, new StringType("any"));
        assertThatCode(() -> subject.isType(checkType)).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "[{index}] {0} satisfies the supertype check {1}")
    @MethodSource("subtypePayloads")
    void test_IsType_SubtypePayloadSatisfiesSupertypeCheck(final PrimitiveType<?> payload, final PrimitiveDatatype checkType) {
        // given
        final var subject = createAccessor(this.cache, payload);
        // when / then: instanceof is class hierarchy based, therefore subtypes match supertypes
        assertThat(subject.isType(checkType)).isTrue();
    }

    @Test
    void test_IsType_IdTypePayloadIsRecognisedWhenTheFieldCanHoldIt() {
        // IdType is not a PrimitiveType in the HAPI R4B model, therefore it normally cannot be
        // wrapped by the accessor. If the underlying field is able to hold arbitrary objects, the
        // ID branch must still recognise the payload.
        final var subject = createAccessor(this.cache, new StringType("placeholder"));
        assumeTrue(trySetPrimitiveType(subject, new IdType("patient-123")), "the wrapped value field of the accessor cannot hold an IdType instance");
        assertThat(subject.isType(PrimitiveDatatype.ID)).isTrue();
    }

    @Test
    void test_IsType_EmptyStringPayloadIsStillClassifiedByItsRuntimeType() {
        // given: an empty string value must not influence the type check
        final var subject = createAccessor(this.cache, new StringType(""));
        // when / then
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.INTEGER)).isFalse();
    }

    @Test
    void test_IsType_StringTypeWithoutValueIsStillClassifiedAsString() {
        // given: a StringType instance whose internal value is null
        final var subject = createAccessor(this.cache, new StringType());
        // when / then: no NullPointerException may be raised
        assertThatCode(() -> subject.isType(PrimitiveDatatype.STRING)).doesNotThrowAnyException();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    @Test
    void test_IsType_IntegerTypeWithoutValueIsStillClassifiedAsInteger() {
        // given: an IntegerType instance without a value
        final var subject = createAccessor(this.cache, new IntegerType());
        // when / then: the check is class based and value independent
        assertThat(subject.isType(PrimitiveDatatype.INTEGER)).isTrue();
    }

    @Test
    void test_IsType_PayloadWithIdMetadataIsStillClassifiedByItsRuntimeType() {
        // given
        final StringType payload = new StringType("abc");
        payload.setId("str-1");
        final var subject = createAccessor(this.cache, payload);
        // when / then: having an id does not turn the payload into an IdType
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.ID)).isFalse();
    }

    @Test
    void test_IsType_PayloadWithExtensionIsStillClassifiedByItsRuntimeType() {
        // given
        final StringType payload = new StringType("abc");
        payload.addExtension(new Extension("http://example.com/fhir/StructureDefinition/ext", new StringType("v")));
        final var subject = createAccessor(this.cache, payload);
        // when / then: attached extensions are ignored by the type check
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    @Test
    void test_IsType_RepeatedInvocationIsIdempotent() {
        // given
        final var subject = createAccessor(this.cache, new StringType("hello"));
        // when / then: repeated invocations always deliver the same result
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    @Test
    void test_IsType_InterleavedInvocationsDoNotCacheResults() {
        // given
        final var subject = createAccessor(this.cache, new StringType("hello"));
        // when / then: no result caching or overwriting between the calls
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(subject.isType(PrimitiveDatatype.INTEGER)).isFalse();
        assertThat(subject.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    @Test
    void test_IsType_ResultOnlyDependsOnTheQueriedAccessor() {
        // given: two independent accessors
        final var stringAccessor = createAccessor(this.cache, new StringType("hello"));
        final var integerAccessor = createAccessor(this.cache, new IntegerType(42));
        // when / then: no shared / static state influences the outcome
        assertThat(stringAccessor.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(integerAccessor.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_ConcurrentInvocationsOnASharedAccessor() throws Exception {
        // given: one accessor shared by several threads
        final var subject = createAccessor(this.cache, new StringType("hello"));
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final List<Future<Boolean>> futures = new ArrayList<>();
        try {
            // when: the immutable primitiveType field is read concurrently
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> subject.isType(PrimitiveDatatype.STRING) && !subject.isType(PrimitiveDatatype.INTEGER) && !subject.isType(PrimitiveDatatype.DATE)));
            }
            // then: every thread receives the deterministic result
            for (final Future<Boolean> future : futures) {
                assertThat(future.get(10, TimeUnit.SECONDS)).isTrue();
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
