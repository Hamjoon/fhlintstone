package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR4Test {

    /** Helper to create a dummy cache – the real cache behaviour is not needed for these tests. */
    private static IAccessorCache dummyCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /* --------------------------------------------------------------------- */
    /*  Public method list (extracted from CanonicalTypeAccessorR4)         */
    /* --------------------------------------------------------------------- */
    // public CanonicalTypeAccessorR4(IAccessorCache cache, CanonicalType canonicalType)
    // public Optional<String> getValue()

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructor_doesNotThrow() {
        IAccessorCache cache = dummyCache();
        CanonicalType canonical = new CanonicalType("http://example.org/fhir/StructureDefinition/MyProfile");
        // simply constructing should not raise an exception
        new CanonicalTypeAccessorR4(cache, canonical);
    }

    @Test
    public void testGetValue_whenCanonicalHasValue_returnsOptionalWithValue() {
        IAccessorCache cache = dummyCache();
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        CanonicalType canonical = new CanonicalType(expected); // hasValue() will be true
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present when value is set", result.isPresent());
        assertEquals("Returned value must match the canonical's value", expected, result.get());
    }

    @Test
    public void testGetValue_whenCanonicalHasNoValue_returnsEmptyOptional() {
        IAccessorCache cache = dummyCache();
        CanonicalType canonical = new CanonicalType(); // no value set, hasValue() == false
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        Optional<String> result = accessor.getValue();

        assertFalse("Optional should be empty when canonical has no value", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNullPointerException() {
        // The class does not guard against a null cache, so a NPE is expected
        CanonicalType canonical = new CanonicalType("http://example.org/fhir/StructureDefinition/MyProfile");
        new CanonicalTypeAccessorR4(null, canonical);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCanonical_throwsNullPointerException() {
        // Passing a null CanonicalType should also result in NPE (super constructor will NPE)
        IAccessorCache cache = dummyCache();
        new CanonicalTypeAccessorR4(cache, null);
    }

    @Test
    public void testGetValue_multipleCalls_returnConsistentResult() {
        IAccessorCache cache = dummyCache();
        String value = "http://example.org/fhir/StructureDefinition/Repeated";
        CanonicalType canonical = new CanonicalType(value);
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertEquals("First call result should equal second call result", first, second);
        assertTrue(first.isPresent());
        assertEquals(value, first.get());
    }

    @Test
    public void testGetValue_whenValueIsEmptyString_returnsOptionalWithEmptyString() {
        IAccessorCache cache = dummyCache();
        CanonicalType canonical = new CanonicalType(""); // empty string is still a value
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present even if the value is an empty string", result.isPresent());
        assertEquals("Returned value must be the empty string", "", result.get());
    }
}
