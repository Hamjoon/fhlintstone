package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link CanonicalTypeAccessorR4}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>basic construction</li>
 *   <li>normal behaviour of {@link CanonicalTypeAccessorR4#getValue()}</li>
 *   <li>edge cases such as absent value, empty string and null underlying model</li>
 *   <li>exception handling (NullPointerException when the wrapped {@link CanonicalType}
 *       is {@code null})</li>
 * </ul>
 */
public class CanonicalTypeAccessorR4Test {

    /** Minimal stub implementation of {@link IAccessorCache}. */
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

    private static final IAccessorCache DUMMY_CACHE = new DummyCache();

    /**
     * Helper that creates a {@link CanonicalTypeAccessorR4} for the given string value.
     *
     * @param value the value to store in the wrapped {@link CanonicalType};
     *              may be {@code null} to create an empty {@link CanonicalType}
     * @return a ready‑to‑use accessor
     */
    private CanonicalTypeAccessorR4 createAccessor(String value) {
        CanonicalType ct = new CanonicalType();
        if (value != null) {
            ct.setValue(value);
        }
        return new CanonicalTypeAccessorR4(DUMMY_CACHE, ct);
    }

    /* --------------------------------------------------------------------- */
    /*  Basic functional tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void getValue_returnsOptionalWithValue_whenCanonicalHasValue() {
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        CanonicalTypeAccessorR4 accessor = createAccessor(expected);

        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present", result.isPresent());
        assertEquals("Returned value must match the canonical value", expected, result.get());
    }

    @Test
    public void getValue_returnsEmptyOptional_whenCanonicalHasNoValue() {
        CanonicalTypeAccessorR4 accessor = createAccessor(null); // CanonicalType without a value

        Optional<String> result = accessor.getValue();

        assertFalse("Optional should be empty when no value is set", result.isPresent());
    }

    @Test
    public void getValue_reflectsChangesToUnderlyingCanonicalType() {
        String first = "urn:example:first";
        String second = "urn:example:second";

        CanonicalType ct = new CanonicalType();
        ct.setValue(first);
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(DUMMY_CACHE, ct);

        // first read
        assertEquals(Optional.of(first), accessor.getValue());

        // mutate underlying model
        ct.setValue(second);

        // second read – accessor should see the updated value
        assertEquals(Optional.of(second), accessor.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case tests                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void getValue_returnsOptionalWithEmptyString_whenValueIsEmpty() {
        CanonicalTypeAccessorR4 accessor = createAccessor("");

        Optional<String> result = accessor.getValue();

        // HAPI's CanonicalType treats empty string as a present value.
        assertTrue("Optional should be present even for empty string", result.isPresent());
        assertEquals("Value should be the empty string", "", result.get());
    }

    @Test(expected = NullPointerException.class)
    public void getValue_throwsNPE_whenWrappedCanonicalTypeIsNull() {
        // Construct accessor with a null CanonicalType – this is allowed by the
        // constructor (no explicit check), but any call to getValue() must NPE.
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(DUMMY_CACHE, null);
        accessor.getValue(); // should throw NullPointerException
    }

    /* --------------------------------------------------------------------- */
    /*  Constructor behaviour verification (basic sanity)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_acceptsNonNullCacheAndCanonical() {
        CanonicalType ct = new CanonicalType();
        ct.setValue("some:value");
        // No exception expected
        new CanonicalTypeAccessorR4(DUMMY_CACHE, ct);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        // The super‑constructor of BaseAccessorR4 expects a non‑null cache;
        // passing null should result in a NullPointerException during object
        // creation (or later when the cache is used). The exact moment is
        // implementation dependent; we assert that an NPE is thrown.
        new CanonicalTypeAccessorR4(null, new CanonicalType());
    }
}
