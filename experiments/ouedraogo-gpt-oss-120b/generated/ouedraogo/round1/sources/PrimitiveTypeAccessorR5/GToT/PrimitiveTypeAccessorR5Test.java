package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR5Test {

    /** Simple stub implementation of IAccessorCache – returns null for everything. */
    private static class StubAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache stubCache = new StubAccessorCache();

    /* ----------------------------------------------------------------------
     *  Tests for isType(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsType_boolean() {
        BooleanType bool = new BooleanType();
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, bool);
        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
        // a different type must return false
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsType_string() {
        StringType str = new StringType();
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, str);
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }

    @Test
    public void testIsType_integer() {
        IntegerType i = new IntegerType();
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, i);
        assertTrue(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.DECIMAL));
    }

    @Test
    public void testIsType_allSupportedTypes() {
        // Verify that each enum constant maps to the correct class.
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new BooleanType())
                .isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new CanonicalType())
                .isType(PrimitiveDatatype.CANONICAL));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new CodeType())
                .isType(PrimitiveDatatype.CODE));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new DateType())
                .isType(PrimitiveDatatype.DATE));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new DateTimeType())
                .isType(PrimitiveDatatype.DATETIME));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new DecimalType())
                .isType(PrimitiveDatatype.DECIMAL));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new IdType())
                .isType(PrimitiveDatatype.ID));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new InstantType())
                .isType(PrimitiveDatatype.INSTANT));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new Integer64Type())
                .isType(PrimitiveDatatype.INTEGER64));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new IntegerType())
                .isType(PrimitiveDatatype.INTEGER));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new MarkdownType())
                .isType(PrimitiveDatatype.MARKDOWN));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new OidType())
                .isType(PrimitiveDatatype.OID));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new PositiveIntType())
                .isType(PrimitiveDatatype.POSITIVEINT));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new StringType())
                .isType(PrimitiveDatatype.STRING));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new TimeType())
                .isType(PrimitiveDatatype.TIME));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new UnsignedIntType())
                .isType(PrimitiveDatatype.UNSIGNEDINT));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new UriType())
                .isType(PrimitiveDatatype.URI));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new UrlType())
                .isType(PrimitiveDatatype.URL));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new UuidType())
                .isType(PrimitiveDatatype.UUID));
        assertTrue(new PrimitiveTypeAccessorR5(stubCache, new Base64BinaryType())
                .isType(PrimitiveDatatype.BASE64BINARY));
    }

    @Test(expected = NullPointerException.class)
    public void testIsType_nullArgumentThrowsNPE() {
        BooleanType bool = new BooleanType();
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, bool);
        accessor.isType(null); // switch on null -> NPE
    }

    /* ----------------------------------------------------------------------
     *  Tests for getStringifiedValue()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValue_emptyPrimitiveReturnsEmpty() throws UnsupportedTypeException {
        BooleanType emptyBool = new BooleanType(); // no value set -> empty
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, emptyBool);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStringifiedValue_booleanTrue() throws UnsupportedTypeException {
        BooleanType bool = new BooleanType();
        bool.setValue(Boolean.TRUE);
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, bool);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertTrue(result.isPresent());
        // the builder always uses the setter method "setValue", we can at least verify the string contains it
        assertTrue(result.get().toString().contains("setValue"));
    }

    @Test
    public void testGetStringifiedValue_stringValue() throws UnsupportedTypeException {
        StringType str = new StringType();
        str.setValue("test");
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, str);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertTrue(result.isPresent());
        assertTrue(result.get().toString().contains("test"));
    }

    @Test
    public void testGetStringifiedValue_integerValue() throws UnsupportedTypeException {
        IntegerType intType = new IntegerType();
        intType.setValue(42);
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, intType);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertTrue(result.isPresent());
        assertTrue(result.get().toString().contains("42"));
    }

    @Test
    public void testGetStringifiedValue_unsupportedTypeThrowsException() {
        // Types not covered by the switch (e.g., DateTimeType) must trigger UnsupportedTypeException
        DateTimeType dateTime = new DateTimeType();
        dateTime.setValueAsString("2023-01-01T12:00:00Z");
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, dateTime);
        try {
            accessor.getStringifiedValue();
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (UnsupportedTypeException e) {
            // expected – verify that the exception message mentions the problematic object
            assertTrue(e.getMessage().contains("DateTimeType"));
        }
    }

    @Test
    public void testGetStringifiedValue_allSupportedTypes() throws UnsupportedTypeException {
        // Loop through a selection of supported primitive types and verify that a non‑empty value
        // yields a present Optional.
        PrimitiveType<?>[] samples = {
                new BooleanType(true),
                new CanonicalType("http://example.org/canonical"),
                new CodeType("code"),
                new DecimalType("3.14"),
                new IdType("my-id"),
                new InstantType("2023-01-01T00:00:00Z"),
                new Integer64Type(1234567890123L),
                new IntegerType(7),
                new MarkdownType("**bold**"),
                new OidType("1.2.3"),
                new PositiveIntType(5),
                new StringType("hello"),
                new TimeType("12:34:56"),
                new UnsignedIntType(9),
                new UriType("http://example.org"),
                new UrlType("http://example.org/url"),
                new UuidType("550e8400-e29b-41d4-a716-446655440000"),
                new Base64BinaryType("YWJj") // "abc" in base64
        };

        for (PrimitiveType<?> pt : samples) {
            PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(stubCache, pt);
            Optional<StringifiedValue> opt = accessor.getStringifiedValue();
            assertTrue("Expected non‑empty Optional for type " + pt.getClass().getSimpleName(),
                    opt.isPresent());
            assertNotNull(opt.get().toString());
        }
    }
}
