package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import java.lang.reflect.Field;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.TimeType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import de.fhlintstone.accessors.UnsupportedTypeException;

@ExtendWith(MockitoExtension.class)
class PrimitiveTypeAccessorR4_getStringifiedValue_Test {

    /**
     * external dependency of the class under test (injected as mock)
     */
    @Mock
    private IAccessorCache cache;

    @BeforeEach
    void setupBeforeEach() {
        // the mock above is created/injected by the Mockito extension before each test,
        // so every test starts with a fresh, behaviour-unconfigured accessor cache
        assertThat(this.cache).isNotNull();
    }

    // ----------------------------------------------------------------------------------------
    private <T> PrimitiveTypeAccessorR4<T> accessorFor(final PrimitiveType<T> wrappedValue) {
        return new PrimitiveTypeAccessorR4<>(this.cache, wrappedValue);
    }

    /**
     * Reflection helper: replaces the (private, inherited) wrapped primitive of an already created
     * accessor. Required to simulate a primitive reference that becomes {@code null} after
     * construction (the accessor must not be touched via private fields directly).
     */
    private void replaceWrappedPrimitive(final PrimitiveTypeAccessorR4<?> accessor, final PrimitiveType<?> replacement) throws Exception {
        for (Class<?> type = accessor.getClass(); type != null; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField("primitiveType");
                field.setAccessible(true);
                field.set(accessor, replacement);
                return;
            } catch (final NoSuchFieldException ignored) {
                // the field is declared in one of the super classes - keep searching upwards
            }
        }
        throw new IllegalStateException("No field 'primitiveType' found in the hierarchy of " + accessor.getClass());
    }

    static Stream<Arguments> emptyPrimitiveTypes() {
        return Stream.of(Arguments.of("StringType without any value", (Supplier<PrimitiveType<?>>) () -> new StringType()), Arguments.of("StringType explicitly set to an empty string", (Supplier<PrimitiveType<?>>) () -> new StringType("")), Arguments.of("BooleanType without any value", (Supplier<PrimitiveType<?>>) () -> new BooleanType()), Arguments.of("IntegerType without any value", (Supplier<PrimitiveType<?>>) () -> new IntegerType()), Arguments.of("DecimalType without any value", (Supplier<PrimitiveType<?>>) () -> new DecimalType()));
    }

    static Stream<Arguments> booleanValues() {
        return Stream.of(Arguments.of(true, "true"), Arguments.of(false, "false"));
    }

    static Stream<Arguments> stringValues() {
        return Stream.of(Arguments.of("hello world", "hello world"), Arguments.of("  spaces & <special> chars éü\n", "  spaces & <special> chars éü\n"));
    }

    static Stream<Arguments> integerValues() {
        return Stream.of(Arguments.of(new IntegerType(42), "42"), Arguments.of(new IntegerType(-7), "-7"), Arguments.of(new IntegerType(0), "0"), Arguments.of(new IntegerType("007"), "7"));
    }

    static Stream<Arguments> decimalValues() {
        return Stream.of(Arguments.of(new DecimalType("1.5"), "1.5"), Arguments.of(new DecimalType("0.0"), "0.0"), Arguments.of(new DecimalType("1E2"), "1E+2"));
    }

    static Stream<Arguments> positiveIntValues() {
        return Stream.of(Arguments.of(new PositiveIntType(1), "1"), Arguments.of(new PositiveIntType(Integer.MAX_VALUE), "2147483647"));
    }

    static Stream<Arguments> unsignedIntValues() {
        return Stream.of(Arguments.of(new UnsignedIntType(0L), "0"), Arguments.of(new UnsignedIntType(4294967295L), "4294967295"));
    }

    static Stream<Arguments> codeValues() {
        return Stream.of(Arguments.of("active", "active"), Arguments.of("#", "#"));
    }

    static Stream<Arguments> uriValues() {
        return Stream.of(Arguments.of("Patient/123", "Patient/123"), Arguments.of("urn:oid:1.2.3.4", "urn:oid:1.2.3.4"));
    }

//     static Stream<Arguments> unsupportedPrimitiveTypes() {
//         return Stream.of(Arguments.of("DateType", (Supplier<PrimitiveType<?>>) () -> new DateType("2023-01-31")), Arguments.of("DateTimeType", (Supplier<PrimitiveType<?>>) () -> new DateTimeType("2023-01-31T10:15:30+01:00")), Arguments.of("InstantType", (Supplier<PrimitiveType<?>>) () -> new InstantType("2023-01-31T09:15:30Z")), Arguments.of("TimeType", (Supplier<PrimitiveType<?>>) () -> new TimeType("10:15:30")), Arguments.of("Base64BinaryType", (Supplier<PrimitiveType<?>>) () -> new Base64BinaryType("Zm9vYmFy")), Arguments.of("unknown PrimitiveType subclass", (Supplier<PrimitiveType<?>>) () -> new PrimitiveType<String>("unsupported-value") {
//         }));
//     }

    static Stream<Arguments> emptyUnsupportedPrimitiveTypes() {
        return Stream.of(Arguments.of("DateType without value", (Supplier<PrimitiveType<?>>) DateType::new), Arguments.of("DateTimeType without value", (Supplier<PrimitiveType<?>>) DateTimeType::new), Arguments.of("InstantType without value", (Supplier<PrimitiveType<?>>) InstantType::new), Arguments.of("TimeType without value", (Supplier<PrimitiveType<?>>) TimeType::new), Arguments.of("Base64BinaryType with empty string", (Supplier<PrimitiveType<?>>) () -> new Base64BinaryType("")));
    }

    static Stream<Arguments> blankTextPrimitives() {
        return Stream.of(Arguments.of("StringType with whitespace only", (Supplier<PrimitiveType<?>>) () -> new StringType("   ")), Arguments.of("CodeType with tab/newline only", (Supplier<PrimitiveType<?>>) () -> new CodeType("\t\n")), Arguments.of("UriType with a single space", (Supplier<PrimitiveType<?>>) () -> new UriType(" ")));
    }

    @Test
    void test_getStringifiedValue_NoValue_PresentEmpty() {
        final var wrappedValue = new StringType();
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).isEmpty();
    }

    @Test
    void test_getStringifiedValue_BooleanType() {
        final var wrappedValue = new BooleanType(true);
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("true");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_getStringifiedValue_CanonicalType() {
        final var wrappedValue = new CanonicalType("theCanonical");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CANONICAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theCanonical");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_CodeType() {
        final var wrappedValue = new CodeType("theCode");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theCode");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_DecimalType() {
        final var wrappedValue = new DecimalType(new BigDecimal("42.0"));
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42.0");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_getStringifiedValue_IdType() {
        final var wrappedValue = new IdType("theId");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.ID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theId");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_IntegerType() {
        final var wrappedValue = new IntegerType(42);
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_getStringifiedValue_MarkdownType() {
        final var wrappedValue = new MarkdownType("theMarkdown");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.MARKDOWN);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theMarkdown");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_OidType() {
        final var wrappedValue = new OidType("theOID");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.OID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theOID");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_PositiveIntType() {
        final var wrappedValue = new PositiveIntType(42);
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.POSITIVEINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_getStringifiedValue_StringType() {
        final var wrappedValue = new StringType("theString");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theString");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_UnsignedIntType() {
        final var wrappedValue = new UnsignedIntType(42);
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UNSIGNEDINT);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("42");
            assertThat(value.isLiteral()).isTrue();
        });
    }

    @Test
    void test_getStringifiedValue_UriType() {
        final var wrappedValue = new UriType("theURI");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theURI");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_UrlType() {
        final var wrappedValue = new UrlType("the://URL");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.URL);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("the://URL");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    @Test
    void test_getStringifiedValue_UuidType() {
        final var wrappedValue = new UuidType("theUUID");
        assertThat(this.accessorFor(wrappedValue).getStringifiedValue()).hasValueSatisfying(value -> {
            assertThat(value.getDatatype()).isEqualTo(PrimitiveDatatype.UUID);
            assertThat(value.getSetterMethod()).isEqualTo("setValue");
            assertThat(value.getValue()).isEqualTo("theUUID");
            assertThat(value.isLiteral()).isFalse();
        });
    }

    /**
     * A primitive without a value must short-circuit at the {@code isEmpty()} guard and return an
     * empty Optional - no StringifiedValue is built and no NPE is produced by
     * {@code getValue().toString()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyPrimitiveTypes")
    void testGetStringifiedValueWithEmptyPrimitiveTypes(final String description, final Supplier<PrimitiveType<?>> primitiveType) throws UnsupportedTypeException {
        assertThat(this.accessorFor(primitiveType.get()).getStringifiedValue()).isEmpty();
    }

    /**
     * A populated BooleanType is mapped to PrimitiveDatatype.BOOLEAN; the boolean value is
     * rendered via toString(). 'false' is a legitimate (non-empty) value.
     */
    @ParameterizedTest(name = "[{index}] BooleanType({0}) -> \"{1}\"")
    @MethodSource("booleanValues")
    void testGetStringifiedValueForBooleanType(final boolean value, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(new BooleanType(value)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isTrue();
        });
    }

    /**
     * A plain string primitive maps to PrimitiveDatatype.STRING and is flagged as non-literal.
     * The raw text is passed through verbatim (no trimming, escaping or encoding).
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("stringValues")
    void testGetStringifiedValueWithStringType(final String raw, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(new StringType(raw)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    /**
     * Integers map to PrimitiveDatatype.INTEGER with literal=true. The parsed numeric value is
     * re-rendered by toString(), therefore leading zeros are normalized away.
     */
    @ParameterizedTest(name = "[{index}] IntegerType -> \"{1}\"")
    @MethodSource("integerValues")
    void testGetStringifiedValueForIntegerType(final IntegerType primitiveType, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(primitiveType).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isTrue();
        });
    }

    /**
     * Decimals map to PrimitiveDatatype.DECIMAL with literal=true. The value stems from the parsed
     * BigDecimal, hence the canonical BigDecimal form (e.g. "1E+2") is used.
     */
    @ParameterizedTest(name = "[{index}] DecimalType -> \"{1}\"")
    @MethodSource("decimalValues")
    void testGetStringifiedValueForDecimalType(final DecimalType primitiveType, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(primitiveType).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isTrue();
        });
    }

    /**
     * Positive integers map to PrimitiveDatatype.POSITIVEINT with literal=true, also at the
     * upper boundary (no overflow/truncation).
     */
    @ParameterizedTest(name = "[{index}] PositiveIntType -> \"{1}\"")
    @MethodSource("positiveIntValues")
    void testGetStringifiedValueForPositiveIntType(final PositiveIntType primitiveType, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(primitiveType).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.POSITIVEINT);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isTrue();
        });
    }

    /**
     * Unsigned integers map to PrimitiveDatatype.UNSIGNEDINT with literal=true; the maximum
     * unsigned value is rendered exactly as decimal string.
     */
    @ParameterizedTest(name = "[{index}] UnsignedIntType -> \"{1}\"")
    @MethodSource("unsignedIntValues")
    void testGetStringifiedValueForUnsignedIntType(final UnsignedIntType primitiveType, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(primitiveType).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.UNSIGNEDINT);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isTrue();
        });
    }

    @Test
    void testGetStringifiedValueForCanonicalType() throws UnsupportedTypeException {
        final var canonical = "http://hl7.org/fhir/StructureDefinition/Patient";
        assertThat(this.accessorFor(new CanonicalType(canonical)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.CANONICAL);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(canonical);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    /**
     * CodeType maps to PrimitiveDatatype.CODE; the raw code text is returned verbatim without any
     * syntax validation (even a single special character is accepted).
     */
    @ParameterizedTest(name = "[{index}] CodeType(\"{0}\")")
    @MethodSource("codeValues")
    void testGetStringifiedValueForCodeType(final String raw, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(new CodeType(raw)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    @Test
    void testGetStringifiedValueForIdType() throws UnsupportedTypeException {
        // a plain id maps to PrimitiveDatatype.ID (the IdType arm precedes the StringType arm)
        assertThat(this.accessorFor(new IdType("123")).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.ID);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo("123");
            assertThat(stringified.isLiteral()).isFalse();
        });
        // composite id: only the id component (not the resource/history path) is stringified
        assertThat(this.accessorFor(new IdType("Patient/123/_history/2")).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.ID);
            assertThat(stringified.getValue()).isEqualTo("123");
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    @Test
    void testGetStringifiedValueForMarkdownType() throws UnsupportedTypeException {
        final var markdown = "# Title\nSome **bold** text";
        assertThat(this.accessorFor(new MarkdownType(markdown)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.MARKDOWN);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(markdown);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    @Test
    void testGetStringifiedValueForOidType() throws UnsupportedTypeException {
        final var oid = "2.16.840.1.113883.3.123";
        assertThat(this.accessorFor(new OidType(oid)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.OID);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(oid);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    @Test
    void testGetStringifiedValueForUrlType() throws UnsupportedTypeException {
        final var url = "https://example.org/fhir/Patient/1/_history/1";
        assertThat(this.accessorFor(new UrlType(url)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.URL);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(url);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    @Test
    void testGetStringifiedValueForUuidType() throws UnsupportedTypeException {
        final var uuid = "fc276bac-e6bc-4b8f-a7db-bf7f5f5bd07a";
        assertThat(this.accessorFor(new UuidType(uuid)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.UUID);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(uuid);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    /**
     * UriType maps to PrimitiveDatatype.URI (distinct from URL and from OID) and is returned
     * verbatim - no re-classification happens.
     */
    @ParameterizedTest(name = "[{index}] UriType(\"{0}\")")
    @MethodSource("uriValues")
    void testGetStringifiedValueForUriType(final String raw, final String expected) throws UnsupportedTypeException {
        assertThat(this.accessorFor(new UriType(raw)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getValue()).isEqualTo(expected);
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    /**
     * Temporal/binary primitives (and any unknown primitive subtype) are not handled by the
     * switch and must fall into the default branch, raising an UnsupportedTypeException created
     * via {@code UnsupportedTypeException.forStringConversion(...)}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedPrimitiveTypes")
    void testGetStringifiedValueThrowsUnsupportedTypeException(final String description, final Supplier<PrimitiveType<?>> primitiveType) {
        final var accessor = this.accessorFor(primitiveType.get());
        final var exception = catchThrowableOfType(accessor::getStringifiedValue, UnsupportedTypeException.class);
        assertThat(exception).isNotNull();
        assertThat(exception).isInstanceOf(UnsupportedTypeException.class);
    }

    @Test
    void testGetStringifiedValueConsistentSetterMethodAndIdempotency() throws UnsupportedTypeException {
        final var accessor = this.accessorFor(new StringType("abc"));
        // first invocation
        final var first = accessor.getStringifiedValue();
        // second invocation on the very same instance (the method must be side effect free)
        final var second = accessor.getStringifiedValue();
        assertThat(first).isPresent();
        assertThat(second).isPresent();
        assertThat(second.get().getDatatype()).isEqualTo(first.get().getDatatype());
        assertThat(second.get().getValue()).isEqualTo(first.get().getValue());
        assertThat(second.get().isLiteral()).isEqualTo(first.get().isLiteral());
        assertThat(first.get().getSetterMethod()).isEqualTo("setValue");
        assertThat(second.get().getSetterMethod()).isEqualTo("setValue");
    }

    @Test
    void testGetStringifiedValueAppliesSharedSetterMethodAcrossDatatypes() throws UnsupportedTypeException {
        // numeric/boolean datatypes are literals ...
        assertThat(this.accessorFor(new IntegerType(5)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(stringified.getValue()).isEqualTo("5");
            assertThat(stringified.isLiteral()).isTrue();
        });
        assertThat(this.accessorFor(new BooleanType(true)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
            assertThat(stringified.getValue()).isEqualTo("true");
            assertThat(stringified.isLiteral()).isTrue();
        });
        // ... while textual datatypes are not
        assertThat(this.accessorFor(new UriType("Patient/1")).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getSetterMethod()).isEqualTo("setValue");
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
            assertThat(stringified.getValue()).isEqualTo("Patient/1");
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    /**
     * Proves the ordering guard vs. switch: an unsupported datatype without a value short-circuits
     * at isEmpty() and therefore never reaches the default branch (no exception!).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyUnsupportedPrimitiveTypes")
    void testGetStringifiedValueWithEmptyUnsupportedPrimitiveTypes(final String description, final Supplier<PrimitiveType<?>> primitiveType) throws UnsupportedTypeException {
        assertThat(this.accessorFor(primitiveType.get()).getStringifiedValue()).isEmpty();
    }

    @Test
    void testGetStringifiedValueWithNullPrimitiveReference() {
        // precondition violation: the wrapped primitive is dereferenced immediately,
        // therefore a null primitive surfaces as a NullPointerException
        assertThatThrownBy(() -> this.accessorFor(null).getStringifiedValue()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void testGetStringifiedValueWithNullPrimitiveReferenceAfterReset() throws Exception {
        final var accessor = this.accessorFor(new StringType("abc"));
        // first invocation is satisfied ...
        assertThat(accessor.getStringifiedValue()).isPresent();
        // ... resetting the wrapped primitive to null makes the next invocation fail with an NPE,
        // i.e. nothing is cached/stale
        this.replaceWrappedPrimitive(accessor, null);
        assertThatThrownBy(accessor::getStringifiedValue).isInstanceOf(NullPointerException.class);
    }

    @Test
    void testGetStringifiedValueResolvesSubclassesToParentDatatype() {
        // a subclass of a *supported* primitive resolves to the parent datatype
        final var stringSubclass = new StringType("subclass-value") {
        };
        assertThat(this.accessorFor(stringSubclass).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
            assertThat(stringified.getValue()).isEqualTo("subclass-value");
            assertThat(stringified.isLiteral()).isFalse();
        });
        final var integerSubclass = new IntegerType(17) {
        };
        assertThat(this.accessorFor(integerSubclass).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
            assertThat(stringified.getValue()).isEqualTo("17");
            assertThat(stringified.isLiteral()).isTrue();
        });
        // a subclass whose parent is *unsupported* still fails loudly
        final var dateSubclass = new DateType("2023-01-31") {
        };
        assertThat(catchThrowableOfType(() -> this.accessorFor(dateSubclass).getStringifiedValue(), UnsupportedTypeException.class)).isNotNull();
    }

    @Test
    void testGetStringifiedValuePerformsNoSemanticValidation() throws UnsupportedTypeException {
        // out-of-domain positiveInt is rendered verbatim
        assertThat(this.accessorFor(new PositiveIntType(-1)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.POSITIVEINT);
            assertThat(stringified.getValue()).isEqualTo("-1");
            assertThat(stringified.isLiteral()).isTrue();
        });
        // out-of-domain unsignedInt is rendered verbatim
        assertThat(this.accessorFor(new UnsignedIntType(-1L)).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.UNSIGNEDINT);
            assertThat(stringified.getValue()).isEqualTo("-1");
            assertThat(stringified.isLiteral()).isTrue();
        });
        // malformed uuid text is passed through unchanged
        assertThat(this.accessorFor(new UuidType("not-a-uuid")).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.UUID);
            assertThat(stringified.getValue()).isEqualTo("not-a-uuid");
            assertThat(stringified.isLiteral()).isFalse();
        });
    }

    /**
     * Blank detection applies uniformly to all textual primitives: whitespace/control characters
     * only are classified as "no value" before the switch is executed.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("blankTextPrimitives")
    void testGetStringifiedValueTreatsBlankTextAsEmpty(final String description, final Supplier<PrimitiveType<?>> primitiveType) throws UnsupportedTypeException {
        assertThat(this.accessorFor(primitiveType.get()).getStringifiedValue()).isEmpty();
    }

    @Test
    void testGetStringifiedValueForDecimalRepresentationEdges() throws UnsupportedTypeException {
        // signed zero: BigDecimal drops the sign of zero
        assertThat(this.accessorFor(new DecimalType("-0.0")).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(stringified.getValue()).isEqualTo(new BigDecimal("-0.0").toString());
            assertThat(stringified.isLiteral()).isTrue();
        });
        // trailing zero / scale is preserved (no double conversion)
        assertThat(this.accessorFor(new DecimalType("0.10")).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(stringified.getValue()).isEqualTo("0.10");
            assertThat(stringified.isLiteral()).isTrue();
        });
        // high precision survives toString() without rounding or scientific notation
        assertThat(this.accessorFor(new DecimalType("12345678901234567890.99")).getStringifiedValue()).hasValueSatisfying(stringified -> {
            assertThat(stringified.getDatatype()).isEqualTo(PrimitiveDatatype.DECIMAL);
            assertThat(stringified.getValue()).isEqualTo("12345678901234567890.99");
            assertThat(stringified.isLiteral()).isTrue();
        });
    }

    @Test
    void testUnsupportedTypeExceptionIsConsistentAndUnwrapped() {
        final var accessor = this.accessorFor(new TimeType("10:15:30"));
        // the failure path is deterministic and side effect free ...
        final var first = catchThrowableOfType(accessor::getStringifiedValue, UnsupportedTypeException.class);
        final var second = catchThrowableOfType(accessor::getStringifiedValue, UnsupportedTypeException.class);
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(first.getMessage()).isEqualTo(second.getMessage());
        // ... and the checked exception propagates unwrapped (no RuntimeException wrapper)
        final var base64Accessor = this.accessorFor(new Base64BinaryType("Zm9vYmFy"));
        assertThatThrownBy(base64Accessor::getStringifiedValue).isExactlyInstanceOf(UnsupportedTypeException.class);
    }
}