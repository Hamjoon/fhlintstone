package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR4Test {

    /**
     * Minimal stub for {@link IAccessorCache}.  The cache is not used by the methods under test,
     * therefore the stub can safely return {@code null} for all calls.
     */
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

    /* ----------------------------------------------------------------------
     *               Tests for PrimitiveTypeAccessorR4.isType(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTypeMatchesAllSupportedTypes() {
        // Boolean
        PrimitiveTypeAccessorR4 accessorBool = new PrimitiveTypeAccessorR4(cache, new BooleanType(true));
        assertTrue(accessorBool.isType(PrimitiveDatatype.BOOLEAN));

        // String
        PrimitiveTypeAccessorR4 accessorString = new PrimitiveTypeAccessorR4(cache, new StringType("foo"));
        assertTrue(accessorString.isType(PrimitiveDatatype.STRING));

        // Integer
        PrimitiveTypeAccessorR4 accessorInt = new PrimitiveTypeAccessorR4(cache, new IntegerType(42));
        assertTrue(accessorInt.isType(PrimitiveDatatype.INTEGER));

        // PositiveInt
        PrimitiveTypeAccessorR4 accessorPosInt = new PrimitiveTypeAccessorR4(cache, new PositiveIntType(7));
        assertTrue(accessorPosInt.isType(PrimitiveDatatype.POSITIVEINT));

        // UnsignedInt
        PrimitiveTypeAccessorR4 accessorUInt = new PrimitiveTypeAccessorR4(cache, new UnsignedIntType(3));
        assertTrue(accessorUInt.isType(PrimitiveDatatype.UNSIGNEDINT));

        // Decimal
        PrimitiveTypeAccessorR4 accessorDecimal = new PrimitiveTypeAccessorR4(cache, new DecimalType("3.14"));
        assertTrue(accessorDecimal.isType(PrimitiveDatatype.DECIMAL));

        // Id
        PrimitiveTypeAccessorR4 accessorId = new PrimitiveTypeAccessorR4(cache, new IdType("my-id"));
        assertTrue(accessorId.isType(PrimitiveDatatype.ID));

        // Uri
        PrimitiveTypeAccessorR4 accessorUri = new PrimitiveTypeAccessorR4(cache, new UriType("http://example.org"));
        assertTrue(accessorUri.isType(PrimitiveDatatype.URI));

        // Url
        PrimitiveTypeAccessorR4 accessorUrl = new PrimitiveTypeAccessorR4(cache, new UrlType("https://example.com"));
        assertTrue(accessorUrl.isType(PrimitiveDatatype.URL));

        // Uuid
        PrimitiveTypeAccessorR4 accessorUuid = new PrimitiveTypeAccessorR4(cache, new UuidType("550e8400-e29b-41d4-a716-446655440000"));
        assertTrue(accessorUuid.isType(PrimitiveDatatype.UUID));

        // Oid
        PrimitiveTypeAccessorR4 accessorOid = new PrimitiveTypeAccessorR4(cache, new OidType("1.2.3"));
        assertTrue(accessorOid.isType(PrimitiveDatatype.OID));

        // Code
        PrimitiveTypeAccessorR4 accessorCode = new PrimitiveTypeAccessorR4(cache, new CodeType("my-code"));
        assertTrue(accessorCode.isType(PrimitiveDatatype.CODE));

        // Canonical
        PrimitiveTypeAccessorR4 accessorCanonical = new PrimitiveTypeAccessorR4(cache, new CanonicalType("http://canonical"));
        assertTrue(accessorCanonical.isType(PrimitiveDatatype.CANONICAL));

        // Markdown
        PrimitiveTypeAccessorR4 accessorMarkdown = new PrimitiveTypeAccessorR4(cache, new MarkdownType("*markdown*"));
        assertTrue(accessorMarkdown.isType(PrimitiveDatatype.MARKDOWN));

        // Time
        PrimitiveTypeAccessorR4 accessorTime = new PrimitiveTypeAccessorR4(cache, new TimeType("12:34:56"));
        assertTrue(accessorTime.isType(PrimitiveDatatype.TIME));

        // Instant
        PrimitiveTypeAccessorR4 accessorInstant = new PrimitiveTypeAccessorR4(cache, new InstantType("2024-01-01T00:00:00Z"));
        assertTrue(accessorInstant.isType(PrimitiveDatatype.INSTANT));

        // Date
        PrimitiveTypeAccessorR4 accessorDate = new PrimitiveTypeAccessorR4(cache, new DateType("2024-01-01"));
        assertTrue(accessorDate.isType(PrimitiveDatatype.DATE));

        // DateTime
        PrimitiveTypeAccessorR4 accessorDateTime = new PrimitiveTypeAccessorR4(cache, new DateTimeType("2024-01-01T12:00:00Z"));
        assertTrue(accessorDateTime.isType(PrimitiveDatatype.DATETIME));
    }

    @Test
    public void testIsTypeNegativeCases() {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new BooleanType(true));

        // The same instance must return false for any other datatype
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.URI));
        assertFalse(accessor.isType(PrimitiveDatatype.BASE64BINARY));
    }

    @Test(expected = NullPointerException.class)
    public void testIsTypeWithNullArgumentThrowsNPE() {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new StringType("test"));
        accessor.isType(null); // should throw NPE because switch on null
    }

    /* ----------------------------------------------------------------------
     *               Tests for PrimitiveTypeAccessorR4.getStringifiedValue(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValueReturnsEmptyWhenPrimitiveIsEmpty() throws Exception {
        // BooleanType with no value (default constructor) is considered empty
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new BooleanType());
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStringifiedValueBoolean() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new BooleanType(false));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        // The concrete StringifiedValue implementation is not exposed;
        // we only verify that we received a non‑null instance.
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueString() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new StringType("hello"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueInteger() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new IntegerType(123));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValuePositiveInt() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new PositiveIntType(5));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueUnsignedInt() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new UnsignedIntType(9));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueDecimal() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new DecimalType("9.81"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueUnsupportedTypeThrowsException() {
        // Base64BinaryType is *not* covered by the getStringifiedValue switch → should throw
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new Base64BinaryType("YWJj"));
        try {
            accessor.getStringifiedValue();
            fail("Expected UnsupportedTypeException to be thrown for Base64BinaryType");
        } catch (UnsupportedTypeException ex) {
            // expected – verify that the exception mentions the problematic object
            assertTrue(ex.getMessage().contains("Base64Binary"));
        } catch (Exception unexpected) {
            fail("Unexpected exception type: " + unexpected);
        }
    }

    @Test
    public void testGetStringifiedValueMarkdown() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new MarkdownType("*markdown*"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueUrl() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new UrlType("https://example.org"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueUuid() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache,
                new UuidType("550e8400-e29b-41d4-a716-446655440000"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueCanonical() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new CanonicalType("http://canonical"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueCode() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new CodeType("my-code"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetStringifiedValueOid() throws Exception {
        PrimitiveTypeAccessorR4 accessor = new PrimitiveTypeAccessorR4(cache, new OidType("1.2.3.4"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }
}
