package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import java.util.Optional;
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
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

/**
 * Tests for {@link PrimitiveTypeAccessorR4}.
 *
 * <p>Covers the constructor, {@code isType(PrimitiveDatatype)} and
 * {@code getStringifiedValue()} including typical use cases, boundary conditions and
 * error scenarios.</p>
 */
public class PrimitiveTypeAccessorR4Test {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * IAccessorCache is an interface of the library without a public implementation, so a
     * lightweight stub is used - the accessor never drives the cache during the tested calls.
     */
    private static IAccessorCache stubCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static PrimitiveTypeAccessorR4<?> accessorFor(PrimitiveType<?> type) {
        return new PrimitiveTypeAccessorR4<>(stubCache(), type);
    }

    private static void assertStringifiedValuePresent(Optional<StringifiedValue> result) {
        assertNotNull("the returned Optional must never be null", result);
        assertTrue("expected a stringified value", result.isPresent());
        String rendered = result.get().toString();
        assertNotNull("the rendered value must not be null", rendered);
        assertFalse("the rendered value must not be blank", rendered.trim().isEmpty());
    }

    private static void assertStringifiedValueAbsent(Optional<StringifiedValue> result) {
        assertNotNull("the returned Optional must never be null", result);
        assertFalse("expected an empty Optional", result.isPresent());
    }

    private static void assertUnsupportedType(PrimitiveTypeAccessorR4<?> accessor) {
        try {
            accessor.getStringifiedValue();
            fail("expected an UnsupportedTypeException");
        } catch (UnsupportedTypeException expected) {
            // expected: this datatype has no string conversion
        }
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenPrimitiveType() {
        PrimitiveTypeAccessorR4<?> accessor = accessorFor(new StringType("abc"));

        assertNotNull(accessor);
        assertTrue("accessor must honour the primitive type accessor contract",
                accessor instanceof IPrimitiveTypeAccessor);
        assertTrue("accessor must be a R4 type accessor",
                accessor instanceof TypeAccessorR4);
    }

    // ------------------------------------------------------------------
    // isType(PrimitiveDatatype)
    // ------------------------------------------------------------------

    @Test
    public void isTypeReturnsTrueForTheMatchingDatatype() {
        assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
        assertTrue(accessorFor(new BooleanType()).isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(accessorFor(new CanonicalType()).isType(PrimitiveDatatype.CANONICAL));
        assertTrue(accessorFor(new CodeType()).isType(PrimitiveDatatype.CODE));
        assertTrue(accessorFor(new DateType()).isType(PrimitiveDatatype.DATE));
        assertTrue(accessorFor(new DateTimeType()).isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessorFor(new DecimalType()).isType(PrimitiveDatatype.DECIMAL));
        assertTrue(accessorFor(new IdType()).isType(PrimitiveDatatype.ID));
        assertTrue(accessorFor(new InstantType()).isType(PrimitiveDatatype.INSTANT));
        assertTrue(accessorFor(new IntegerType()).isType(PrimitiveDatatype.INTEGER));
        assertTrue(accessorFor(new MarkdownType()).isType(PrimitiveDatatype.MARKDOWN));
        assertTrue(accessorFor(new OidType()).isType(PrimitiveDatatype.OID));
        assertTrue(accessorFor(new PositiveIntType()).isType(PrimitiveDatatype.POSITIVEINT));
        assertTrue(accessorFor(new StringType()).isType(PrimitiveDatatype.STRING));
        assertTrue(accessorFor(new TimeType()).isType(PrimitiveDatatype.TIME));
        assertTrue(accessorFor(new UnsignedIntType()).isType(PrimitiveDatatype.UNSIGNEDINT));
        assertTrue(accessorFor(new UriType()).isType(PrimitiveDatatype.URI));
        assertTrue(accessorFor(new UrlType()).isType(PrimitiveDatatype.URL));
        assertTrue(accessorFor(new UuidType()).isType(PrimitiveDatatype.UUID));
    }

    @Test
    public void isTypeReturnsFalseForEveryOtherDatatype() {
        PrimitiveTypeAccessorR4<?> accessor = accessorFor(new StringType("patient"));

        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.STRING || datatype == PrimitiveDatatype.INTEGER64) {
                continue; // covered by the dedicated tests below
            }
            assertFalse("a StringType accessor must not report " + datatype,
                    accessor.isType(datatype));
        }
    }

    @Test
    public void isTypeDoesNotConfuseSiblingPrimitiveTypes() {
        assertFalse(accessorFor(new IdType("patient-1")).isType(PrimitiveDatatype.STRING));
        assertFalse(accessorFor(new IntegerType(42)).isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(accessorFor(new BooleanType(true)).isType(PrimitiveDatatype.STRING));
        assertFalse(accessorFor(new DecimalType("1.5")).isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessorFor(new UuidType("123e4567-e89b-12d3-a456-426614174000"))
                .isType(PrimitiveDatatype.OID));
    }

    @Test
    public void isTypeThrowsIllegalArgumentForDatatypeWithoutMapping() {
        PrimitiveTypeAccessorR4<?> accessor = accessorFor(new StringType("patient"));

        try {
            accessor.isType(PrimitiveDatatype.INTEGER64);
            fail("expected an IllegalArgumentException for the unmapped INTEGER64 datatype");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("INTEGER64"));
            assertThat(expected.getMessage(), Matchers.containsString("not supported"));
        }
    }

    @Test
    public void isTypeRejectsNullDatatype() {
        PrimitiveTypeAccessorR4<?> accessor = accessorFor(new StringType("patient"));

        try {
            accessor.isType(null);
            fail("switching on a null enum must fail");
        } catch (NullPointerException expected) {
            // documented consequence of the switch statement
        }
    }

    @Test
    public void isTypeIsRepeatableRegardlessOfEarlierCalls() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<?> accessor = accessorFor(new CodeType("male"));

        assertTrue(accessor.isType(PrimitiveDatatype.CODE));
        accessor.getStringifiedValue();
        assertTrue("repeated queries must stay stable", accessor.isType(PrimitiveDatatype.CODE));
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
    }

    // ------------------------------------------------------------------
    // getStringifiedValue()
    // ------------------------------------------------------------------

    @Test
    public void getStringifiedValueReturnsAValueForEveryStringifiableDatatype()
            throws UnsupportedTypeException {
        assertStringifiedValuePresent(accessorFor(new BooleanType(true)).getStringifiedValue());
        assertStringifiedValuePresent(
                accessorFor(new CanonicalType("StructureDefinition/patient")).getStringifiedValue());
        assertStringifiedValuePresent(
                accessorFor(new CodeType("administrative-gender")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new DecimalType("1.5")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new IdType("patient-1")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new MarkdownType("# Heading")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new OidType("1.2.3.4")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new PositiveIntType(1)).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new UnsignedIntType(0)).getStringifiedValue());
        assertStringifiedValuePresent(
                accessorFor(new UrlType("https://example.org/fhir")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new UuidType(
                "123e4567-e89b-12d3-a456-426614174000")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new StringType("some text")).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new IntegerType(42)).getStringifiedValue());
        assertStringifiedValuePresent(
                accessorFor(new UriType("http://example.org/fhir")).getStringifiedValue());
    }

    @Test
    public void getStringifiedValueIsEmptyWhenNoValueIsSet() throws UnsupportedTypeException {
        assertStringifiedValueAbsent(accessorFor(new StringType()).getStringifiedValue());
        assertStringifiedValueAbsent(accessorFor(new IntegerType()).getStringifiedValue());
        assertStringifiedValueAbsent(accessorFor(new CodeType()).getStringifiedValue());
    }

    @Test
    public void getStringifiedValueStillProducesAValueForFalsyValues()
            throws UnsupportedTypeException {
        assertStringifiedValuePresent(accessorFor(new BooleanType(false)).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new IntegerType(0)).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new DecimalType("0")).getStringifiedValue());
    }

    @Test
    public void getStringifiedValueHandlesNumericBoundaries() throws UnsupportedTypeException {
        assertStringifiedValuePresent(
                accessorFor(new IntegerType(Integer.MAX_VALUE)).getStringifiedValue());
        assertStringifiedValuePresent(
                accessorFor(new IntegerType(Integer.MIN_VALUE)).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new PositiveIntType(1)).getStringifiedValue());
        assertStringifiedValuePresent(accessorFor(new UnsignedIntType(0)).getStringifiedValue());
        assertStringifiedValuePresent(
                accessorFor(new DecimalType("-0.0001")).getStringifiedValue());
    }

    @Test
    public void getStringifiedValueHandlesSpecialCharactersAndWhitespace()
            throws UnsupportedTypeException {
        assertStringifiedValuePresent(accessorFor(new StringType("  line 1\nline 2\ttabbed  "))
                .getStringifiedValue());
        assertStringifiedValuePresent(
                accessorFor(new MarkdownType("**bold** & _italic_ <html>")).getStringifiedValue());
    }

    @Test
    public void getStringifiedValueIsRepeatable() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<?> accessor =
                accessorFor(new UriType("http://example.org/fhir/Patient"));

        Optional<StringifiedValue> first = accessor.getStringifiedValue();
        Optional<StringifiedValue> second = accessor.getStringifiedValue();

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertEquals("repeated calls must render identically",
                first.get().toString(), second.get().toString());
    }

    @Test
    public void getStringifiedValueThrowsForDateType() {
        assertUnsupportedType(accessorFor(new DateType("2025-01-01")));
    }

    @Test
    public void getStringifiedValueThrowsForDateTimeType() {
        assertUnsupportedType(accessorFor(new DateTimeType("2025-01-01T10:15:30.000Z")));
    }

    @Test
    public void getStringifiedValueThrowsForTimeType() {
        assertUnsupportedType(accessorFor(new TimeType("10:15:30")));
    }

    @Test
    public void emptyShortcutWinsOverMissingStringConversion() throws UnsupportedTypeException {
        // DATE has no string conversion, but the emptiness guard runs first
        assertStringifiedValueAbsent(accessorFor(new DateType()).getStringifiedValue());
        assertStringifiedValueAbsent(accessorFor(new TimeType()).getStringifiedValue());
    }

    @Test
    public void unsupportedTypeExceptionIsUnchecked() {
        assertTrue("must be an unchecked exception",
                RuntimeException.class.isAssignableFrom(UnsupportedTypeException.class));
        assertNotNull(UnsupportedTypeException.forStringConversion(new DateType()));
        assertNotNull(UnsupportedTypeException.forObjectType(new DateType()));
    }

    // ------------------------------------------------------------------
    // cross method contract
    // ------------------------------------------------------------------

    @Test
    public void isTypeAndGetStringifiedValueAgreeOnTheSupportedTypes()
            throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<?> textual = accessorFor(new StringType("text"));
        assertTrue(textual.isType(PrimitiveDatatype.STRING));
        assertTrue(textual.getStringifiedValue().isPresent());

        PrimitiveTypeAccessorR4<?> temporal = accessorFor(new InstantType());
        assertTrue("temporal types are recognised by isType",
                temporal.isType(PrimitiveDatatype.INSTANT));
        assertStringifiedValueAbsent(temporal.getStringifiedValue());
    }
}
