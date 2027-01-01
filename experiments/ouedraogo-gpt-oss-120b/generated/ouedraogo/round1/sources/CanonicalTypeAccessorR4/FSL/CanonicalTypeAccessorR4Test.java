package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR4Test {

    /** Minimal stub for IAccessorCache – the accessor under test does not use the cache
     *  for the {@code getValue()} method, so returning {@code null} is sufficient. */
    private static class StubAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new StubAccessorCache();

    @Test
    public void getValue_returnsPresentOptionalWhenCanonicalHasValue() {
        // arrange
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        CanonicalType canonical = new CanonicalType(expected);
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        // act
        Optional<String> result = accessor.getValue();

        // assert
        assertTrue("Optional should be present when CanonicalType has a value", result.isPresent());
        assertEquals("Returned value should match the CanonicalType's value", expected, result.get());
    }

    @Test
    public void getValue_returnsEmptyOptionalWhenCanonicalHasNoValue() {
        // arrange
        CanonicalType canonical = new CanonicalType(); // no value set
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        // act
        Optional<String> result = accessor.getValue();

        // assert
        assertFalse("Optional should be empty when CanonicalType has no value", result.isPresent());
    }

    @Test
    public void getValue_returnsPresentOptionalForEmptyStringValue() {
        // arrange
        CanonicalType canonical = new CanonicalType("");
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        // act
        Optional<String> result = accessor.getValue();

        // assert
        assertTrue("Optional should be present even if the value is an empty string", result.isPresent());
        assertEquals("Returned value should be the empty string", "", result.get());
    }

    @Test
    public void getValueDoesNotMutateUnderlyingCanonicalType() {
        // arrange
        String initial = "urn:example:initial";
        CanonicalType canonical = new CanonicalType(initial);
        CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonical);

        // act
        Optional<String> opt = accessor.getValue();
        // mutate the original CanonicalType after the call
        canonical.setValue("urn:example:changed");

        // assert
        assertTrue(opt.isPresent());
        assertEquals("Value observed through accessor should reflect the state at call time", initial, opt.get());
        // a second call reflects the mutated state
        assertEquals("Second call should see the mutated value", "urn:example:changed", accessor.getValue().get());
    }

    @Test
    public void equalsAndHashCode_behaveAsExpected() {
        // Two accessors wrapping the *same* CanonicalType instance should be equal
        CanonicalType shared = new CanonicalType("same");
        CanonicalTypeAccessorR4 accessorA = new CanonicalTypeAccessorR4(cache, shared);
        CanonicalTypeAccessorR4 accessorB = new CanonicalTypeAccessorR4(cache, shared);

        assertEquals("Accessors wrapping the same CanonicalType instance should be equal", accessorA, accessorB);
        assertEquals("Hash codes must match for equal objects", accessorA.hashCode(), accessorB.hashCode());

        // Different CanonicalType instances (even with same string) should not be equal
        CanonicalType other = new CanonicalType("same");
        CanonicalTypeAccessorR4 accessorC = new CanonicalTypeAccessorR4(cache, other);

        assertNotEquals("Accessors wrapping different CanonicalType instances should not be equal", accessorA, accessorC);
        // equality must be symmetric and handle null / different types
        assertNotEquals("Accessor must not be equal to null", accessorA, null);
        assertNotEquals("Accessor must not be equal to an unrelated type", accessorA, "some string");
    }
}
