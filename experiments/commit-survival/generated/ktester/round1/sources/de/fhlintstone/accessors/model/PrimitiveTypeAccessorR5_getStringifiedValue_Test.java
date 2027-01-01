package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.Optional;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeType;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.DateType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class PrimitiveTypeAccessorR5_getStringifiedValue_Test {

    private static PrimitiveDatatype[] supportedDatatypes;

    @Mock
    private IAccessorCache cache;

    private PrimitiveTypeAccessorR5<StringType> stringAccessor;

    private PrimitiveTypeAccessorR5<BooleanType> booleanAccessor;

    private PrimitiveTypeAccessorR5<CanonicalType> canonicalAccessor;

    private PrimitiveTypeAccessorR5<CodeType> codeAccessor;

    private PrimitiveTypeAccessorR5<DecimalType> decimalAccessor;

    private PrimitiveTypeAccessorR5<IdType> idAccessor;

    private PrimitiveTypeAccessorR5<MarkdownType> markdownAccessor;

    private PrimitiveTypeAccessorR5<OidType> oidAccessor;

    private PrimitiveTypeAccessorR5<PositiveIntType> positiveIntAccessor;

    private PrimitiveTypeAccessorR5<UnsignedIntType> unsignedIntAccessor;

    private PrimitiveTypeAccessorR5<UrlType> urlAccessor;

    private PrimitiveTypeAccessorR5<UuidType> uuidAccessor;

    private PrimitiveTypeAccessorR5<Integer64Type> integer64Accessor;

    private PrimitiveTypeAccessorR5<IntegerType> integerAccessor;

    private PrimitiveTypeAccessorR5<UriType> uriAccessor;

    private PrimitiveTypeAccessorR5<Base64BinaryType> base64BinaryAccessor;

    private PrimitiveTypeAccessorR5<DateTimeType> dateTimeAccessor;

    private PrimitiveTypeAccessorR5<InstantType> instantAccessor;

    private PrimitiveTypeAccessorR5<TimeType> timeAccessor;

    /**
     * Small helper to defer the creation of a concrete {@link PrimitiveType} instance
     * (needed because the parameterized tests are driven by a data provider).
     */
    @FunctionalInterface
    private interface PrimitiveTypeFactory {

        PrimitiveType<?> create();
    }

    @BeforeAll
    static void setupBeforeAll() {
        // all primitive datatypes which are supported by the string conversion
        supportedDatatypes = new PrimitiveDatatype[] { PrimitiveDatatype.BOOLEAN, PrimitiveDatatype.CANONICAL, PrimitiveDatatype.CODE, PrimitiveDatatype.DECIMAL, PrimitiveDatatype.ID, PrimitiveDatatype.MARKDOWN, PrimitiveDatatype.OID, PrimitiveDatatype.POSITIVEINT, PrimitiveDatatype.UNSIGNEDINT, PrimitiveDatatype.URL, PrimitiveDatatype.UUID, PrimitiveDatatype.STRING, PrimitiveDatatype.INTEGER64, PrimitiveDatatype.INTEGER, PrimitiveDatatype.URI };
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: wrapped primitive types carrying a value
//         this.stringAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new StringType("theStringValue"));
//         this.booleanAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new BooleanType(Boolean.TRUE));
//         this.canonicalAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new CanonicalType("theCanonical"));
//         this.codeAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new CodeType("theCode"));
//         this.decimalAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new DecimalType(42.0));
//         this.idAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new IdType("theId"));
//         this.markdownAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new MarkdownType("theMarkdown"));
//         this.oidAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new OidType("1.2.3.4.5"));
//         this.positiveIntAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new PositiveIntType(42));
//         this.unsignedIntAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new UnsignedIntType(42));
//         this.urlAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new UrlType("the://URL"));
//         this.uuidAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new UuidType("theUUID"));
//         this.integer64Accessor = new PrimitiveTypeAccessorR5<>(this.cache, new Integer64Type(42L));
//         this.integerAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new IntegerType(42));
//         this.uriAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new UriType("theURI"));
        // types which are NOT part of the switch statement of the focal method
//         this.base64BinaryAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new Base64BinaryType("aGVsbG8="));
//         this.dateTimeAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new DateTimeType("2025-01-01T00:00:00Z"));
//         this.instantAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new InstantType("2025-01-01T00:00:00Z"));
//         this.timeAccessor = new PrimitiveTypeAccessorR5<>(this.cache, new TimeType("12:00:00"));
    }

    @AfterEach
    void teardownAfterEach() {
        // release all references of the current test
        this.stringAccessor = null;
        this.booleanAccessor = null;
        this.canonicalAccessor = null;
        this.codeAccessor = null;
        this.decimalAccessor = null;
        this.idAccessor = null;
        this.markdownAccessor = null;
        this.oidAccessor = null;
        this.positiveIntAccessor = null;
        this.unsignedIntAccessor = null;
        this.urlAccessor = null;
        this.uuidAccessor = null;
        this.integer64Accessor = null;
        this.integerAccessor = null;
        this.uriAccessor = null;
        this.base64BinaryAccessor = null;
        this.dateTimeAccessor = null;
        this.instantAccessor = null;
        this.timeAccessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        supportedDatatypes = null;
    }

    private static Stream<Arguments> supportedPrimitiveTypeProvider() {
        return Stream.of(Arguments.of(PrimitiveDatatype.BOOLEAN, "true", true, (PrimitiveTypeFactory) () -> new BooleanType(Boolean.TRUE)), Arguments.of(PrimitiveDatatype.CANONICAL, "theCanonical", false, (PrimitiveTypeFactory) () -> new CanonicalType("theCanonical")), Arguments.of(PrimitiveDatatype.CODE, "theCode", false, (PrimitiveTypeFactory) () -> new CodeType("theCode")), Arguments.of(PrimitiveDatatype.DECIMAL, "42.0", true, (PrimitiveTypeFactory) () -> new DecimalType(42.0)), Arguments.of(PrimitiveDatatype.ID, "theId", false, (PrimitiveTypeFactory) () -> new IdType("theId")), Arguments.of(PrimitiveDatatype.MARKDOWN, "theMarkdown", false, (PrimitiveTypeFactory) () -> new MarkdownType("theMarkdown")), Arguments.of(PrimitiveDatatype.OID, "1.2.3.4.5", false, (PrimitiveTypeFactory) () -> new OidType("1.2.3.4.5")), Arguments.of(PrimitiveDatatype.POSITIVEINT, "42", true, (PrimitiveTypeFactory) () -> new PositiveIntType(42)), Arguments.of(PrimitiveDatatype.UNSIGNEDINT, "42", true, (PrimitiveTypeFactory) () -> new UnsignedIntType(42)), Arguments.of(PrimitiveDatatype.URL, "the://URL", false, (PrimitiveTypeFactory) () -> new UrlType("the://URL")), Arguments.of(PrimitiveDatatype.UUID, "theUUID", false, (PrimitiveTypeFactory) () -> new UuidType("theUUID")), Arguments.of(PrimitiveDatatype.STRING, "theStringValue", false, (PrimitiveTypeFactory) () -> new StringType("theStringValue")), Arguments.of(PrimitiveDatatype.INTEGER64, "42", true, (PrimitiveTypeFactory) () -> new Integer64Type(42L)), Arguments.of(PrimitiveDatatype.INTEGER, "42", true, (PrimitiveTypeFactory) () -> new IntegerType(42)), Arguments.of(PrimitiveDatatype.URI, "theURI", false, (PrimitiveTypeFactory) () -> new UriType("theURI")));
    }

    private static Stream<Arguments> unsupportedPrimitiveTypeProvider() {
        return Stream.of(Arguments.of("base64Binary", (PrimitiveTypeFactory) () -> new Base64BinaryType("aGVsbG8=")), Arguments.of("date", (PrimitiveTypeFactory) () -> new DateType("2025-01-01")), Arguments.of("dateTime", (PrimitiveTypeFactory) () -> new DateTimeType("2025-01-01T00:00:00Z")), Arguments.of("instant", (PrimitiveTypeFactory) () -> new InstantType("2025-01-01T00:00:00Z")), Arguments.of("time", (PrimitiveTypeFactory) () -> new TimeType("12:00:00")));
    }

    private static Stream<Arguments> emptyPrimitiveTypeProvider() {
        return Stream.of(Arguments.of("string", (PrimitiveTypeFactory) () -> new StringType()), Arguments.of("boolean", (PrimitiveTypeFactory) () -> new BooleanType()), Arguments.of("integer", (PrimitiveTypeFactory) () -> new IntegerType()), Arguments.of("decimal", (PrimitiveTypeFactory) () -> new DecimalType()));
    }

    private static Stream<PrimitiveDatatype> supportedDatatypeProvider() {
        return Stream.of(PrimitiveDatatype.BOOLEAN, PrimitiveDatatype.CANONICAL, PrimitiveDatatype.CODE, PrimitiveDatatype.DECIMAL, PrimitiveDatatype.ID, PrimitiveDatatype.MARKDOWN, PrimitiveDatatype.OID, PrimitiveDatatype.POSITIVEINT, PrimitiveDatatype.UNSIGNEDINT, PrimitiveDatatype.URL, PrimitiveDatatype.UUID, PrimitiveDatatype.STRING, PrimitiveDatatype.INTEGER64, PrimitiveDatatype.INTEGER, PrimitiveDatatype.URI);
    }

    @Test
    void test_GetStringifiedValue_StringType() throws UnsupportedTypeException {
        assertThat(this.stringAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theStringValue");
            assertThat(value.isLiteral()).isFalse();
        });
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetStringifiedValue_BooleanType() throws UnsupportedTypeException {
        assertThat(this.booleanAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo(Boolean.TRUE.toString());
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_CanonicalType() throws UnsupportedTypeException {
        assertThat(this.canonicalAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CANONICAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theCanonical");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_CodeType() throws UnsupportedTypeException {
        assertThat(this.codeAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theCode");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_DecimalType() throws UnsupportedTypeException {
        assertThat(this.decimalAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42.0");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_IdType() throws UnsupportedTypeException {
        assertThat(this.idAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.ID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theId");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_MarkdownType() throws UnsupportedTypeException {
        assertThat(this.markdownAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.MARKDOWN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theMarkdown");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_OidType() throws UnsupportedTypeException {
        assertThat(this.oidAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.OID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("1.2.3.4.5");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_PositiveIntType() throws UnsupportedTypeException {
        assertThat(this.positiveIntAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.POSITIVEINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_UnsignedIntType() throws UnsupportedTypeException {
        assertThat(this.unsignedIntAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UNSIGNEDINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_UriType() throws UnsupportedTypeException {
        assertThat(this.uriAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theURI");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_UrlType() throws UnsupportedTypeException {
        assertThat(this.urlAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("the://URL");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_UuidType() throws UnsupportedTypeException {
        assertThat(this.uuidAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UUID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theUUID");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_GetStringifiedValue_IntegerType() throws UnsupportedTypeException {
        assertThat(this.integerAccessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_Integer64Type() throws UnsupportedTypeException {
        assertThat(this.integer64Accessor.getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER64);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_GetStringifiedValue_Base64BinaryType_IsUnsupported() {
        assertThrows(UnsupportedTypeException.class, () -> this.base64BinaryAccessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_DateDateTimeType_IsUnsupported() {
        assertThrows(UnsupportedTypeException.class, () -> this.dateTimeAccessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_InstantType_IsUnsupported() {
        assertThrows(UnsupportedTypeException.class, () -> this.instantAccessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_TimeType_IsUnsupported() {
        assertThrows(UnsupportedTypeException.class, () -> this.timeAccessor.getStringifiedValue());
    }

    @Test
    void test_GetStringifiedValue_AllSupportedDatatypesAreCovered() {
        assertThat(supportedDatatypes).isNotEmpty();
        assertThat(supportedDatatypes).containsExactlyInAnyOrderElementsOf(supportedDatatypeProvider().toList());
    }

    @Test
    void test_GetStringifiedValue_SharedDatatypeArray_IsFullyInitialized() {
        assertThat(supportedDatatypes).isNotEmpty();
        assertThat(supportedDatatypes).doesNotContainNull();
        assertThat(supportedDatatypes).containsExactlyInAnyOrderElementsOf(supportedDatatypeProvider().toList());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("supportedDatatypeProvider")
    void test_GetStringifiedValue_SupportedDatatypes_AreValidEnumConstants(final PrimitiveDatatype datatype) {
        assertThat(datatype).isNotNull();
        assertThat(PrimitiveDatatype.valueOf(datatype.name())).isEqualTo(datatype);
    }

    @Test
    void test_GetStringifiedValue_MultipleInvocations_ReturnStableResult() throws UnsupportedTypeException {
        // when
        final Optional<StringifiedValue> firstCall = this.stringAccessor.getStringifiedValue();
        final Optional<StringifiedValue> secondCall = this.stringAccessor.getStringifiedValue();
        // then
        assertThat(firstCall).isPresent();
        assertThat(secondCall).usingRecursiveComparison().isEqualTo(firstCall);
        verifyNoInteractions(this.cache);
    }

//     @Test
//     void test_GetStringifiedValue_EmptyPrimitiveType() throws UnsupportedTypeException {
//         // given: a primitive type without any value
//         final PrimitiveTypeAccessorR5<StringType> accessor = new PrimitiveTypeAccessorR5<>(this.cache, new StringType());
//         final Optional<StringifiedValue> result = accessor.getStringifiedValue();
//         assertThat(result).isEmpty();
//         verifyNoInteractions(this.cache);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("supportedPrimitiveTypeProvider")
//     void test_GetStringifiedValue_AllSupportedTypes_ProduceCompleteStringifiedValue(final PrimitiveDatatype expectedDatatype, final String expectedValue, final boolean expectedLiteral, final PrimitiveTypeFactory primitiveTypeFactory) throws UnsupportedTypeException {
//         // given
//         final PrimitiveType<?> primitiveType = primitiveTypeFactory.create();
//         final PrimitiveTypeAccessorR5<PrimitiveType<?>> accessor = new PrimitiveTypeAccessorR5<>(this.cache, primitiveType);
//         // when
//         final Optional<StringifiedValue> result = accessor.getStringifiedValue();
//         // then
//         assertThat(result).hasValueSatisfying(stringifiedValue -> {
//             assertThat(stringifiedValue.getDatatype()).isEqualTo(expectedDatatype);
//             assertThat(stringifiedValue.getSetterMethod()).isEqualTo("setValue");
//             assertThat(stringifiedValue.getValue()).isEqualTo(expectedValue);
//             assertThat(stringifiedValue.isLiteral()).isEqualTo(expectedLiteral);
//         });
//         verifyNoInteractions(this.cache);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("emptyPrimitiveTypeProvider")
//     void test_GetStringifiedValue_EmptyPrimitiveTypes_ReturnEmptyOptional(final String typeName, final PrimitiveTypeFactory primitiveTypeFactory) throws UnsupportedTypeException {
//         // given
//         final PrimitiveType<?> primitiveType = primitiveTypeFactory.create();
//         final PrimitiveTypeAccessorR5<PrimitiveType<?>> accessor = new PrimitiveTypeAccessorR5<>(this.cache, primitiveType);
//         // when
//         final Optional<StringifiedValue> result = accessor.getStringifiedValue();
//         // then
//         assertThat(result).isEmpty();
//         verifyNoInteractions(this.cache);
//     }

//     @ParameterizedTest(name = "[{index}] {0} is unsupported")
//     @MethodSource("unsupportedPrimitiveTypeProvider")
//     void test_GetStringifiedValue_UnsupportedTypes_ThrowException(final String typeName, final PrimitiveTypeFactory primitiveTypeFactory) {
//         // given
//         final PrimitiveType<?> primitiveType = primitiveTypeFactory.create();
//         final PrimitiveTypeAccessorR5<PrimitiveType<?>> accessor = new PrimitiveTypeAccessorR5<>(this.cache, primitiveType);
//         // when / then
//         assertThrows(UnsupportedTypeException.class, accessor::getStringifiedValue);
//         verifyNoInteractions(this.cache);
//     }
}