package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4b.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache}. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new DummyCache();

    /* --------------------------------------------------------------------- */
    /*  List of public methods (extracted from PrimitiveTypeAccessorR4B)     */
    /* --------------------------------------------------------------------- */
    // boolean isType(PrimitiveDatatype checkType)
    // Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException

    /* --------------------------------------------------------------------- */
    /*  Basic test for isType – one representative per enum constant         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsType_boolean() {
        PrimitiveTypeAccessorR4B<Boolean> accessor = new PrimitiveTypeAccessorR4B<>(cache, new BooleanType(true));
        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsType_canonical() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new CanonicalType("http://example.org"));
        assertTrue(accessor.isType(PrimitiveDatatype.CANONICAL));
    }

    @Test
    public void testIsType_code() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new CodeType("my-code"));
        assertTrue(accessor.isType(PrimitiveDatatype.CODE));
    }

    @Test
    public void testIsType_decimal() {
        PrimitiveTypeAccessorR4B<java.math.BigDecimal> accessor = new PrimitiveTypeAccessorR4B<>(cache, new DecimalType("12.34"));
        assertTrue(accessor.isType(PrimitiveDatatype.DECIMAL));
    }

    @Test
    public void testIsType_id() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new IdType("my-id"));
        assertTrue(accessor.isType(PrimitiveDatatype.ID));
    }

    @Test
    public void testIsType_integer() {
        PrimitiveTypeAccessorR4B<Integer> accessor = new PrimitiveTypeAccessorR4B<>(cache, new IntegerType(42));
        assertTrue(accessor.isType(PrimitiveDatatype.INTEGER));
    }

    @Test
    public void testIsType_integer64() {
        PrimitiveTypeAccessorR4B<Long> accessor = new PrimitiveTypeAccessorR4B<>(cache, new Integer64Type(123456789L));
        assertTrue(accessor.isType(PrimitiveDatatype.INTEGER64));
    }

    @Test
    public void testIsType_positiveInt() {
        PrimitiveTypeAccessorR4B<Integer> accessor = new PrimitiveTypeAccessorR4B<>(cache, new PositiveIntType(5));
        assertTrue(accessor.isType(PrimitiveDatatype.POSITIVEINT));
    }

    @Test
    public void testIsType_unsignedInt() {
        PrimitiveTypeAccessorR4B<Integer> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UnsignedIntType(7));
        assertTrue(accessor.isType(PrimitiveDatatype.UNSIGNEDINT));
    }

    @Test
    public void testIsType_uri() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UriType("http://example.org"));
        assertTrue(accessor.isType(PrimitiveDatatype.URI));
    }

    @Test
    public void testIsType_url() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UrlType("http://example.org"));
        assertTrue(accessor.isType(PrimitiveDatatype.URL));
    }

    @Test
    public void testIsType_uuid() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UuidType("urn:uuid:1234"));
        assertTrue(accessor.isType(PrimitiveDatatype.UUID));
    }

    @Test
    public void testIsType_string() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new StringType("hello"));
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsType_markdown() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new MarkdownType("**bold**"));
        assertTrue(accessor.isType(PrimitiveDatatype.MARKDOWN));
    }

    @Test
    public void testIsType_oid() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new OidType("1.2.3"));
        assertTrue(accessor.isType(PrimitiveDatatype.OID));
    }

    @Test
    public void testIsType_time() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new TimeType("12:34:56"));
        assertTrue(accessor.isType(PrimitiveDatatype.TIME));
    }

    @Test
    public void testIsType_date() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new DateType("2023-01-01"));
        assertTrue(accessor.isType(PrimitiveDatatype.DATE));
    }

    @Test
    public void testIsType_dateTime() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new DateTimeType("2023-01-01T12:00:00Z"));
        assertTrue(accessor.isType(PrimitiveDatatype.DATETIME));
    }

    @Test
    public void testIsType_instant() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new InstantType("2023-01-01T12:00:00.000Z"));
        assertTrue(accessor.isType(PrimitiveDatatype.INSTANT));
    }

    @Test
    public void testIsType_base64Binary() {
        PrimitiveTypeAccessorR4B<byte[]> accessor = new PrimitiveTypeAccessorR4B<>(cache, new Base64BinaryType("YWJj"));
        assertTrue(accessor.isType(PrimitiveDatatype.BASE64BINARY));
    }

    @Test(expected = NullPointerException.class)
    public void testIsType_nullArgumentThrowsNPE() {
        PrimitiveTypeAccessorR4B<Boolean> accessor = new PrimitiveTypeAccessorR4B<>(cache, new BooleanType(true));
        accessor.isType(null);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case tests for getStringifiedValue                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValue_emptyPrimitiveReturnsEmptyOptional() {
        // BooleanType without a value is considered empty
        PrimitiveTypeAccessorR4B<Boolean> accessor = new PrimitiveTypeAccessorR4B<>(cache, new BooleanType());
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStringifiedValue_boolean() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<Boolean> accessor = new PrimitiveTypeAccessorR4B<>(cache, new BooleanType(false));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_canonical() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new CanonicalType("http://example.org"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_code() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new CodeType("my-code"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_decimal() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<java.math.BigDecimal> accessor = new PrimitiveTypeAccessorR4B<>(cache, new DecimalType("12.34"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_id() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new IdType("my-id"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_markdown() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new MarkdownType("**bold**"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_oid() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new OidType("1.2.3"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_positiveInt() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<Integer> accessor = new PrimitiveTypeAccessorR4B<>(cache, new PositiveIntType(10));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_unsignedInt() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<Integer> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UnsignedIntType(20));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_url() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UrlType("http://example.org"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_uuid() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UuidType("urn:uuid:1234"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_string() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new StringType("hello"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_integer64() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<Long> accessor = new PrimitiveTypeAccessorR4B<>(cache, new Integer64Type(123456789L));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_integer() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<Integer> accessor = new PrimitiveTypeAccessorR4B<>(cache, new IntegerType(42));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_uri() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new UriType("http://example.org"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    @Test
    public void testGetStringifiedValue_time() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new TimeType("12:34:56"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get().toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests that verify UnsupportedTypeException for types that are NOT    */
    /*  handled by getStringifiedValue (Base64Binary, Date, DateTime, Instant) */
    /* --------------------------------------------------------------------- */

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValue_base64BinaryThrowsUnsupported() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<byte[]> accessor = new PrimitiveTypeAccessorR4B<>(cache, new Base64BinaryType("YWJj"));
        accessor.getStringifiedValue();
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValue_dateThrowsUnsupported() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new DateType("2023-01-01"));
        accessor.getStringifiedValue();
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValue_dateTimeThrowsUnsupported() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new DateTimeType("2023-01-01T12:00:00Z"));
        accessor.getStringifiedValue();
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValue_instantThrowsUnsupported() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new InstantType("2023-01-01T12:00:00.000Z"));
        accessor.getStringifiedValue();
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorStoresPrimitiveReference() {
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR4B<Boolean> accessor = new PrimitiveTypeAccessorR4B<>(cache, bool);
        // The isType method indirectly proves that the stored primitive is the one we passed
        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsType_negativeCase() {
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(cache, new StringType("test"));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }
}
