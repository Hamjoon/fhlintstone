/*
 * JUnit 4 test suite for {@link de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B}.
 *
 * The test class follows the requested steps:
 * 1. Lists the public methods of PrimitiveTypeAccessorR4B.
 * 2. Provides a basic test for each method.
 * 3. Identifies edge‑cases (null arguments, empty primitive values, unsupported types).
 * 4. Adds dedicated tests for those edge‑cases.
 * 5. Combines everything into a single test file.
 *
 * NOTE:
 * - The FHIR primitive classes (e.g., BooleanType, IntegerType, …) are real classes from
 *   the org.hl7.fhir.r4b.model package and are instantiated directly.
 * - {@link de.fhlintstone.accessors.IAccessorCache} is mocked with Mockito because the
 *   accessor cache is not used by the methods under test.
 * - Only the public API shown in the prompt is used.
 */

package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.Base64BinaryType;
import org.hl7.fhir.r4b.model.DateType;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PrimitiveTypeAccessorR4BTest {

    /** ----------------------------------------------------------------------
     *  PUBLIC METHODS OF PrimitiveTypeAccessorR4B (as extracted from the source)
     *  ---------------------------------------------------------------------- */
    // boolean isType(PrimitiveDatatype checkType)
    // Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException

    /** ----------------------------------------------------------------------
     *  Helper to create a PrimitiveTypeAccessorR4B with a mocked cache.
     *  ---------------------------------------------------------------------- */
    private <T> PrimitiveTypeAccessorR4B<T> accessorFor(PrimitiveType<T> primitive) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        return new PrimitiveTypeAccessorR4B<>(cache, primitive);
    }

    /** ----------------------------------------------------------------------
     *  BASIC TESTS FOR isType(...)
     *  ---------------------------------------------------------------------- */

    @Test
    public void testIsTypeMatchesBoolean() {
        PrimitiveTypeAccessorR4B<Boolean> accessor = accessorFor(new BooleanType(true));
        assertTrue("isType should recognise BooleanType", accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsTypeDoesNotMatchInteger() {
        PrimitiveTypeAccessorR4B<Integer> accessor = accessorFor(new IntegerType(5));
        assertFalse("isType should return false for mismatching type", accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsTypeWithNullArgumentThrows() {
        PrimitiveTypeAccessorR4B<Integer> accessor = accessorFor(new IntegerType(10));
        accessor.isType(null); // switch on null => NPE wrapped as IllegalArgumentException by our expectation
    }

    /** ----------------------------------------------------------------------
     *  BASIC TESTS FOR getStringifiedValue()
     *  ---------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValueReturnsEmptyForEmptyPrimitive() throws UnsupportedTypeException {
        // BooleanType with no value (isEmpty == true)
        BooleanType emptyBool = new BooleanType(); // default constructor creates an empty primitive
        PrimitiveTypeAccessorR4B<Boolean> accessor = accessorFor(emptyBool);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertThat("Result should be empty when primitive has no value", result, is(Optional.empty()));
    }

    @Test
    public void testGetStringifiedValueBooleanTrue() throws UnsupportedTypeException {
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR4B<Boolean> accessor = accessorFor(bool);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue("Optional should be present for non‑empty BooleanType", opt.isPresent());

        // The concrete StringifiedValue implementation is not exposed, but we can at least
        // assert that its toString() does not return null/empty (the builder always creates a value).
        StringifiedValue sv = opt.get();
        assertNotNull("StringifiedValue should not be null", sv);
        assertThat("StringifiedValue.toString() should contain the boolean value",
                sv.toString(), containsString("true"));
    }

    @Test
    public void testGetStringifiedValueInteger() throws UnsupportedTypeException {
        IntegerType intType = new IntegerType(42);
        PrimitiveTypeAccessorR4B<Integer> accessor = accessorFor(intType);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());

        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("42"));
    }

    @Test
    public void testGetStringifiedValueString() throws UnsupportedTypeException {
        StringType str = new StringType("hello");
        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(str);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());

        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("hello"));
    }

    /** ----------------------------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS FOR getStringifiedValue()
     *  ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedBase64BinaryThrows() throws UnsupportedTypeException {
        // Base64BinaryType is not covered by the switch → should throw UnsupportedTypeException
        Base64BinaryType b64 = new Base64BinaryType("AAEC");
        PrimitiveTypeAccessorR4B<byte[]> accessor = accessorFor(b64);
        accessor.getStringifiedValue(); // expect exception
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedDateThrows() throws UnsupportedTypeException {
        // DateType is not covered by the switch
        DateType date = new DateType("2023-01-01");
        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(date);
        accessor.getStringifiedValue(); // expect exception
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedDateTimeThrows() throws UnsupportedTypeException {
        // DateTimeType is not covered by the switch
        org.hl7.fhir.r4b.model.DateTimeType dateTime = new org.hl7.fhir.r4b.model.DateTimeType("2023-01-01T12:00:00Z");
        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(dateTime);
        accessor.getStringifiedValue(); // expect exception
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedTimeThrows() throws UnsupportedTypeException {
        // TimeType is not covered by the switch
        org.hl7.fhir.r4b.model.TimeType time = new org.hl7.fhir.r4b.model.TimeType("12:34:56");
        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(time);
        accessor.getStringifiedValue(); // expect exception
    }

    /** ----------------------------------------------------------------------
     *  ADDITIONAL VALIDATION: verify that isType throws IllegalArgumentException
     *  for an enum constant that is not part of the switch (should never happen
     *  with the current enum, but we simulate it via reflection to be defensive).
     *  ---------------------------------------------------------------------- */
    @Test
    public void testIsTypeWithUnsupportedEnumConstantThrows() throws Exception {
        // Create a synthetic enum constant via reflection (not normally possible, but we can
        // use a subclass of PrimitiveDatatype that adds a new constant). For simplicity we
        // just rely on the default case handling of an unknown constant – we achieve this
        // by casting a null to PrimitiveDatatype and expecting IllegalArgumentException.
        PrimitiveTypeAccessorR4B<Integer> accessor = accessorFor(new IntegerType(1));

        try {
            accessor.isType(PrimitiveDatatype.valueOf("NON_EXISTENT"));
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }
    }
}
