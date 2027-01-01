package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;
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
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link PrimitiveTypeAccessorR4}.
 */
public class PrimitiveTypeAccessorR4Test {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    private static <T> PrimitiveTypeAccessorR4<T> accessorFor(PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4<>(Mockito.mock(IAccessorCache.class), type);
    }

    private static void assertIsTypeReported(PrimitiveType<?> type, PrimitiveDatatype datatype) {
        PrimitiveTypeAccessorR4<?> accessor = accessorFor(type);
        assertTrue("isType(" + datatype + ") should be true for " + type.getClass().getSimpleName(),
                accessor.isType(datatype));
    }

    private static void assertIsTypeNotReported(PrimitiveType<?> type, PrimitiveDatatype datatype) {
        PrimitiveTypeAccessorR4<?> accessor = accessorFor(type);
        assertFalse("isType(" + datatype + ") should be false for " + type.getClass().getSimpleName(),
                accessor.isType(datatype));
    }

    private static StringifiedValue requireValue(IPrimitiveTypeAccessor accessor) {
        Optional<StringifiedValue> value = accessor.getStringifiedValue();
        assertThat("getStringifiedValue() must never return null", value, notNullValue());
        assertTrue("a StringifiedValue should be provided", value.isPresent());
        return value.get();
    }

    private static StringifiedValue requireValue(PrimitiveType<?> type) {
        return requireValue(accessorFor(type));
    }

    /* ------------------------------------------------------------------ */
    /* constructor                                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorWrapsTheGivenPrimitiveType() {
        StringType type = new StringType("hello");
        PrimitiveTypeAccessorR4<StringType> accessor =
                new PrimitiveTypeAccessorR4<>(Mockito.mock(IAccessorCache.class), type);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
    }

    /* ------------------------------------------------------------------ */
    /* isType() - happy path                                               */
    /* ------------------------------------------------------------------ */

    @Test
    public void testIsTypeReturnsTrueForEverySupportedDatatype() {
        assertIsTypeReported(new Base64BinaryType(), PrimitiveDatatype.BASE64BINARY);
        assertIsTypeReported(new BooleanType(), PrimitiveDatatype.BOOLEAN);
        assertIsTypeReported(new CanonicalType(), PrimitiveDatatype.CANONICAL);
        assertIsTypeReported(new CodeType(), PrimitiveDatatype.CODE);
        assertIsTypeReported(new DateType(), PrimitiveDatatype.DATE);
        assertIsTypeReported(new DateTimeType(), PrimitiveDatatype.DATETIME);
        assertIsTypeReported(new DecimalType(), PrimitiveDatatype.DECIMAL);
        assertIsTypeReported(new IdType(), PrimitiveDatatype.ID);
        assertIsTypeReported(new InstantType(), PrimitiveDatatype.INSTANT);
        assertIsTypeReported(new IntegerType(), PrimitiveDatatype.INTEGER);
        assertIsTypeReported(new MarkdownType(), PrimitiveDatatype.MARKDOWN);
        assertIsTypeReported(new OidType(), PrimitiveDatatype.OID);
        assertIsTypeReported(new PositiveIntType(), PrimitiveDatatype.POSITIVEINT);
        assertIsTypeReported(new StringType(), PrimitiveDatatype.STRING);
        assertIsTypeReported(new TimeType(), PrimitiveDatatype.TIME);
        assertIsTypeReported(new UnsignedIntType(), PrimitiveDatatype.UNSIGNEDINT);
        assertIsTypeReported(new UriType(), PrimitiveDatatype.URI);
        assertIsTypeReported(new UrlType(), PrimitiveDatatype.URL);
        assertIsTypeReported(new UuidType(), PrimitiveDatatype.UUID);
    }

    @Test
    public void testIsTypeReturnsFalseForUnrelatedDatatypesOfStringType() {
        PrimitiveTypeAccessorR4<StringType> accessor = accessorFor(new StringType("text"));

        assertFalse(accessor.isType(PrimitiveDatatype.BASE64BINARY));
        assertFalse(accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessor.isType(PrimitiveDatatype.CANONICAL));
        assertFalse(accessor.isType(PrimitiveDatatype.CODE));
        assertFalse(accessor.isType(PrimitiveDatatype.DATE));
        assertFalse(accessor.isType(PrimitiveDatatype.DATETIME));
        assertFalse(accessor.isType(PrimitiveDatatype.DECIMAL));
        assertFalse(accessor.isType(PrimitiveDatatype.ID));
        assertFalse(accessor.isType(PrimitiveDatatype.INSTANT));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.MARKDOWN));
        assertFalse(accessor.isType(PrimitiveDatatype.OID));
        assertFalse(accessor.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.TIME));
        assertFalse(accessor.isType(PrimitiveDatatype.UNSIGNEDINT));
        assertFalse(accessor.isType(PrimitiveDatatype.URI));
        assertFalse(accessor.isType(PrimitiveDatatype.URL));
        assertFalse(accessor.isType(PrimitiveDatatype.UUID));
    }

    @Test
    public void testIsTypeReturnsTrueOnlyForIntegerOnIntegerType() {
        assertIsTypeReported(new IntegerType(), PrimitiveDatatype.INTEGER);
        assertIsTypeNotReported(new IntegerType(), PrimitiveDatatype.STRING);
        assertIsTypeNotReported(new IntegerType(), PrimitiveDatatype.DECIMAL);
        assertIsTypeNotReported(new IntegerType(), PrimitiveDatatype.POSITIVEINT);
        assertIsTypeNotReported(new IntegerType(), PrimitiveDatatype.UNSIGNEDINT);
        assertIsTypeNotReported(new IntegerType(), PrimitiveDatatype.BOOLEAN);
        assertIsTypeNotReported(new IntegerType(), PrimitiveDatatype.DATE);
    }

    /* ------------------------------------------------------------------ */
    /* getStringifiedValue() - happy path                                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetStringifiedValueIsPresentForAllSupportedDatatypes() {
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.TRUE);
        assertNotNull(requireValue(booleanType));

        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("StructureDefinition/example");
        assertNotNull(requireValue(canonicalType));

        CodeType codeType = new CodeType();
        codeType.setValue("active");
        assertNotNull(requireValue(codeType));

        DecimalType decimalType = new DecimalType();
        decimalType.setValue(new BigDecimal("3.14"));
        assertNotNull(requireValue(decimalType));

        IdType idType = new IdType();
        idType.setValue("Patient/123");
        assertNotNull(requireValue(idType));

        MarkdownType markdownType = new MarkdownType();
        markdownType.setValue("# Heading");
        assertNotNull(requireValue(markdownType));

        OidType oidType = new OidType();
        oidType.setValue("1.2.3.4");
        assertNotNull(requireValue(oidType));

        PositiveIntType positiveIntType = new PositiveIntType();
        positiveIntType.setValue(11);
        assertNotNull(requireValue(positiveIntType));

        UnsignedIntType unsignedIntType = new UnsignedIntType();
        unsignedIntType.setValue(42);
        assertNotNull(requireValue(unsignedIntType));

        UrlType urlType = new UrlType();
        urlType.setValue("http://example.org/fhir/Patient/1");
        assertNotNull(requireValue(urlType));

        UuidType uuidType = new UuidType();
        uuidType.setValue("12345678-1234-1234-1234-123456789012");
        assertNotNull(requireValue(uuidType));

        StringType stringType = new StringType("some text");
        assertNotNull(requireValue(stringType));

        IntegerType integerType = new IntegerType();
        integerType.setValue(17);
        assertNotNull(requireValue(integerType));

        UriType uriType = new UriType();
        uriType.setValue("http://example.org/fhir");
        assertNotNull(requireValue(uriType));
    }

    @Test
    public void testGetStringifiedValueForStringTypeReturnsNonBlankRepresentation() {
        StringType stringType = new StringType("some text");
        PrimitiveTypeAccessorR4<StringType> accessor = accessorFor(stringType);

        Optional<StringifiedValue> value = accessor.getStringifiedValue();

        assertThat(value, notNullValue());
        assertTrue(value.isPresent());
        String stringified = value.get().toString();
        assertThat(stringified, notNullValue());
        assertFalse("StringifiedValue#toString() must not be empty", stringified.isEmpty());
    }

    @Test
    public void testGetStringifiedValueForNumericTypesUsesTheirStringValue() {
        IntegerType integerType = new IntegerType();
        integerType.setValue(17);
        assertFalse(requireValue(integerType).toString().isEmpty());

        DecimalType decimalType = new DecimalType();
        decimalType.setValue(new BigDecimal("3.14"));
        assertFalse(requireValue(decimalType).toString().isEmpty());

        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.FALSE);
        assertFalse(requireValue(booleanType).toString().isEmpty());
    }

    /* ------------------------------------------------------------------ */
    /* edge cases                                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetStringifiedValueReturnsEmptyOptionalForEmptyPrimitives() {
        assertFalse(accessorFor(new StringType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new BooleanType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new IntegerType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new DecimalType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new PositiveIntType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new UnsignedIntType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new UriType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new UrlType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new CodeType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new IdType()).getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueIsEmptyWheneverThePrimitiveTypeIsEmpty() {
        StringType stringType = new StringType("");
        PrimitiveTypeAccessorR4<StringType> accessor = accessorFor(stringType);

        // the accessor must follow the "empty" contract of the wrapped FHIR type
        assertEquals(stringType.isEmpty(), accessor.getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueReturnsEmptyForEmptyBase64Binary() {
        Base64BinaryType base64BinaryType = new Base64BinaryType();
        PrimitiveTypeAccessorR4<Base64BinaryType> accessor = accessorFor(base64BinaryType);

        assertTrue(base64BinaryType.isEmpty());
        assertFalse(accessor.getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueReflectsChangesOfTheWrappedType() {
        StringType stringType = new StringType();
        PrimitiveTypeAccessorR4<StringType> accessor = accessorFor(stringType);

        assertFalse("an empty StringType must yield no value",
                accessor.getStringifiedValue().isPresent());

        stringType.setValue("first");
        String first = requireValue(accessor).toString();
        assertTrue(accessor.getStringifiedValue().isPresent());

        stringType.setValue("second");
        String second = requireValue(accessor).toString();
        assertNotEquals(first, second);

        stringType.setValue(null);
        assertFalse("clearing the value must yield no value again",
                accessor.getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueIsStableForEquivalentTypes() {
        String first = requireValue(new StringType("abc")).toString();
        String second = requireValue(new StringType("abc")).toString();

        assertEquals(first, second);
    }

    @Test
    public void testGetStringifiedValueDiffersForDifferentValues() {
        String abc = requireValue(new StringType("abc")).toString();
        String xyz = requireValue(new StringType("xyz")).toString();

        assertNotEquals(abc, xyz);
    }

    @Test
    public void testRepeatedInvocationDoesNotChangeTheResult() {
        IntegerType integerType = new IntegerType();
        integerType.setValue(7);
        PrimitiveTypeAccessorR4<IntegerType> accessor = accessorFor(integerType);

        String first = requireValue(accessor).toString();
        String second = requireValue(accessor).toString();

        assertEquals(first, second);
        assertTrue(accessor.getStringifiedValue().isPresent());
    }

    /* ------------------------------------------------------------------ */
    /* exception handling                                                  */
    /* ------------------------------------------------------------------ */

    @Test
    public void testIsTypeThrowsIllegalArgumentExceptionForUnsupportedDatatype() {
        PrimitiveTypeAccessorR4<StringType> accessor = accessorFor(new StringType("text"));

        try {
            accessor.isType(PrimitiveDatatype.INTEGER64);
            fail("Expected an IllegalArgumentException for the unsupported datatype INTEGER64");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("INTEGER64"));
            assertThat(e.getMessage(), containsString("not supported"));
        }
    }

    @Test
    public void testIsTypeThrowsNullPointerExceptionForNullDatatype() {
        PrimitiveTypeAccessorR4<StringType> accessor = accessorFor(new StringType("text"));

        try {
            accessor.isType(null);
            fail("Expected a NullPointerException when checking a null datatype");
        } catch (NullPointerException e) {
            // expected - switching over a null enum reference raises an NPE
        }
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForDateType() {
        DateType dateType = new DateType();
        dateType.setValue(new Date());
        PrimitiveTypeAccessorR4<DateType> accessor = accessorFor(dateType);

        try {
            accessor.getStringifiedValue();
            fail("Expected an UnsupportedTypeException for DATE");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForDateTimeType() {
        DateTimeType dateTimeType = new DateTimeType();
        dateTimeType.setValue(new Date());
        PrimitiveTypeAccessorR4<DateTimeType> accessor = accessorFor(dateTimeType);

        try {
            accessor.getStringifiedValue();
            fail("Expected an UnsupportedTypeException for DATETIME");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForInstantType() {
        InstantType instantType = new InstantType();
        instantType.setValue(new Date());
        PrimitiveTypeAccessorR4<InstantType> accessor = accessorFor(instantType);

        try {
            accessor.getStringifiedValue();
            fail("Expected an UnsupportedTypeException for INSTANT");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForTimeType() {
        TimeType timeType = new TimeType();
        timeType.setValue(new Date());
        PrimitiveTypeAccessorR4<TimeType> accessor = accessorFor(timeType);

        try {
            accessor.getStringifiedValue();
            fail("Expected an UnsupportedTypeException for TIME");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForBase64BinaryType() {
        Base64BinaryType base64BinaryType = new Base64BinaryType(new byte[] {1, 2, 3});
        PrimitiveTypeAccessorR4<Base64BinaryType> accessor = accessorFor(base64BinaryType);

        try {
            accessor.getStringifiedValue();
            fail("Expected an UnsupportedTypeException for BASE64BINARY");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }
}
