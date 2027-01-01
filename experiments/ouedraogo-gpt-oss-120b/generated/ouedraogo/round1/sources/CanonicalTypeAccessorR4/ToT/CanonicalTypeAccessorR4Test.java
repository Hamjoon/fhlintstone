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
 * <p>Only the public behaviour of {@code CanonicalTypeAccessorR4} is exercised.
 * All dependencies are created with real objects – no mocking or subclassing of
 * library interfaces is performed, as required by the task description.</p>
 */
public class CanonicalTypeAccessorR4Test {

    /**
     * Minimal {@link IAccessorCache} implementation that satisfies the constructor
     * contract without participating in the test logic.  All methods return {@code null}
     * because the cache is not consulted by {@code getValue()}.
     */
    private static final class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private static final IAccessorCache DUMMY_CACHE = new DummyAccessorCache();

    /**
     * Typical case – the wrapped {@link CanonicalType} contains a non‑empty value.
     * The accessor must return an {@link Optional} containing the exact same string.
     */
    @Test
    public void getValue_whenCanonicalHasNonEmptyValue_returnsOptionalWithValue() {
        // Arrange
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        CanonicalType canonical = new CanonicalType(expected);
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(DUMMY_CACHE, canonical);

        // Act
        Optional<String> actual = accessor.getValue();

        // Assert
        assertTrue("Expected Optional to be present", actual.isPresent());
        assertEquals("Returned value differs from the one set in CanonicalType", expected, actual.get());
    }

    /**
     * Edge case – the wrapped {@link CanonicalType} has an empty string as its value.
     * According to the FHIR model, {@code hasValue()} is {@code true} for an empty
     * string, therefore the accessor should still return a present {@link Optional}.
     */
    @Test
    public void getValue_whenCanonicalHasEmptyString_returnsOptionalPresentWithEmptyString() {
        // Arrange
        String expected = "";
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(expected); // explicitly set empty string
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(DUMMY_CACHE, canonical);

        // Act
        Optional<String> actual = accessor.getValue();

        // Assert
        assertTrue("Optional should be present even for empty string", actual.isPresent());
        assertEquals("Returned value should be the empty string", expected, actual.get());
    }

    /**
     * Edge case – the wrapped {@link CanonicalType} does not have a value set.
     * The accessor must return {@link Optional#empty()}.
     */
    @Test
    public void getValue_whenCanonicalHasNoValue_returnsOptionalEmpty() {
        // Arrange
        CanonicalType canonical = new CanonicalType(); // no value set
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(DUMMY_CACHE, canonical);

        // Act
        Optional<String> actual = accessor.getValue();

        // Assert
        assertFalse("Optional should be empty when CanonicalType has no value", actual.isPresent());
    }

    /**
     * Defensive test – passing {@code null} for the cache should result in a
     * {@link NullPointerException}.  The class does not explicitly guard against
     * a null cache, but the super‑constructor will throw NPE when it attempts to
     * store the cache reference.  Verifying this behaviour ensures that callers
     * are aware of the contract.
     */
    @Test(expected = NullPointerException.class)
    public void constructor_whenCacheIsNull_throwsNullPointerException() {
        // Arrange
        CanonicalType canonical = new CanonicalType("http://example.org");

        // Act
        new CanonicalTypeAccessorR4(null, canonical);

        // Exception is expected – no further assertions.
    }

    /**
     * Defensive test – passing {@code null} for the {@link CanonicalType}
     * should also result in a {@link NullPointerException}.  The super‑constructor
     * expects a non‑null {@code UriType} (the concrete type of {@code canonical}
     * implements {@code UriType}), and the field assignment in this class will
     * fail with NPE.
     */
    @Test(expected = NullPointerException.class)
    public void constructor_whenCanonicalIsNull_throwsNullPointerException() {
        // Act
        new CanonicalTypeAccessorR4(DUMMY_CACHE, null);

        // Exception is expected – no further assertions.
    }

    /**
     * Sanity check – the accessor stores the exact {@link CanonicalType} instance
     * passed to the constructor.  By calling {@code getValue()} we indirectly verify
     * that the internal reference is the same object.
     */
    @Test
    public void constructor_preservesCanonicalReference() {
        // Arrange
        String value = "urn:uuid:1234-5678-90ab-cdef";
        CanonicalType canonical = new CanonicalType(value);
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(DUMMY_CACHE, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue(result.isPresent());
        assertEquals(value, result.get());
    }
}
