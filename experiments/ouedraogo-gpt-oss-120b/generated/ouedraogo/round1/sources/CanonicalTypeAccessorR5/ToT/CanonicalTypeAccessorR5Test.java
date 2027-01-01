package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR5Test {

    /**
     * Very small stub implementation of {@link IAccessorCache} used only for
     * constructing the accessor hierarchy.  The real cache behaviour is not part
     * of the contract of {@link CanonicalTypeAccessorR5#getValue()}, therefore a
     * no‑op implementation is sufficient for the unit tests.
     */
    private static class DummyAccessorCache implements IAccessorCache {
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
     * Verify that {@link CanonicalTypeAccessorR5#getValue()} returns an
     * {@link Optional} containing the exact string that was set on the wrapped
     * {@link CanonicalType} instance.
     */
    @Test
    public void getValue_returnsPresentOptional_whenCanonicalHasValue() {
        // Arrange
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile|1.2.3";
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(expected); // CanonicalType provides setValue(String)

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(DUMMY_CACHE, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Optional should be present when CanonicalType has a value", result.isPresent());
        assertEquals("Returned value must match the value stored in CanonicalType", expected, result.get());
    }

    /**
     * Verify that {@link CanonicalTypeAccessorR5#getValue()} returns an empty
     * {@link Optional} when the wrapped {@link CanonicalType} does not contain a
     * value.
     */
    @Test
    public void getValue_returnsEmptyOptional_whenCanonicalHasNoValue() {
        // Arrange
        CanonicalType canonical = new CanonicalType(); // by default has no value
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(DUMMY_CACHE, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertFalse("Optional should be empty when CanonicalType has no value", result.isPresent());
    }

    /**
     * The constructor forwards the {@link CanonicalType} to the superclass
     * {@link UriTypeAccessorR5}.  The superclass constructor expects a
     * {@link org.hl7.fhir.r5.model.UriType} – {@link CanonicalType} is a subclass
     * of {@code UriType}.  This test merely ensures that the constructor does not
     * throw when supplied with a valid cache and a non‑null {@code CanonicalType}.
     */
    @Test
    public void constructor_acceptsValidArguments() {
        // Arrange
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("urn:example:test");

        // Act / Assert – no exception should be thrown
        new CanonicalTypeAccessorR5(DUMMY_CACHE, canonical);
    }

    /**
     * Passing {@code null} for the {@code CanonicalType} argument should result in
     * a {@link NullPointerException}.  The superclass constructor will attempt to
     * treat the argument as a {@code UriType}, which cannot be {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCanonicalIsNull() {
        // Act
        new CanonicalTypeAccessorR5(DUMMY_CACHE, null);
    }

    /**
     * Passing {@code null} for the cache argument is not explicitly documented,
     * but the superclass chain stores the cache in {@link Accessor}.  The
     * implementation of {@code Accessor} does not guard against {@code null},
     * therefore a {@link NullPointerException} is expected.
     */
    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        // Arrange
        CanonicalType canonical = new CanonicalType();

        // Act
        new CanonicalTypeAccessorR5(null, canonical);
    }
}
