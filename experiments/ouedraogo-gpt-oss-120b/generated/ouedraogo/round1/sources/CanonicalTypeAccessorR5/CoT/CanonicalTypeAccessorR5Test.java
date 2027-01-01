package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR5Test {

    /** Simple dummy implementation of {@link IAccessorCache} used by the tests. */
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

    /*** -----------------------------------------------------------------------
     *  Public method list (extracted from CanonicalTypeAccessorR5)
     *
     *  1. CanonicalTypeAccessorR5(IAccessorCache cache, CanonicalType canonicalType)
     *  2. Optional<String> getValue()
     *  -----------------------------------------------------------------------
     */

    /*** -----------------------------------------------------------------------
     *  Basic functionality tests
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testGetValue_WhenCanonicalHasValue_ShouldReturnOptionalWithValue() {
        // Arrange
        IAccessorCache cache = new DummyAccessorCache();
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        CanonicalType canonical = new CanonicalType(expected);
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Expected value to be present", result.isPresent());
        assertEquals("Returned value does not match the one set in CanonicalType", expected, result.get());
    }

    @Test
    public void testGetValue_WhenCanonicalHasNoValue_ShouldReturnEmptyOptional() {
        // Arrange
        IAccessorCache cache = new DummyAccessorCache();
        CanonicalType canonical = new CanonicalType(); // no value set
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertFalse("Expected optional to be empty when CanonicalType has no value", result.isPresent());
    }

    @Test
    public void testGetValue_WhenCanonicalValueIsEmptyString_ShouldReturnOptionalWithEmptyString() {
        // Arrange
        IAccessorCache cache = new DummyAccessorCache();
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("");               // explicitly set empty string
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache, canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Empty string is a legitimate value, Optional should be present", result.isPresent());
        assertEquals("Expected empty string as the value", "", result.get());
    }

    /*** -----------------------------------------------------------------------
     *  Edge‑case / exception tests
     *  -----------------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ShouldThrowNPE() {
        // Arrange
        CanonicalType canonical = new CanonicalType("http://example.org");
        // Act
        new CanonicalTypeAccessorR5(null, canonical);
        // Exception is expected
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCanonicalType_ShouldThrowNPE() {
        // Arrange
        IAccessorCache cache = new DummyAccessorCache();
        // Act
        new CanonicalTypeAccessorR5(cache, null);
        // Exception is expected
    }

    /*** -----------------------------------------------------------------------
     *  Additional sanity checks (e.g., toString inherited from BaseAccessorR5)
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testToString_DoesNotThrowAndContainsClassName() {
        // Arrange
        IAccessorCache cache = new DummyAccessorCache();
        CanonicalType canonical = new CanonicalType("http://example.org");
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache, canonical);

        // Act
        String stringRepresentation = accessor.toString();

        // Assert
        assertNotNull("toString() should never return null", stringRepresentation);
        assertTrue("toString() should contain the class simple name",
                stringRepresentation.contains(CanonicalTypeAccessorR5.class.getSimpleName()));
    }
}
