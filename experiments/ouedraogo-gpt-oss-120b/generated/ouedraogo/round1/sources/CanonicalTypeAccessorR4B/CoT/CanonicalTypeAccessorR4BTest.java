package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Public methods of {@link CanonicalTypeAccessorR4B} (including inherited constructors):
 *
 * <pre>
 * 1. public CanonicalTypeAccessorR4B(IAccessorCache cache, CanonicalType canonicalType)
 *    – constructs a new accessor wrapping the supplied {@link CanonicalType}.
 *
 * 2. public Optional<String> getValue()
 *    – returns an {@link Optional} containing the canonical string value if present,
 *      otherwise {@link Optional#empty()}.
 * </pre>
 *
 * The tests below cover the normal behaviour, edge‑cases and expected exception
 * handling for each of the public methods.
 */
public class CanonicalTypeAccessorR4BTest {

    /** Minimal stub implementation of {@link IAccessorCache} – the accessor under test does not
     *  interact with the cache, so returning {@code null} is sufficient. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache dummyCache = new DummyCache();

    /** ----------------------------------------------------------------------
     *  Constructor tests
     *  ---------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldCreateInstance_WhenArgumentsAreNonNull() {
        CanonicalType canonical = new CanonicalType();               // empty, but non‑null
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);
        assertNotNull("Accessor instance must be created", accessor);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_ShouldThrow_NullCache() {
        CanonicalType canonical = new CanonicalType();
        new CanonicalTypeAccessorR4B(null, canonical);              // cache is null → NPE
    }

    @Test(expected = NullPointerException.class)
    public void constructor_ShouldThrow_NullCanonicalType() {
        new CanonicalTypeAccessorR4B(dummyCache, null);              // canonicalType is null → NPE
    }

    /** ----------------------------------------------------------------------
     *  getValue() normal‑path tests
     *  ---------------------------------------------------------------------- */

    @Test
    public void getValue_ShouldReturnEmpty_WhenCanonicalHasNoValue() {
        CanonicalType canonical = new CanonicalType();               // no value set
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);

        Optional<String> result = accessor.getValue();

        assertFalse("Optional should be empty when canonical has no value", result.isPresent());
    }

    @Test
    public void getValue_ShouldReturnValue_WhenCanonicalHasValue() {
        CanonicalType canonical = new CanonicalType();
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        canonical.setValue(expected);                               // set a non‑empty value

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);
        Optional<String> result = accessor.getValue();

        assertTrue("Optional should contain a value", result.isPresent());
        assertEquals("Returned value must match the canonical's value", expected, result.get());
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case tests for getValue()
     *  ---------------------------------------------------------------------- */

    @Test
    public void getValue_ShouldReturnEmpty_WhenCanonicalValueIsNullExplicitly() {
        // Some FHIR implementations allow explicit null via setValue(null);
        // The accessor must treat this as “no value”.
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(null);                                   // explicitly clear the value

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);
        Optional<String> result = accessor.getValue();

        assertFalse("Optional should be empty when canonical value is null", result.isPresent());
    }

    @Test
    public void getValue_ShouldReturnEmptyString_WhenCanonicalValueIsEmptyString() {
        // An empty string is a legitimate value in the FHIR model; the accessor should
        // still wrap it in an Optional (not treat it as absent).
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("");                                     // empty string value

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);
        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present for empty string value", result.isPresent());
        assertEquals("Returned value must be the empty string", "", result.get());
    }

    /** ----------------------------------------------------------------------
     *  Additional sanity checks (to ensure no hidden side‑effects)
     *  ---------------------------------------------------------------------- */

    @Test
    public void getValue_ShouldBeIdempotent_OnRepeatedCalls() {
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("urn:uuid:1234-5678-90ab-cdef");
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);

        Optional<String> first = accessor.getValue();
        Optional<String> second = accessor.getValue();

        assertEquals("First and second calls must return equal Optionals", first, second);
    }
}
