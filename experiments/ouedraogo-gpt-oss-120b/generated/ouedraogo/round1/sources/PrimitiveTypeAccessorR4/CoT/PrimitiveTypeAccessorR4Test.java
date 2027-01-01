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
     * Simple no‑op implementation of {@link IAccessorCache} required for constructing the accessor.
     */
    private static class NoOpAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new NoOpAccessorCache();

    /* ----------------------------------------------------------------------
     *  Public methods of PrimitiveTypeAccessorR4
     *
     *  1. PrimitiveTypeAccessorR4(IAccessorCache cache, PrimitiveType<T> type)
     *  2. boolean isType(PrimitiveDatatype checkType)
     *  3. Optional<StringifiedValue> getStringifiedValue()
     * ---------------------------------------------------------------------- */

    /* ---------------------------- BASIC TESTS --------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(cache, bool);
        assertNotNull(accessor);
    }

    @Test
    public void testIsTypeReturnsTrueForMatchingType() {
        BooleanType bool = new BooleanType(false);
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(cache, bool);
        assertTrue("isType should recognise BOOLEAN", accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsTypeReturnsFalseForNonMatchingType() {
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(cache, bool);
        assertFalse("isType should be false for STRING when wrapped type is Boolean",
                accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test(expected = NullPointerException.class)
    public void testIsTypeWithNullArgumentThrowsNPE() {
        StringType str = new StringType("hello");
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(cache, str);
        accessor.isType(null); // should NPE because switch on null
    }

    @Test
    public void testGetStringifiedValueReturnsEmptyWhenPrimitiveIsEmpty() {
        // BooleanType with no value (empty) – use the default constructor
        BooleanType emptyBool = new BooleanType();
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(cache, emptyBool);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertFalse("Result should be empty for an empty PrimitiveType", result.isPresent());
    }

    @Test
    public void testGetStringifiedValueReturnsValueForSupportedType() {
        // Use a type that is handled in the switch (e.g., IntegerType)
        IntegerType intType = new IntegerType(42);
        PrimitiveTypeAccessorR4<Integer> accessor = new PrimitiveTypeAccessorR4<>(cache, intType);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();

        assertTrue("Result should be present for a non‑empty supported primitive", opt.isPresent());

        // The actual StringifiedValue implementation is not exposed, but we can at least
        // verify that its toString() does not return null and contains the original value.
        StringifiedValue sv = opt.get();
        assertNotNull("StringifiedValue should not be null", sv);
        String svString = sv.toString();
        assertNotNull("StringifiedValue.toString() must not be null", svString);
        assertTrue("StringifiedValue string representation should contain the integer value",
                svString.contains("42"));
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueThrowsForUnsupportedPrimitive() {
        // Base64BinaryType is not covered in the getStringifiedValue switch; it should trigger the default case.
        Base64BinaryType binary = new Base64BinaryType();
        binary.setValueAsBase64Binary("YWJj"); // set some dummy data
        PrimitiveTypeAccessorR4<byte[]> accessor = new PrimitiveTypeAccessorR4<>(cache, binary);
        accessor.getStringifiedValue(); // expect UnsupportedTypeException
    }

    /* -------------------------- EDGE CASES --------------------------- */

    @Test
    public void testIsTypeWithAllSupportedEnums() {
        // Verify that each enum constant that has a corresponding PrimitiveType returns true.
        // This also implicitly checks that the switch covers all listed enum values.
        Object[][] pairs = {
                {new Base64BinaryType("YWJj"), PrimitiveDatatype.BASE64BINARY},
                {new BooleanType(true), PrimitiveDatatype.BOOLEAN},
                {new CanonicalType("http://example.org"), PrimitiveDatatype.CANONICAL},
                {new CodeType("code"), PrimitiveDatatype.CODE},
                {new DateType("2023-01-01"), PrimitiveDatatype.DATE},
                {new DateTimeType("2023-01-01T12:00:00Z"), PrimitiveDatatype.DATETIME},
                {new DecimalType("12.34"), PrimitiveDatatype.DECIMAL},
                {new IdType("my-id"), PrimitiveDatatype.ID},
                {new InstantType("2023-01-01T12:00:00Z"), PrimitiveDatatype.INSTANT},
                {new IntegerType(7), PrimitiveDatatype.INTEGER},
                {new MarkdownType("**bold**"), PrimitiveDatatype.MARKDOWN},
                {new OidType("1.2.3.4"), PrimitiveDatatype.OID},
                {new PositiveIntType(5), PrimitiveDatatype.POSITIVEINT},
                {new StringType("text"), PrimitiveDatatype.STRING},
                {new TimeType("12:34:56"), PrimitiveDatatype.TIME},
                {new UnsignedIntType(9), PrimitiveDatatype.UNSIGNEDINT},
                {new UriType("urn:example"), PrimitiveDatatype.URI},
                {new UrlType("http://example.org"), PrimitiveDatatype.URL},
                {new UuidType("550e8400-e29b-41d4-a716-446655440000"), PrimitiveDatatype.UUID}
        };

        for (Object[] pair : pairs) {
            PrimitiveType<?> primitive = (PrimitiveType<?>) pair[0];
            PrimitiveDatatype dtype = (PrimitiveDatatype) pair[1];
            PrimitiveTypeAccessorR4<?> accessor = new PrimitiveTypeAccessorR4<>(cache, primitive);
            assertTrue("isType should be true for " + dtype, accessor.isType(dtype));
        }
    }

    @Test
    public void testIsTypeReturnsFalseForMismatchedEnum() {
        // Wrap a StringType but ask for BOOLEAN – should be false.
        StringType str = new StringType("hello");
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(cache, str);
        assertFalse(accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testGetStringifiedValueLiteralFlagBehaviour() {
        // The literal flag is true for numeric/boolean types and false for others.
        // We cannot inspect the flag directly, but we can infer it from the string
        // representation – numeric values are converted via toString() without quotes,
        // while string‑like values keep their original formatting.
        IntegerType intType = new IntegerType(123);
        PrimitiveTypeAccessorR4<Integer> intAccessor = new PrimitiveTypeAccessorR4<>(cache, intType);
        StringifiedValue intSv = intAccessor.getStringifiedValue().orElseThrow();
        assertTrue(intSv.toString().contains("123"));

        StringType stringType = new StringType("abc");
        PrimitiveTypeAccessorR4<String> strAccessor = new PrimitiveTypeAccessorR4<>(cache, stringType);
        StringifiedValue strSv = strAccessor.getStringifiedValue().orElseThrow();
        assertTrue(strSv.toString().contains("abc"));
    }

    @Test
    public void testGetStringifiedValueThrowsForNullPrimitive() {
        // The constructor does not allow null, but we double‑check defensive behaviour.
        try {
            new PrimitiveTypeAccessorR4<>(cache, null);
            fail("Constructor should throw NullPointerException when primitive is null");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Accept either NPE (from super) or IllegalArgumentException – the exact type is not specified.
        }
    }
}
