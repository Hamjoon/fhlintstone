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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class PrimitiveTypeAccessorR4_isType_Test {

    /**
     * Mocked collaborator of the class under test - never used by {@code isType(..)}.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Accessor wrapping a {@link StringType}; reused by the "negative" test cases.
     */
    private PrimitiveTypeAccessorR4<StringType> stringAccessor;

    /**
     * All {@link PrimitiveDatatype} constants handled by an explicit branch of the switch
     * statement. {@code INTEGER64} is intentionally <b>not</b> part of this list because it
     * falls into the {@code default} branch.
     */
    private static final List<PrimitiveDatatype> SUPPORTED_DATATYPES = List.of(PrimitiveDatatype.BASE64BINARY, PrimitiveDatatype.BOOLEAN, PrimitiveDatatype.CANONICAL, PrimitiveDatatype.CODE, PrimitiveDatatype.DATE, PrimitiveDatatype.DATETIME, PrimitiveDatatype.DECIMAL, PrimitiveDatatype.ID, PrimitiveDatatype.INSTANT, PrimitiveDatatype.INTEGER, PrimitiveDatatype.MARKDOWN, PrimitiveDatatype.OID, PrimitiveDatatype.POSITIVEINT, PrimitiveDatatype.STRING, PrimitiveDatatype.TIME, PrimitiveDatatype.UNSIGNEDINT, PrimitiveDatatype.URI, PrimitiveDatatype.URL, PrimitiveDatatype.UUID);

    /**
     * A {@link PrimitiveDatatype} constant that is not covered by any switch case.
     */
    private static final PrimitiveDatatype UNSUPPORTED_DATATYPE = PrimitiveDatatype.INTEGER64;

    /**
     * Exact message produced by the default branch of the switch statement.
     */
    private static final String UNSUPPORTED_MESSAGE = "Type INTEGER64 is currently not supported.";

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: an accessor wrapping a plain FHIR R4 StringType
//         this.stringAccessor = new PrimitiveTypeAccessorR4<StringType>(this.cache, new StringType("theString"));
    }

    @AfterEach
    void teardownAfterEach() {
        this.stringAccessor = null;
        // Mocks are released automatically by the Mockito extension.
    }

    /**
     * One payload / expected datatype pair per supported {@link PrimitiveDatatype} constant,
     * so that every single branch of the switch statement is executed with a matching value.
     */
    static Stream<Arguments> matchingDatatypePairs() {
        return Stream.of(Arguments.of(new Base64BinaryType(), PrimitiveDatatype.BASE64BINARY), Arguments.of(new BooleanType(true), PrimitiveDatatype.BOOLEAN), Arguments.of(new CanonicalType("http://example.org/fhir/StructureDefinition/x"), PrimitiveDatatype.CANONICAL), Arguments.of(new CodeType("active"), PrimitiveDatatype.CODE), Arguments.of(new DateType(), PrimitiveDatatype.DATE), Arguments.of(new DateTimeType(), PrimitiveDatatype.DATETIME), Arguments.of(new DecimalType(), PrimitiveDatatype.DECIMAL), Arguments.of(new IdType("Patient/123"), PrimitiveDatatype.ID), Arguments.of(new InstantType(), PrimitiveDatatype.INSTANT), Arguments.of(new IntegerType(42), PrimitiveDatatype.INTEGER), Arguments.of(new MarkdownType("**bold**"), PrimitiveDatatype.MARKDOWN), Arguments.of(new OidType("1.2.3.4"), PrimitiveDatatype.OID), Arguments.of(new PositiveIntType(), PrimitiveDatatype.POSITIVEINT), Arguments.of(new StringType("hello"), PrimitiveDatatype.STRING), Arguments.of(new TimeType(), PrimitiveDatatype.TIME), Arguments.of(new UnsignedIntType(5), PrimitiveDatatype.UNSIGNEDINT), Arguments.of(new UriType("http://example.org/fhir/Patient/1"), PrimitiveDatatype.URI), Arguments.of(new UrlType("http://example.org/index.html"), PrimitiveDatatype.URL), Arguments.of(new UuidType("123e4567-e89b-12d3-a456-426614174000"), PrimitiveDatatype.UUID));
    }

    /**
     * Payload / datatype pairs that must <b>not</b> match - covering the pure mismatches as
     * well as all cross-family combinations (numeric vs. temporal vs. identifier vs. boolean).
     */
    static Stream<Arguments> mismatchingDatatypePairs() {
        return // additional cross-family combinations
        Stream.// additional cross-family combinations
        of(Arguments.of(new StringType("hello"), PrimitiveDatatype.BOOLEAN), Arguments.of(new IntegerType(42), PrimitiveDatatype.STRING), Arguments.of(new DecimalType(), PrimitiveDatatype.INTEGER), Arguments.of(new BooleanType(false), PrimitiveDatatype.UNSIGNEDINT), Arguments.of(new UriType("http://example.org/fhir/Patient/1"), PrimitiveDatatype.BOOLEAN), Arguments.of(new InstantType(), PrimitiveDatatype.TIME), Arguments.of(new TimeType(), PrimitiveDatatype.DATE), Arguments.of(new OidType("1.2.3.4"), PrimitiveDatatype.UUID), Arguments.of(new MarkdownType("**bold**"), PrimitiveDatatype.URI), Arguments.of(new Base64BinaryType(), PrimitiveDatatype.STRING), Arguments.of(new PositiveIntType(), PrimitiveDatatype.DECIMAL), Arguments.of(new UrlType("http://example.org/index.html"), PrimitiveDatatype.CANONICAL), Arguments.of(new BooleanType(true), PrimitiveDatatype.DATE), Arguments.of(new DateType(), PrimitiveDatatype.UNSIGNEDINT), Arguments.of(new IntegerType(42), PrimitiveDatatype.TIME), Arguments.of(new DecimalType(), PrimitiveDatatype.BOOLEAN), Arguments.of(new DateTimeType(), PrimitiveDatatype.OID), Arguments.of(new InstantType(), PrimitiveDatatype.STRING), Arguments.of(new TimeType(), PrimitiveDatatype.BOOLEAN), Arguments.of(new Base64BinaryType(), PrimitiveDatatype.BOOLEAN), Arguments.of(new UrlType("http://example.org/index.html"), PrimitiveDatatype.INTEGER), Arguments.of(new UuidType("123e4567-e89b-12d3-a456-426614174000"), PrimitiveDatatype.INTEGER), Arguments.of(new MarkdownType("**bold**"), PrimitiveDatatype.BOOLEAN), Arguments.of(new OidType("1.2.3.4"), PrimitiveDatatype.INTEGER), Arguments.of(new CanonicalType("http://example.org/fhir/StructureDefinition/x"), PrimitiveDatatype.INTEGER), Arguments.of(new CodeType("active"), PrimitiveDatatype.BOOLEAN), Arguments.of(new PositiveIntType(), PrimitiveDatatype.BOOLEAN), Arguments.of(new UnsignedIntType(5), PrimitiveDatatype.BOOLEAN), Arguments.of(new IdType("Patient/123"), PrimitiveDatatype.BOOLEAN), Arguments.of(new UriType("http://example.org/fhir/Patient/1"), PrimitiveDatatype.INTEGER));
    }

    /**
     * All supported datatypes - used for parameterised "must not match" scenarios.
     */
    static Stream<PrimitiveDatatype> supportedDatatypes() {
        return SUPPORTED_DATATYPES.stream();
    }

    /**
     * Creates an accessor of the class under test wrapping the given primitive value.
     */
    private PrimitiveTypeAccessorR4<PrimitiveType<?>> accessorWrapping(final PrimitiveType<?> primitiveType) {
        return new PrimitiveTypeAccessorR4(this.cache, primitiveType);
    }

    @Test
    void test_IsType_Base64BinaryType() {
        final var accessor = this.accessorWrapping(new Base64BinaryType());
        assertThat(accessor.isType(PrimitiveDatatype.BASE64BINARY)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
    }

    @Test
    void test_IsType_BooleanType() {
        final var accessor = this.accessorWrapping(new BooleanType());
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isFalse();
    }

    @Test
    void test_IsType_CanonicalType() {
        final var accessor = this.accessorWrapping(new CanonicalType("theCanonical"));
        assertThat(accessor.isType(PrimitiveDatatype.CANONICAL)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.DATE)).isFalse();
    }

    @Test
    void test_IsType_CodeType() {
        final var accessor = this.accessorWrapping(new CodeType("theCode"));
        assertThat(accessor.isType(PrimitiveDatatype.CODE)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.TIME)).isFalse();
    }

    @Test
    void test_IsType_DateType() {
        final var accessor = this.accessorWrapping(new DateType());
        assertThat(accessor.isType(PrimitiveDatatype.DATE)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isFalse();
    }

    @Test
    void test_IsType_DateTimeType() {
        final var accessor = this.accessorWrapping(new DateTimeType());
        assertThat(accessor.isType(PrimitiveDatatype.DATETIME)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.DATE)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_DecimalType() {
        final var accessor = this.accessorWrapping(new DecimalType());
        assertThat(accessor.isType(PrimitiveDatatype.DECIMAL)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
    }

    @Test
    void test_IsType_IdType() {
        final var accessor = this.accessorWrapping(new IdType("theId"));
        assertThat(accessor.isType(PrimitiveDatatype.ID)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.BASE64BINARY)).isFalse();
    }

    @Test
    void test_IsType_InstantType() {
        final var accessor = this.accessorWrapping(new InstantType());
        assertThat(accessor.isType(PrimitiveDatatype.INSTANT)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.DATETIME)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_IntegerType() {
        final var accessor = this.accessorWrapping(new IntegerType(42));
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
    }

    @Test
    void test_IsType_MarkdownType() {
        final var accessor = this.accessorWrapping(new MarkdownType("# heading"));
        assertThat(accessor.isType(PrimitiveDatatype.MARKDOWN)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.DATE)).isFalse();
    }

    @Test
    void test_IsType_OidType() {
        final var accessor = this.accessorWrapping(new OidType("1.2.3.4"));
        assertThat(accessor.isType(PrimitiveDatatype.OID)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.TIME)).isFalse();
    }

    @Test
    void test_IsType_PositiveIntType() {
        final var accessor = this.accessorWrapping(new PositiveIntType());
        assertThat(accessor.isType(PrimitiveDatatype.POSITIVEINT)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
    }

    @Test
    void test_IsType_StringType() {
        assertThat(this.stringAccessor.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    @Test
    void test_IsType_TimeType() {
        final var accessor = this.accessorWrapping(new TimeType());
        assertThat(accessor.isType(PrimitiveDatatype.TIME)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.DATE)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_UnsignedIntType() {
        final var accessor = this.accessorWrapping(new UnsignedIntType(42));
        assertThat(accessor.isType(PrimitiveDatatype.UNSIGNEDINT)).isTrue();
        // UnsignedIntType derives from IntegerType in FHIR R4 - 'instanceof' therefore matches
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    @Test
    void test_IsType_UriType() {
        final var accessor = this.accessorWrapping(new UriType("theURI"));
        assertThat(accessor.isType(PrimitiveDatatype.URI)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.TIME)).isFalse();
    }

    @Test
    void test_IsType_UrlType() {
        final var accessor = this.accessorWrapping(new UrlType("the://URL"));
        assertThat(accessor.isType(PrimitiveDatatype.URL)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.INTEGER)).isFalse();
    }

    @Test
    void test_IsType_UuidType() {
        final var accessor = this.accessorWrapping(new UuidType("theUUID"));
        assertThat(accessor.isType(PrimitiveDatatype.UUID)).isTrue();
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(accessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
    }

    @ParameterizedTest(name = "StringType is not a {0}")
    @EnumSource(value = PrimitiveDatatype.class, mode = Mode.EXCLUDE, names = { "STRING", "INTEGER64" })
    void test_IsType_StringTypeAccessorRejectsRemainingDatatypes(final PrimitiveDatatype checkType) {
        assertThat(this.stringAccessor.isType(checkType)).isFalse();
    }

    @Test
    void test_IsType_UnsupportedDatatypeThrowsIllegalArgumentException() {
        assertThatThrownBy(() -> this.stringAccessor.isType(PrimitiveDatatype.INTEGER64)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("INTEGER64").hasMessageContaining("not supported");
    }

    /**
     * Scenario: every supported {@link PrimitiveDatatype} constant is matched by an accessor
     * wrapping the corresponding FHIR R4 primitive type - i.e. every switch branch returns
     * {@code true} exactly once for its own datatype.
     */
    @ParameterizedTest(name = "[{index}] wrapped {0} is recognised as {1}")
    @MethodSource("matchingDatatypePairs")
    void test_IsType_PositiveMatchForEverySupportedDatatype(final PrimitiveType<?> primitiveType, final PrimitiveDatatype checkType) {
        // WHEN / THEN: the branch belonging to 'checkType' evaluates 'instanceof' to true
        assertThat(this.accessorWrapping(primitiveType).isType(checkType)).isTrue();
    }

    /**
     * Scenario: type mismatches (including all cross-family combinations) must never be
     * reported as a match - the implementation relies on {@code instanceof} only.
     */
    @ParameterizedTest(name = "[{index}] wrapped {0} is NOT {1}")
    @MethodSource("mismatchingDatatypePairs")
    void test_IsType_NegativeMatchForMismatchingDatatypes(final PrimitiveType<?> primitiveType, final PrimitiveDatatype checkType) {
        assertThat(this.accessorWrapping(primitiveType).isType(checkType)).isFalse();
    }

    /**
     * Scenario: an accessor whose wrapped primitive value is {@code null} matches no datatype,
     * because {@code null instanceof X} is always {@code false} (no NPE is produced).
     */
    @ParameterizedTest(name = "accessor without a wrapped value is not a {0}")
    @MethodSource("supportedDatatypes")
    void test_IsType_AccessorWithoutWrappedValueMatchesNothing(final PrimitiveDatatype checkType) {
        // GIVEN: an accessor that was created without any wrapped value
        final var accessor = this.accessorWrapping(null);
        // THEN: every branch evaluates to false
        assertThat(accessor.isType(checkType)).isFalse();
    }

    /**
     * Scenario: the default branch throws an {@link IllegalArgumentException} whose runtime
     * class is exactly that type, without a cause chain and with the precise message
     * {@code "Type <CONSTANT> is currently not supported."} (built via {@code "%s"}, i.e. the
     * textual representation of the constant).
     */
    @Test
    void test_IsType_UnsupportedDatatypeExceptionContract() {
        final var accessor = this.accessorWrapping(new StringType("hello"));
        assertThatThrownBy(() -> accessor.isType(UNSUPPORTED_DATATYPE)).isExactlyInstanceOf(IllegalArgumentException.class).hasNoCause().hasMessage(UNSUPPORTED_MESSAGE);
    }

    /**
     * Scenario: the error message is produced by {@code String.format(..)} without an explicit
     * locale - the message text must stay identical for any default locale.
     */
    @Test
    void test_IsType_UnsupportedDatatypeMessageIsIndependentOfTheDefaultLocale() {
        final Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertThatThrownBy(() -> this.stringAccessor.isType(UNSUPPORTED_DATATYPE)).isInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
        } finally {
            // restore the JVM wide default so that no other test is influenced
            Locale.setDefault(originalLocale);
        }
    }

    /**
     * Scenario: the format string is well formed - no raw {@code '%'} tokens leak into the
     * user facing message and the literal suffix is intact.
     */
    @Test
    void test_IsType_ErrorMessageContainsNoRawFormatSpecifiers() {
        assertThatThrownBy(() -> this.stringAccessor.isType(UNSUPPORTED_DATATYPE)).isInstanceOf(IllegalArgumentException.class).hasMessageNotContaining("%").hasMessage(UNSUPPORTED_MESSAGE);
    }

    /**
     * Scenario: repeated unsupported checks are deterministic and leave the accessor untouched.
     */
    @Test
    void test_IsType_RepeatedUnsupportedChecksAreDeterministicAndDoNotMutateState() {
        final var accessor = this.accessorWrapping(new StringType("hello"));
        final Throwable first = catchThrowable(() -> accessor.isType(UNSUPPORTED_DATATYPE));
        final Throwable second = catchThrowable(() -> accessor.isType(UNSUPPORTED_DATATYPE));
        assertThat(first).isExactlyInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
        assertThat(second).isExactlyInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
        assertThat(first.getMessage()).isEqualTo(second.getMessage());
        // the accessor is still fully functional afterwards
        assertThat(accessor.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    /**
     * Scenario: the default branch is evaluated <b>before</b> any {@code instanceof} check, so
     * neither a missing ({@code null}) nor an uninitialised wrapped value can mask the
     * unsupported-type error.
     */
    @Test
    void test_IsType_UnsupportedDatatypeIsIndependentOfTheWrappedValue() {
        // GIVEN: an accessor without a wrapped value
        final var emptyAccessor = this.accessorWrapping(null);
        assertThatThrownBy(() -> emptyAccessor.isType(UNSUPPORTED_DATATYPE)).isInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
        // GIVEN: a freshly populated accessor
        final var freshAccessor = this.accessorWrapping(new StringType("x"));
        assertThatThrownBy(() -> freshAccessor.isType(UNSUPPORTED_DATATYPE)).isInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
    }

    /**
     * Scenario: an unknown enum constant must degrade gracefully to
     * {@link IllegalArgumentException} - no compiler generated switch artefacts
     * (array index or linkage errors) may escape.
     */
    @Test
    void test_IsType_UnknownEnumConstantOnlyThrowsIllegalArgumentException() {
        // The very first invocation in this JVM also exercises the lazy initialisation of the
        // synthetic switch support structures (cold start).
        final Throwable throwable = catchThrowable(() -> this.stringAccessor.isType(UNSUPPORTED_DATATYPE));
        assertThat(throwable).isExactlyInstanceOf(IllegalArgumentException.class);
        assertThat(throwable).isNotInstanceOf(ArrayIndexOutOfBoundsException.class).isNotInstanceOf(NoSuchFieldError.class).isNotInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: because the default branch throws before the {@code return} statement, the
     * {@code logger.exit(..)} call of the XSlf4j wrapper is never reached - and the accessor
     * remains usable for subsequent valid invocations.
     */
    @Test
    void test_IsType_ExceptionPathBypassesLoggingExitAndKeepsAccessorUsable() {
        assertThatThrownBy(() -> this.stringAccessor.isType(UNSUPPORTED_DATATYPE)).isInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
        // recovery: the accessor is still consistent and classifies correctly
        assertThat(this.stringAccessor.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    /**
     * Scenario: passing {@code null} as check type dereferences the enum inside the enhanced
     * switch statement, therefore a {@link NullPointerException} is thrown - independent of the
     * state of the wrapped value.
     */
    @Test
    void test_IsType_NullCheckTypeThrowsNullPointerException() {
        // wrapped value present
        assertThatThrownBy(() -> this.stringAccessor.isType(null)).isInstanceOf(NullPointerException.class);
        // no wrapped value at all - the NPE wins over any 'instanceof' evaluation
        final var emptyAccessor = this.accessorWrapping(null);
        assertThatThrownBy(() -> emptyAccessor.isType(null)).isInstanceOf(NullPointerException.class);
        // numeric primitive wrapped
        final var numericAccessor = this.accessorWrapping(new IntegerType(42));
        assertThatThrownBy(() -> numericAccessor.isType(null)).isInstanceOf(NullPointerException.class);
        // derived primitive type instance wrapped
        final var derivedAccessor = this.accessorWrapping(new StringType("hello") {
        });
        assertThatThrownBy(() -> derivedAccessor.isType(null)).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: a failed {@code null} check type must not corrupt the accessor - subsequent
     * valid invocations still classify correctly.
     */
    @Test
    void test_IsType_AccessorRemainsUsableAfterNullCheckTypeFailure() {
        assertThat(this.stringAccessor.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThatThrownBy(() -> this.stringAccessor.isType(null)).isInstanceOf(NullPointerException.class);
        assertThat(this.stringAccessor.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(this.stringAccessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
    }

    /**
     * Scenario: the implementation uses {@code instanceof} (assignability) instead of
     * {@code getClass().equals(..)} - derived primitive type instances are still recognised.
     */
    @Test
    void test_IsType_DerivedPrimitiveTypeInstancesAreMatchedByInstanceof() {
        final var stringSubclass = this.accessorWrapping(new StringType("hello") {
        });
        assertThat(stringSubclass.isType(PrimitiveDatatype.STRING)).isTrue();
        // control case: an unrelated check type still fails for a subtype instance
        assertThat(stringSubclass.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        final var integerSubclass = this.accessorWrapping(new IntegerType(42) {
        });
        assertThat(integerSubclass.isType(PrimitiveDatatype.INTEGER)).isTrue();
        final var booleanSubclass = this.accessorWrapping(new BooleanType(true) {
        });
        assertThat(booleanSubclass.isType(PrimitiveDatatype.BOOLEAN)).isTrue();
    }

    /**
     * Scenario: the classification depends solely on the runtime type of the wrapped value -
     * empty, very long or boundary payloads never change the outcome.
     */
    @Test
    void test_IsType_EmptyAndBoundaryValuesDoNotInfluenceTypeDetection() {
        // StringType without any value
        assertThat(this.accessorWrapping(new StringType()).isType(PrimitiveDatatype.STRING)).isTrue();
        // extremely long value
        assertThat(this.accessorWrapping(new StringType("a".repeat(10000))).isType(PrimitiveDatatype.STRING)).isTrue();
        // numeric boundaries
        assertThat(this.accessorWrapping(new IntegerType(Integer.MAX_VALUE)).isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(this.accessorWrapping(new IntegerType(Integer.MIN_VALUE)).isType(PrimitiveDatatype.INTEGER)).isTrue();
        // zero valued decimal
        assertThat(this.accessorWrapping(new DecimalType()).isType(PrimitiveDatatype.DECIMAL)).isTrue();
        // empty payloads of binary / reference like types
        assertThat(this.accessorWrapping(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY)).isTrue();
        assertThat(this.accessorWrapping(new UriType("")).isType(PrimitiveDatatype.URI)).isTrue();
    }

    /**
     * Scenario: {@code isType(..)} is a pure, side-effect free predicate - repeated calls with
     * different check types are deterministic and independent accessors behave identically.
     */
    @Test
    void test_IsType_RepeatedInvocationsAreStableAndSideEffectFree() {
        final var stringAccessorUnderTest = this.accessorWrapping(new StringType("hello"));
        assertThat(stringAccessorUnderTest.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(stringAccessorUnderTest.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(stringAccessorUnderTest.isType(PrimitiveDatatype.STRING)).isTrue();
        // a previously evaluated mismatch must not poison later evaluations
        final var integerAccessorUnderTest = this.accessorWrapping(new IntegerType(42));
        assertThat(integerAccessorUnderTest.isType(PrimitiveDatatype.INTEGER)).isTrue();
        assertThat(integerAccessorUnderTest.isType(PrimitiveDatatype.DECIMAL)).isFalse();
        assertThat(integerAccessorUnderTest.isType(PrimitiveDatatype.INTEGER)).isTrue();
        // two independent accessors holding equivalent values behave identically
        final var first = this.accessorWrapping(new StringType("same"));
        final var second = this.accessorWrapping(new StringType("same"));
        assertThat(first.isType(PrimitiveDatatype.STRING)).isTrue();
        assertThat(second.isType(PrimitiveDatatype.STRING)).isTrue();
    }

    /**
     * Scenario: the {@code XSlf4j} logger of the class under test is a compile time generated
     * {@code static final} field and therefore cannot be replaced by a mock without bytecode
     * manipulation. The observable part of the logging contract - the boolean value that
     * {@code logger.exit(..)} reports and hands back to the caller - is verified here for both
     * a positive and a negative outcome.
     */
    @Test
    void test_IsType_ReturnsTheValueReportedByTheLoggingWrapper() {
        final var positive = this.accessorWrapping(new StringType("hello"));
        assertThat(positive.isType(PrimitiveDatatype.STRING)).isTrue();
        final var negative = this.accessorWrapping(new IntegerType(42));
        assertThat(negative.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    /**
     * Scenario: a specialised (anonymous) subclass of the accessor under test inherits the
     * {@code isType(..)} behaviour unchanged - including the default branch exception.
     */
    @Test
    void test_IsType_IsInheritedUnchangedBySpecialisedAccessors() {
        final PrimitiveTypeAccessorR4<?> specialised = new PrimitiveTypeAccessorR4(this.cache, new DateTimeType()) {
        };
        // the accessor is still usable through its accessor abstraction
        assertThat(specialised).isInstanceOf(IPrimitiveTypeAccessor.class);
        assertThat(specialised.isType(PrimitiveDatatype.DATETIME)).isTrue();
        assertThat(specialised.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThatThrownBy(() -> specialised.isType(UNSUPPORTED_DATATYPE)).isInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
    }

    /**
     * Scenario: the exception is not swallowed or transformed when {@code isType(..)} is used
     * inside functional constructs (the typical way consumers batch-evaluate candidate types).
     */
    @Test
    void test_IsType_ExceptionPropagatesOutOfStreamPipeline() {
        final var accessor = this.accessorWrapping(new StringType("hello"));
        assertThatThrownBy(() -> Stream.of(PrimitiveDatatype.STRING, UNSUPPORTED_DATATYPE).map(accessor::isType).collect(Collectors.toList())).isInstanceOf(IllegalArgumentException.class).hasMessage(UNSUPPORTED_MESSAGE);
    }

    /**
     * Scenario: if a non-primitive payload is forced into the accessor (unchecked misuse), the
     * pattern-free {@code instanceof} guards simply evaluate to {@code false} - no
     * {@link ClassCastException} may occur.
     */
    @Test
    void test_IsType_ForeignAndNonPrimitivePayloadsNeverCauseClassCastException() {
        // a bare (mocked) PrimitiveType - not any of the concrete primitive kinds
        final PrimitiveType<?> genericPrimitive = mock(PrimitiveType.class);
        final var genericAccessor = this.accessorWrapping(genericPrimitive);
        assertThat(genericAccessor.isType(PrimitiveDatatype.BOOLEAN)).isFalse();
        assertThat(genericAccessor.isType(PrimitiveDatatype.STRING)).isFalse();
        assertThat(genericAccessor.isType(PrimitiveDatatype.INTEGER)).isFalse();
        // a second, independently created instance behaves identically
        final var secondAccessor = this.accessorWrapping(mock(PrimitiveType.class));
        assertThat(secondAccessor.isType(PrimitiveDatatype.STRING)).isFalse();
    }

    /**
     * Scenario: a bare {@link PrimitiveType} (mocked, because the class is abstract) is none of
     * the enumerated primitive kinds - classification never falls back to the supertype.
     */
    @Test
    @SuppressWarnings("unchecked")
    void test_IsType_GenericPrimitiveTypeMatchesNoConcreteBranch() {
        final PrimitiveType<?> genericPrimitive = mock(PrimitiveType.class);
        final var accessor = this.accessorWrapping(genericPrimitive);
        for (final PrimitiveDatatype checkType : SUPPORTED_DATATYPES) {
            assertThat(accessor.isType(checkType)).as("a bare PrimitiveType must not be classified as %s", checkType).isFalse();
        }
    }
}