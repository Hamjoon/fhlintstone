package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PrimitiveTypeAccessorR5Test {

    // -------------------------------------------------------------------------
    // Public API extracted from PrimitiveTypeAccessorR5
    // -------------------------------------------------------------------------
    // 1. Constructor
    //    PrimitiveTypeAccessorR5(IAccessorCache cache, PrimitiveType<T> type)
    //
    // 2. boolean isType(PrimitiveDatatype checkType)
    //
    // 3. Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException
    // -------------------------------------------------------------------------

    /** Helper to create a minimal mock cache – the cache is not used by the
     *  methods under test, but the accessor hierarchy requires a non‑null
     *  instance. */
    private static IAccessorCache mockCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    // -------------------------------------------------------------------------
    // Basic tests for isType(...)
    // -------------------------------------------------------------------------

    @Test
    public void testIsTypeReturnsTrueForMatchingPrimitive() {
        // BooleanType ↔ PrimitiveDatatype.BOOLEAN
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR5<Boolean> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), bool);
        assertTrue("isType should return true for matching BooleanType", accessor.isType(PrimitiveDatatype.BOOLEAN));

        // IntegerType ↔ PrimitiveDatatype.INTEGER
        IntegerType intt = new IntegerType(42);
        accessor = new PrimitiveTypeAccessorR5<>(mockCache(), intt);
        assertTrue(accessor.isType(PrimitiveDatatype.INTEGER));

        // StringType ↔ PrimitiveDatatype.STRING
        StringType str = new StringType("hello");
        accessor = new PrimitiveTypeAccessorR5<>(mockCache(), str);
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsTypeReturnsFalseForMismatchingPrimitive() {
        // BooleanType tested against INTEGER – should be false
        BooleanType bool = new BooleanType(false);
        PrimitiveTypeAccessorR5<Boolean> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), bool);
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));

        // IntegerType tested against STRING – should be false
        IntegerType intt = new IntegerType(7);
        accessor = new PrimitiveTypeAccessorR5<>(mockCache(), intt);
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test(expected = NullPointerException.class)
    public void testIsTypeWithNullArgumentThrowsNPE() {
        // Passing null should trigger a NPE before the switch statement
        StringType str = new StringType("test");
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), str);
        accessor.isType(null);
    }

    // -------------------------------------------------------------------------
    // Basic tests for getStringifiedValue()
    // -------------------------------------------------------------------------

    @Test
    public void testGetStringifiedValueReturnsEmptyWhenPrimitiveIsEmpty() {
        // An empty StringType has no value set
        StringType emptyString = new StringType();
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), emptyString);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertFalse("Result should be empty for an empty primitive", result.isPresent());
    }

    @Test
    public void testGetStringifiedValueForBoolean() throws UnsupportedTypeException {
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR5<Boolean> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), bool);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertNotNull(sv);
        // The toString() of StringifiedValue is not defined; we only assert that we got an instance.
    }

    @Test
    public void testGetStringifiedValueForInteger() throws UnsupportedTypeException {
        IntegerType intt = new IntegerType(123);
        PrimitiveTypeAccessorR5<Integer> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), intt);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertNotNull(sv);
    }

    @Test
    public void testGetStringifiedValueForString() throws UnsupportedTypeException {
        StringType str = new StringType("sample");
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), str);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertNotNull(sv);
    }

    @Test
    public void testGetStringifiedValueForDecimal() throws UnsupportedTypeException {
        DecimalType dec = new DecimalType("12.34");
        PrimitiveTypeAccessorR5<java.math.BigDecimal> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), dec);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
    }

    @Test
    public void testGetStringifiedValueForUrl() throws UnsupportedTypeException {
        UrlType url = new UrlType("http://example.org");
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), url);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
    }

    // -------------------------------------------------------------------------
    // Edge case: unsupported primitive type for string conversion
    // -------------------------------------------------------------------------

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueThrowsForUnsupportedType() throws UnsupportedTypeException {
        // Base64BinaryType is not covered in the switch → should throw
        Base64BinaryType binary = new Base64BinaryType(new byte[]{0x01, 0x02});
        PrimitiveTypeAccessorR5<byte[]> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), binary);
        accessor.getStringifiedValue(); // expect exception
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for the constructor (ensuring no unexpected
    // exceptions are thrown for typical usage)
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorAcceptsVariousPrimitiveTypes() {
        // The constructor should accept any PrimitiveType without throwing.
        PrimitiveType<?>[] samples = {
                new BooleanType(false),
                new IntegerType(0),
                new StringType("x"),
                new DecimalType("0.0"),
                new UrlType("http://test")
        };
        for (PrimitiveType<?> pt : samples) {
            PrimitiveTypeAccessorR5<?> accessor = new PrimitiveTypeAccessorR5<>(mockCache(), pt);
            assertNotNull("Accessor should be created", accessor);
        }
    }
}
