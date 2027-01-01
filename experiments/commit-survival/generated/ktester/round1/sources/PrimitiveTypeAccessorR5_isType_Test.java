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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.DateType;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.DecimalType;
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
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class PrimitiveTypeAccessorR5_isType_Test {

    /**
     * The only external dependency of the class under test: the accessor cache.
     * It is mocked because {@code isType(PrimitiveDatatype)} must not touch it.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Accessor used by the "negative" checks (wrapped value: {@link StringType}).
     */
    private PrimitiveTypeAccessorR5<StringType> accessor;

    /**
     * Fragment of the message produced by the {@code default} branch of the switch.
     */
    private static final String UNSUPPORTED_MESSAGE_FRAGMENT = "is currently not supported.";

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected/initialized by the MockitoExtension.
        assertNotNull(this.cache, "The mocked IAccessorCache must be provided by MockitoExtension.");
        // given: an accessor wrapping a StringType
//         this.accessor = new PrimitiveTypeAccessorR5<>(this.cache, new StringType("default"));
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
    }

    static Stream<Arguments> matchingPrimitiveTypes() {
        return Stream.of(Arguments.of(PrimitiveDatatype.BASE64BINARY, new Base64BinaryType()), Arguments.of(PrimitiveDatatype.BOOLEAN, new BooleanType(true)), Arguments.of(PrimitiveDatatype.CANONICAL, new CanonicalType("theCanonical")), Arguments.of(PrimitiveDatatype.CODE, new CodeType("theCode")), Arguments.of(PrimitiveDatatype.DATE, new DateType()), Arguments.of(PrimitiveDatatype.DATETIME, new DateTimeType()), Arguments.of(PrimitiveDatatype.DECIMAL, new DecimalType(42.0)), Arguments.of(PrimitiveDatatype.ID, new IdType("theId")), Arguments.of(PrimitiveDatatype.INSTANT, new InstantType()), Arguments.of(PrimitiveDatatype.INTEGER64, new Integer64Type(42L)), Arguments.of(PrimitiveDatatype.INTEGER, new IntegerType(42)), Arguments.of(PrimitiveDatatype.MARKDOWN, new MarkdownType("theMarkdown")), Arguments.of(PrimitiveDatatype.OID, new OidType("1.2.3.4")), Arguments.of(PrimitiveDatatype.POSITIVEINT, new PositiveIntType(42)), Arguments.of(PrimitiveDatatype.STRING, new StringType("theString")), Arguments.of(PrimitiveDatatype.TIME, new TimeType()), Arguments.of(PrimitiveDatatype.UNSIGNEDINT, new UnsignedIntType(42)), Arguments.of(PrimitiveDatatype.URI, new UriType("theURI")), Arguments.of(PrimitiveDatatype.URL, new UrlType("the://URL")), Arguments.of(PrimitiveDatatype.UUID, new UuidType("theUUID")));
    }

    /**
     * Creates an accessor around the given (possibly {@code null}) wrapped primitive type.
     *
     * @param wrappedValue the primitive type the accessor should wrap, may be {@code null}
     * @return a new accessor instance sharing the mocked cache
     */
    private PrimitiveTypeAccessorR5<?> accessorWrapping(final PrimitiveType<?> wrappedValue) {
        return new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
    }

    /**
     * Fabricates a {@link PrimitiveDatatype} instance which is <b>not</b> one of the constants known
     * to the locally loaded enum class. The enhanced {@code switch} compares enum constants by
     * identity, therefore such a "foreign" constant (the same situation as a constant loaded by a
     * second class loader) matches <em>no</em> case label and falls through to the {@code default}
     * branch.
     *
     * <p>The real {@link PrimitiveDatatype} enum of the FHIR model is exhaustive, so the default
     * branch cannot be reached with a genuine constant. The instance is created without running any
     * constructor; if the JVM refuses this (module restrictions, security manager, ...) {@code null}
     * is returned and the affected tests are skipped via JUnit assumptions.</p>
     *
     * @return a foreign enum instance or {@code null} if it could not be created
     */
    private static PrimitiveDatatype createForeignDatatype() {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            final Object unsafe = theUnsafeField.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (PrimitiveDatatype) allocateInstance.invoke(unsafe, PrimitiveDatatype.class);
        } catch (final Throwable ignored) {
            // JVM does not allow the fabrication - the affected tests will be skipped.
            return null;
        }
    }

    static Stream<Arguments> positiveMatchingCases() {
        return Stream.of(// case BASE64BINARY
        Arguments.of(PrimitiveDatatype.BASE64BINARY, new Base64BinaryType()), // case BOOLEAN
        Arguments.of(PrimitiveDatatype.BOOLEAN, new BooleanType(true)), // case CANONICAL
        Arguments.of(PrimitiveDatatype.CANONICAL, new CanonicalType("http://example.org/StructureDefinition/x")), // case CODE
        Arguments.of(PrimitiveDatatype.CODE, new CodeType("active")), // case DATE
        Arguments.of(PrimitiveDatatype.DATE, new DateType()), // case DATETIME
        Arguments.of(PrimitiveDatatype.DATETIME, new DateTimeType()), // case DECIMAL
        Arguments.of(PrimitiveDatatype.DECIMAL, new DecimalType(1.23)), // case ID
        Arguments.of(PrimitiveDatatype.ID, new IdType("patient-1")), // case INSTANT
        Arguments.of(PrimitiveDatatype.INSTANT, new InstantType()), // case INTEGER64
        Arguments.of(PrimitiveDatatype.INTEGER64, new Integer64Type(9223372036854775807L)), // case INTEGER
        Arguments.of(PrimitiveDatatype.INTEGER, new IntegerType(42)), // case MARKDOWN
        Arguments.of(PrimitiveDatatype.MARKDOWN, new MarkdownType("# heading")), // case OID
        Arguments.of(PrimitiveDatatype.OID, new OidType("2.16.840.1.113883")), // case POSITIVEINT
        Arguments.of(PrimitiveDatatype.POSITIVEINT, new PositiveIntType(7)), // case STRING
        Arguments.of(PrimitiveDatatype.STRING, new StringType("hello")), // case TIME
        Arguments.of(PrimitiveDatatype.TIME, new TimeType()), // case UNSIGNEDINT
        Arguments.of(PrimitiveDatatype.UNSIGNEDINT, new UnsignedIntType(5)), // case URI
        Arguments.of(PrimitiveDatatype.URI, new UriType("http://example.org/fhir/Patient/1")), // case URL
        Arguments.of(PrimitiveDatatype.URL, new UrlType("http://example.org/fhir/Patient/1")), // case UUID
        Arguments.of(PrimitiveDatatype.UUID, new UuidType("d290f1ee-6c54-4b01-90e6-d701748f0851")));
    }

    static Stream<Arguments> negativeMatchingCases() {
        return Stream.of(// StringType must not claim to be an INTEGER
        Arguments.of(new StringType("42"), PrimitiveDatatype.INTEGER), // reverse mismatch: IntegerType is not a STRING
        Arguments.of(new IntegerType(42), PrimitiveDatatype.STRING), // a UriType is not a UrlType
        Arguments.of(new UriType("http://example.org"), PrimitiveDatatype.URL), // a plain DateType is not a DateTimeType (superclass is not a subclass)
        Arguments.of(new DateType(), PrimitiveDatatype.DATETIME), // PositiveIntType is not an UnsignedIntType
        Arguments.of(new PositiveIntType(7), PrimitiveDatatype.UNSIGNEDINT), // Integer64Type is not an IntegerType
        Arguments.of(new Integer64Type(123L), PrimitiveDatatype.INTEGER), // CodeType is not a StringType in the HAPI model
        Arguments.of(new CodeType("male"), PrimitiveDatatype.STRING), // a BooleanType is not a Base64BinaryType
        Arguments.of(new BooleanType(false), PrimitiveDatatype.BASE64BINARY));
    }

    static Stream<Arguments> extendedNegativeMatchingCases() {
        return Stream.of(// numeric family
        Arguments.of(new DecimalType(1.23), PrimitiveDatatype.INTEGER), Arguments.of(new DecimalType(1.23), PrimitiveDatatype.UNSIGNEDINT), Arguments.of(new IntegerType(42), PrimitiveDatatype.DECIMAL), Arguments.of(new IntegerType(42), PrimitiveDatatype.POSITIVEINT), Arguments.of(new PositiveIntType(7), PrimitiveDatatype.INTEGER), Arguments.of(new UnsignedIntType(5), PrimitiveDatatype.POSITIVEINT), Arguments.of(new Integer64Type(1L), PrimitiveDatatype.UNSIGNEDINT), // temporal family
        Arguments.of(new TimeType(), PrimitiveDatatype.DATETIME), Arguments.of(new DateType(), PrimitiveDatatype.TIME), // identifier / textual family
        Arguments.of(new Base64BinaryType(), PrimitiveDatatype.STRING), Arguments.of(new UuidType("d290f1ee-6c54-4b01-90e6-d701748f0851"), PrimitiveDatatype.OID), Arguments.of(new OidType("1.2.3"), PrimitiveDatatype.UUID), Arguments.of(new IdType("patient-1"), PrimitiveDatatype.CANONICAL), Arguments.of(new CodeType("active"), PrimitiveDatatype.ID), Arguments.of(new BooleanType(true), PrimitiveDatatype.STRING), Arguments.of(new UriType("http://example.org"), PrimitiveDatatype.URL));
    }

    static Stream<Arguments> boundaryValueCases() {
        return Stream.of(Arguments.of("empty string value", new StringType(""), PrimitiveDatatype.STRING, true), Arguments.of("string without any value", new StringType(), PrimitiveDatatype.STRING, true), Arguments.of("whitespace only value", new StringType("   \t\n "), PrimitiveDatatype.STRING, true), Arguments.of("unicode, emoji and XML special characters", new StringType("äöü 语 😀 <>&\"'"), PrimitiveDatatype.STRING, true), Arguments.of("very large payload", new StringType("x".repeat(1_000_000)), PrimitiveDatatype.STRING, true), Arguments.of("integer without value", new IntegerType(), PrimitiveDatatype.INTEGER, true), Arguments.of("Integer.MIN_VALUE", new IntegerType(Integer.MIN_VALUE), PrimitiveDatatype.INTEGER, true), Arguments.of("Integer.MAX_VALUE is not a positiveInt", new IntegerType(Integer.MAX_VALUE), PrimitiveDatatype.POSITIVEINT, false), Arguments.of("signed zero decimal", new DecimalType(0.0), PrimitiveDatatype.DECIMAL, true), Arguments.of("date without value", new DateType(), PrimitiveDatatype.DATE, true), Arguments.of("boolean without value", new BooleanType(), PrimitiveDatatype.BOOLEAN, true), Arguments.of("base64Binary without value", new Base64BinaryType(), PrimitiveDatatype.BASE64BINARY, true));
    }

    static Stream<Arguments> wrappedTypesForExhaustiveScan() {
        return Stream.of(// numerics: exactly one datatype matches
        Arguments.of("a DecimalType", new DecimalType(1.23), EnumSet.of(PrimitiveDatatype.DECIMAL)), // temporal family: the instanceof implementation also reports the superclass datatype
        Arguments.of("a DateTimeType", new DateTimeType(), EnumSet.of(PrimitiveDatatype.DATE, PrimitiveDatatype.DATETIME)), // null safety over the whole enum
        Arguments.of("an accessor without wrapped primitive", null, EnumSet.noneOf(PrimitiveDatatype.class)));
    }

    @ParameterizedTest(name = "[{index}] {0} is checked against {1}")
    @MethodSource("matchingPrimitiveTypes")
    void test_IsType_MatchingTypeReturnsTrue(final PrimitiveDatatype checkType, final PrimitiveType<?> wrappedValue) {
        // given
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, wrappedValue);
        // when
        final boolean result = accessor.isType(checkType);
        // then
        assertTrue(result, "Expected isType() to return true for " + checkType);
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_IsType_StringTypeIsNotBooleanType() {
        // given: accessor wrapping a StringType (created in setupBeforeEach)
        // when / then
        assertFalse(this.accessor.isType(PrimitiveDatatype.BOOLEAN));
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_IsType_StringTypeIsNotUriType() {
        // given
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, new StringType("theString"));
        // when / then
        assertFalse(accessor.isType(PrimitiveDatatype.URI));
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_IsType_StringTypeIsStringType() {
        // given
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, new StringType("theString"));
        // when
        final boolean result = accessor.isType(PrimitiveDatatype.STRING);
        // then
        assertTrue(result);
        verifyNoInteractions(this.cache);
    }

    @ParameterizedTest(name = "[{index}] {0} is supported")
    @EnumSource(PrimitiveDatatype.class)
    void test_IsType_EveryDatatypeIsSupported(final PrimitiveDatatype checkType) {
        // given
        final var accessor = new PrimitiveTypeAccessorR5<>(this.cache, new StringType("theString"));
        // when / then
        assertDoesNotThrow(() -> accessor.isType(checkType));
        assertEquals(checkType == PrimitiveDatatype.STRING, accessor.isType(checkType));
        verifyNoInteractions(this.cache);
    }

    /**
     * Test case group "isType - positive matching for every supported PrimitiveDatatype constant":
     * one case per {@code case} label of the switch statement, each one using a representative
     * (and realistic) value of the corresponding HAPI FHIR R5 primitive type.
     */
    @ParameterizedTest(name = "[{index}] wrapped {1} must be recognised as {0}")
    @MethodSource("positiveMatchingCases")
    @DisplayName("isType() returns true for the matching datatype of every supported constant")
    void test_IsType_PositiveMatchingForEverySupportedDatatype(final PrimitiveDatatype checkType, final PrimitiveType<?> wrappedValue) {
        // given: an accessor wrapping the concrete primitive type
        final var accessor = accessorWrapping(wrappedValue);
        // when
        final boolean result = accessor.isType(checkType);
        // then: the corresponding switch branch reports a match
        assertTrue(result, () -> "Expected isType(" + checkType + ") to return true.");
        verifyNoInteractions(this.cache);
    }

    /**
     * Test case group "isType - negative matching (mismatching primitive datatypes)": verifies the
     * {@code false} path of several {@code case} labels.
     *
     * <p>Note: combinations that depend on the HAPI class hierarchy (e.g. {@code UrlType} vs.
     * {@code UriType}) are deliberately not asserted here, because they are covered by the
     * hierarchy aware tests below.</p>
     */
    @ParameterizedTest(name = "[{index}] wrapped {0} checked against {1} must be false")
    @MethodSource("negativeMatchingCases")
    @DisplayName("isType() returns false for mismatching datatypes")
    void test_IsType_NegativeMatchingForMismatchingDatatypes(final PrimitiveType<?> wrappedValue, final PrimitiveDatatype checkType) {
        // given
        final var accessor = accessorWrapping(wrappedValue);
        // when
        final boolean result = accessor.isType(checkType);
        // then
        assertFalse(result, () -> "Expected isType(" + checkType + ") to return false.");
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("a DateTimeType is also recognised as DATE (instanceof semantics)")
    void test_IsType_DateTimeTypeIsAlsoADateType() {
        // given: in the HAPI FHIR R5 model DateTimeType is a subclass of DateType
        final var accessor = accessorWrapping(new DateTimeType());
        // when / then: the instanceof based implementation reports the superclass datatype as well
        assertTrue(accessor.isType(PrimitiveDatatype.DATETIME), "A DateTimeType must be recognised as DATETIME.");
        assertTrue(accessor.isType(PrimitiveDatatype.DATE), "DateTimeType extends DateType, therefore the DATE branch must also match.");
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("repeated queries with different datatypes are independent and side effect free")
    void test_IsType_RepeatedQueriesWithDifferentDatatypesAreIndependent() {
        // given
        final var accessor = accessorWrapping(new DateType());
        // when / then: the first call matches, the second one does not - and the first result is
        // still stable afterwards (isType() does not mutate any internal state)
        assertTrue(accessor.isType(PrimitiveDatatype.DATE));
        assertFalse(accessor.isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessor.isType(PrimitiveDatatype.DATE));
        verifyNoInteractions(this.cache);
    }

    @ParameterizedTest(name = "[{index}] {0} on an accessor without wrapped primitive")
    @EnumSource(PrimitiveDatatype.class)
    @DisplayName("an accessor without wrapped primitive answers false for every datatype")
    void test_IsType_NullWrappedPrimitiveAnswersFalseForEveryDatatype(final PrimitiveDatatype checkType) {
        // given: the accessor wraps no primitive type at all
        final var accessor = accessorWrapping(null);
        // when / then: every instanceof check is false, no exception is thrown
        assertDoesNotThrow(() -> accessor.isType(checkType));
        assertFalse(accessor.isType(checkType), "A null wrapped primitive must never match " + checkType + ".");
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("a null datatype selector results in a NullPointerException")
    void test_IsType_NullCheckTypeThrowsNullPointerException() {
        // given
        final var accessor = accessorWrapping(new StringType("abc"));
        // when / then: the enhanced switch cannot evaluate a null selector
        assertThrows(NullPointerException.class, () -> accessor.isType((PrimitiveDatatype) null));
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("an unsupported datatype results in an IllegalArgumentException")
    void test_IsType_UnsupportedDatatypeThrowsIllegalArgumentException() {
        // given: a datatype constant which is not known to the switch statement
        final PrimitiveDatatype unsupported = createForeignDatatype();
        Assumptions.assumeTrue(unsupported != null, "Cannot fabricate an unsupported PrimitiveDatatype constant on this JVM.");
        final var accessor = accessorWrapping(new StringType("abc"));
        // when
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> accessor.isType(unsupported));
        // then: the default branch formats the offending type into the message
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains(UNSUPPORTED_MESSAGE_FRAGMENT), () -> "Unexpected message: " + exception.getMessage());
    }

    @Test
    @DisplayName("the unsupported datatype guard is independent of the wrapped primitive")
    void test_IsType_UnsupportedDatatypeIsRejectedRegardlessOfWrappedPrimitive() {
        // given
        final PrimitiveDatatype unsupported = createForeignDatatype();
        Assumptions.assumeTrue(unsupported != null, "Cannot fabricate an unsupported PrimitiveDatatype constant on this JVM.");
        final var accessorWithoutPrimitive = accessorWrapping(null);
        // when / then: the default branch is reached even without a wrapped value
        assertThrows(IllegalArgumentException.class, () -> accessorWithoutPrimitive.isType(unsupported));
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("a null wrapped primitive and a null selector fail with NullPointerException")
    void test_IsType_NullPrimitiveAndNullSelectorThrowsNullPointerException() {
        // given
        final var accessor = accessorWrapping(null);
        // when / then: the null selector failure mode is not masked by the default branch
        assertThrows(NullPointerException.class, () -> accessor.isType((PrimitiveDatatype) null));
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("the accessor stays fully functional after an unsupported datatype failure")
    void test_IsType_AccessorRemainsUsableAfterUnsupportedDatatypeFailure() {
        // given
        final PrimitiveDatatype unsupported = createForeignDatatype();
        Assumptions.assumeTrue(unsupported != null, "Cannot fabricate an unsupported PrimitiveDatatype constant on this JVM.");
        final var accessor = accessorWrapping(new StringType("abc"));
        // when: the first call fails ...
        assertThrows(IllegalArgumentException.class, () -> accessor.isType(unsupported));
        // then: ... the exception leaves no corrupted state behind
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        verifyNoInteractions(this.cache);
    }

    @ParameterizedTest(name = "[{index}] wrapped {0} checked against {1} must be false")
    @MethodSource("extendedNegativeMatchingCases")
    @DisplayName("numeric, temporal and identifier families never cross match")
    void test_IsType_ExtendedNegativeMatching(final PrimitiveType<?> wrappedValue, final PrimitiveDatatype checkType) {
        // given
        final var accessor = accessorWrapping(wrappedValue);
        // when
        final boolean result = accessor.isType(checkType);
        // then
        assertFalse(result, () -> "Expected isType(" + checkType + ") to return false.");
        verifyNoInteractions(this.cache);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryValueCases")
    @DisplayName("the type discrimination ignores the payload of the wrapped primitive")
    void test_IsType_BoundaryValuesOfTheWrappedPrimitive(final String description, final PrimitiveType<?> wrappedValue, final PrimitiveDatatype checkType, final boolean expected) {
        // given
        final var accessor = accessorWrapping(wrappedValue);
        // when
        final boolean actual = accessor.isType(checkType);
        // then
        assertEquals(expected, actual, description);
        verifyNoInteractions(this.cache);
    }

    @ParameterizedTest(name = "[{index}] scan for {0}")
    @MethodSource("wrappedTypesForExhaustiveScan")
    @DisplayName("scanning all datatypes matches exactly the expected set")
    void test_IsType_ExhaustiveScanOverAllDatatypes(final String description, final PrimitiveType<?> wrappedValue, final Set<PrimitiveDatatype> expectedMatches) {
        // given
        final var accessor = accessorWrapping(wrappedValue);
        // when: every constant of the enum is queried one by one
        final Set<PrimitiveDatatype> matches = Arrays.stream(PrimitiveDatatype.values()).filter(datatype -> assertDoesNotThrow(() -> accessor.isType(datatype))).collect(Collectors.toSet());
        // then
        assertEquals(expectedMatches, matches, () -> "Unexpected matching datatypes for " + description);
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("user defined subclasses of supported primitives are accepted")
    void test_IsType_CustomSubclassesOfSupportedPrimitiveTypes() {
        // given: anonymous subclasses of supported HAPI primitive types
        final StringType customString = new StringType("custom") {
        };
        final DecimalType customDecimal = new DecimalType(3.14) {
        };
        final Base64BinaryType customBase64 = new Base64BinaryType() {
        };
        // when / then: instanceof based checks accept derived classes ...
        assertAll(() -> assertTrue(accessorWrapping(customString).isType(PrimitiveDatatype.STRING), "A StringType subclass must be recognised as STRING."), () -> assertTrue(accessorWrapping(customDecimal).isType(PrimitiveDatatype.DECIMAL), "A DecimalType subclass must be recognised as DECIMAL."), () -> assertTrue(accessorWrapping(customBase64).isType(PrimitiveDatatype.BASE64BINARY), "A Base64BinaryType subclass must be recognised as BASE64BINARY."), // ... but the acceptance does not leak into unrelated datatypes
        () -> assertFalse(accessorWrapping(customDecimal).isType(PrimitiveDatatype.INTEGER), "A DecimalType subclass must not be recognised as INTEGER."), () -> assertFalse(accessorWrapping(customString).isType(PrimitiveDatatype.CODE), "A StringType subclass must not be recognised as CODE."));
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("isType() is idempotent and independent for interleaved queries")
    void test_IsType_IdempotentAndIndependentForInterleavedQueries() {
        // given
        final var accessor = accessorWrapping(new StringType("abc"));
        final var otherAccessor = accessorWrapping(new StringType("xyz"));
        // when / then: repeating the same query yields a stable result and earlier mismatches do not
        // poison later matches
        assertAll(() -> assertTrue(accessor.isType(PrimitiveDatatype.STRING)), () -> assertTrue(accessor.isType(PrimitiveDatatype.STRING)), () -> assertFalse(accessor.isType(PrimitiveDatatype.INTEGER)), () -> assertTrue(accessor.isType(PrimitiveDatatype.STRING)), () -> assertFalse(accessor.isType(PrimitiveDatatype.INTEGER)), // two distinct accessor instances do not interfere with each other
        () -> assertTrue(otherAccessor.isType(PrimitiveDatatype.STRING)), () -> assertTrue(accessor.isType(PrimitiveDatatype.STRING)));
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("isType() never mutates the wrapped primitive")
    void test_IsType_DoesNotMutateTheWrappedPrimitive() {
        // given
        final StringType value = new StringType("abc");
        final var accessor = accessorWrapping(value);
        // when
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        // then: the wrapped payload is untouched (read only predicate)
        assertEquals("abc", value.getValue(), "isType() must not modify the wrapped primitive.");
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("isType() does not break the value based equality contract")
    void test_IsType_DoesNotAffectValueBasedEquality() {
        // given: two accessors wrapping equal values
        final var first = accessorWrapping(new StringType("same"));
        final var second = accessorWrapping(new StringType("same"));
        final boolean equalsBefore = first.equals(second);
        final int firstHashBefore = first.hashCode();
        final int secondHashBefore = second.hashCode();
        // when
        assertTrue(first.isType(PrimitiveDatatype.STRING));
        assertTrue(second.isType(PrimitiveDatatype.STRING));
        // then: the (Lombok generated) equality contract is unaffected by the predicate
        assertEquals(equalsBefore, first.equals(second), "isType() must not change the equality relation.");
        assertEquals(firstHashBefore, first.hashCode());
        assertEquals(secondHashBefore, second.hashCode());
        if (first.equals(second)) {
            assertEquals(first.hashCode(), second.hashCode(), "Equal objects must share a hash code.");
        }
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("the @XSlf4j entry/exit tracing is transparent for the predicate result")
    void test_IsType_TracingIsTransparentForTheResult() {
        // given: successful path (logger.entry(...) + logger.exit(result))
        final var uriAccessor = accessorWrapping(new UriType("http://example.org"));
        // when / then: the returned boolean is unaffected by the tracing instrumentation
        assertTrue(uriAccessor.isType(PrimitiveDatatype.URI));
        assertTrue(uriAccessor.isType(PrimitiveDatatype.URI));
        final var booleanAccessor = accessorWrapping(new BooleanType(false));
        assertTrue(booleanAccessor.isType(PrimitiveDatatype.BOOLEAN));
        // given: failing path - the exception short circuits the method before logger.exit(...)
        final PrimitiveDatatype unsupported = createForeignDatatype();
        Assumptions.assumeTrue(unsupported != null, "Cannot fabricate an unsupported PrimitiveDatatype constant on this JVM.");
        final var failingAccessor = accessorWrapping(new UriType("http://example.org"));
        // when / then
        assertThrows(IllegalArgumentException.class, () -> failingAccessor.isType(unsupported));
        assertTrue(failingAccessor.isType(PrimitiveDatatype.URI), "The accessor must stay usable after a failed call.");
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("a datatype constant which is not the very same object falls through to the default branch")
    void test_IsType_ForeignEnumConstantFallsThroughToDefaultBranch() {
        // given: a PrimitiveDatatype instance which is not one of the locally loaded constants
        // (equivalent to a constant loaded by a second class loader)
        final PrimitiveDatatype foreignConstant = createForeignDatatype();
        Assumptions.assumeTrue(foreignConstant != null, "Cannot fabricate a foreign PrimitiveDatatype constant on this JVM.");
        final var accessor = accessorWrapping(new StringType("abc"));
        // when / then: the enhanced switch compares enum constants by identity, therefore the
        // seemingly supported datatype is rejected by the default branch
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> accessor.isType(foreignConstant));
        assertTrue(exception.getMessage().contains(UNSUPPORTED_MESSAGE_FRAGMENT), () -> "Unexpected message: " + exception.getMessage());
        // and: neither the failure nor the foreign constant corrupts the accessor
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
        // a second foreign instance behaves identically (no caching of the outcome)
        final PrimitiveDatatype secondForeignConstant = createForeignDatatype();
        Assumptions.assumeTrue(secondForeignConstant != null, "Cannot fabricate a foreign PrimitiveDatatype constant on this JVM.");
        assertThrows(IllegalArgumentException.class, () -> accessor.isType(secondForeignConstant));
        verifyNoInteractions(this.cache);
    }
}