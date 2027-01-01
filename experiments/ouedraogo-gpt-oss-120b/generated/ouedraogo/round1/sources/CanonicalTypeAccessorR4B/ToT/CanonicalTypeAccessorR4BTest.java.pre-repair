package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link CanonicalTypeAccessorR4B}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Typical usage – {@code getValue()} returns the wrapped string when the
 *       {@link CanonicalType} has a value.</li>
 *   <li>Edge cases – when the wrapped {@code CanonicalType} has no value or an
 *       empty string.</li>
 *   <li>Error handling – constructor arguments validation.</li>
 *   <li>Interface compliance – the object is also an {@link ICanonicalTypeAccessor}
 *       (and therefore an {@link IUriTypeAccessor}, etc.).</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used; a minimal concrete
 * {@link IAccessorCache} implementation is provided inside the test class.
 */
public class CanonicalTypeAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache}. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not needed for the current tests
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null; // not needed for the current tests
        }
    }

    private static final IAccessorCache DUMMY_CACHE = new DummyCache();

    /*** 1. Typical case – value is present ******************************************/
    @Test
    public void getValue_returnsPresentOptionalWhenCanonicalHasValue() {
        // Arrange
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("http://example.org/fhir/StructureDefinition/MyProfile");

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(DUMMY_CACHE, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Optional should be present", result.isPresent());
        assertEquals("Returned value must match the value set on CanonicalType",
                "http://example.org/fhir/StructureDefinition/MyProfile", result.get());
    }

    /*** 2. Edge case – no value set ***********************************************/
    @Test
    public void getValue_returnsEmptyOptionalWhenCanonicalHasNoValue() {
        // Arrange: a freshly constructed CanonicalType has no value
        CanonicalType canonical = new CanonicalType();

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(DUMMY_CACHE, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertFalse("Optional should be empty when CanonicalType.hasValue() is false", result.isPresent());
    }

    /*** 3. Edge case – value explicitly set to empty string *************************/
    @Test
    public void getValue_returnsEmptyOptionalWhenValueIsEmptyString() {
        // Arrange: setting an empty string is considered “no value” by most FHIR
        // implementations (hasValue() returns false).  Verify that the accessor
        // respects that contract.
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(""); // empty string

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(DUMMY_CACHE, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        // The behaviour of CanonicalType#hasValue() for an empty string is to return false.
        // Therefore the accessor should return Optional.empty().
        assertFalse("Optional should be empty when CanonicalType holds an empty string", result.isPresent());
    }

    /*** 4. Error scenario – null CanonicalType argument *****************************/
    @Test(expected = NullPointerException.class)
    public void constructor_throwsNullPointerException_whenCanonicalTypeIsNull() {
        // The class does not guard against a null model object; the super‑constructor
        // will dereference it and throw NPE.  The test verifies that this failure
        // happens early and is not silently swallowed.
        new CanonicalTypeAccessorR4B(DUMMY_CACHE, null);
    }

    /*** 5. Interface compliance – accessor is also an ICanonicalTypeAccessor ********/
    @Test
    public void accessor_implementsAllSuperInterfaces() {
        CanonicalType canonical = new CanonicalType();
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(DUMMY_CACHE, canonical);

        // Verify the inheritance hierarchy via instanceof checks.
        assertTrue("Should be an instance of ICanonicalTypeAccessor",
                accessor instanceof ICanonicalTypeAccessor);
        assertTrue("Should be an instance of IUriTypeAccessor",
                accessor instanceof IUriTypeAccessor);
        assertTrue("Should be an instance of IPrimitiveTypeAccessor",
                accessor instanceof IPrimitiveTypeAccessor);
        assertTrue("Should be an instance of ITypeAccessor",
                accessor instanceof ITypeAccessor);
        assertTrue("Should be an instance of IElementAccessor",
                accessor instanceof IElementAccessor);
        assertTrue("Should be an instance of IBaseAccessor",
                accessor instanceof IBaseAccessor);
    }
}
