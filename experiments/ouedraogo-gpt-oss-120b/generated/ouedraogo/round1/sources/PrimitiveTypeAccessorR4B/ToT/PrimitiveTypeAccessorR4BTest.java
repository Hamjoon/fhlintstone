package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4b.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PrimitiveTypeAccessorR4B}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Correct {@code isType} detection for a representative subset of {@link PrimitiveDatatype}s.</li>
 *   <li>Behaviour of {@code getStringifiedValue} for
 *       <ul>
 *           <li>an empty primitive (should return {@link Optional#empty()})</li>
 *           <li>a supported primitive (should return a non‑empty {@link Optional})</li>
 *           <li>an unsupported primitive (should throw {@link UnsupportedTypeException})</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>A tiny concrete implementation of {@link IAccessorCache} is provided because the
 * production code expects a cache instance, but the cache is not used by the
 * methods under test.</p>
 */
public class PrimitiveTypeAccessorR4BTest {

    /**
     * Very small {@link IAccessorCache} implementation that satisfies the contract
     * without performing any caching logic.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not needed for the current tests
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null; // not needed for the current tests
        }
    }

    private final IAccessorCache cache = new SimpleAccessorCache();

    /* --------------------------------------------------------------------- */
    /*                     Tests for isType(..)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void isTypeShouldReturnTrueForMatchingPrimitive() {
        // BooleanType should be recognised as BOOLEAN
        BooleanType booleanType = new BooleanType(true);
        PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(cache, booleanType);

        assertTrue("BooleanType must be recognised as BOOLEAN", accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void isTypeShouldReturnFalseWhenPrimitiveDoesNotMatch() {
        // StringType is NOT a BOOLEAN
        StringType stringType = new StringType("hello");
        PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(cache, stringType);

        assertFalse("StringType must NOT be recognised as BOOLEAN", accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void isTypeHandlesAllSupportedEnumValues() {
        // Verify a handful of distinct enum‑primitive pairs.
        Object[][] data = {
                {new Base64BinaryType(new byte[]{1, 2, 3}), PrimitiveDatatype.BASE64BINARY},
                {new CodeType("my-code"), PrimitiveDatatype.CODE},
                {new DateType("2023-01-01"), PrimitiveDatatype.DATE},
                {new DecimalType("12.34"), PrimitiveDatatype.DECIMAL},
                {new IntegerType(42), PrimitiveDatatype.INTEGER},
                {new UrlType("http://example.org"), PrimitiveDatatype.URL},
                {new UuidType("urn:uuid:1234"), PrimitiveDatatype.UUID}
        };

        for (Object[] entry : data) {
            @SuppressWarnings("unchecked")
            PrimitiveType<?> primitive = (PrimitiveType<?>) entry[0];
            PrimitiveDatatype expected = (PrimitiveDatatype) entry[1];

            PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(cache, primitive);
            assertTrue(
                    "Primitive " + primitive.getClass().getSimpleName() + " should be recognised as " + expected,
                    accessor.isType(expected)
            );
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void isTypeShouldThrowForUnsupportedEnumValue() {
        // The enum cannot be extended at runtime, therefore we simulate the
        // default branch by passing {@code null}. The method will hit the
        // default case and throw IllegalArgumentException.
        PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(cache, new BooleanType(true));
        accessor.isType(null);
    }

    /* --------------------------------------------------------------------- */
    /*                 Tests for getStringifiedValue(..)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void getStringifiedValueReturnsEmptyForEmptyPrimitive() throws Exception {
        // An un‑initialised StringType is considered empty.
        StringType emptyString = new StringType();
        PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(cache, emptyString);

        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertNotNull("Result must not be null", result);
        assertFalse("Empty primitive should yield Optional.empty()", result.isPresent());
    }

    @Test
    public void getStringifiedValueReturnsValueForSupportedPrimitive() throws Exception {
        // BooleanType is supported and has a literal representation.
        BooleanType bool = new BooleanType(false);
        PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(cache, bool);

        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue("Supported primitive must produce a non‑empty Optional", opt.isPresent());

        StringifiedValue sv = opt.get();
        assertNotNull("StringifiedValue must not be null", sv);
        // The concrete StringifiedValue implementation provides a useful toString()
        // that contains the original value; we assert that the string representation
        // contains the expected boolean literal.
        assertTrue("StringifiedValue.toString() should contain the boolean value",
                sv.toString().contains("false"));
    }

    @Test
    public void getStringifiedValueThrowsForUnsupportedPrimitive() {
        // Base64BinaryType is NOT covered by the switch in getStringifiedValue.
        Base64BinaryType binary = new Base64BinaryType(new byte[]{1, 2, 3});
        PrimitiveTypeAccessorR4B accessor = new PrimitiveTypeAccessorR4B(cache, binary);

        try {
            accessor.getStringifiedValue();
            fail("Expected UnsupportedTypeException for Base64BinaryType");
        } catch (UnsupportedTypeException e) {
            // Expected exception – verify that the message mentions the offending object.
            assertTrue(e.getMessage().contains("Base64BinaryType"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
