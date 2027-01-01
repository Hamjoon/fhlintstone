package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CanonicalTypeAccessorR5Test {

    private IAccessorCache mockCache;

    @Before
    public void setUp() {
        // A simple mock is sufficient – the accessor does not interact with the cache in the methods we test.
        mockCache = Mockito.mock(IAccessorCache.class);
    }

    /**
     * Verify that the constructor stores the supplied {@link CanonicalType} instance.
     * The field is private, so we use reflection to inspect it.
     */
    @Test
    public void constructor_shouldStoreCanonicalType() throws Exception {
        CanonicalType canonical = new CanonicalType();
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(mockCache, canonical);

        // Access the private field 'canonicalType' via reflection
        Field field = CanonicalTypeAccessorR5.class.getDeclaredField("canonicalType");
        field.setAccessible(true);
        Object fieldValue = field.get(accessor);

        assertSame("The internal canonicalType reference should be the same instance passed to the constructor",
                canonical, fieldValue);
    }

    /**
     * When the wrapped {@link CanonicalType} does not have a value,
     * {@link CanonicalTypeAccessorR5#getValue()} must return {@link Optional#empty()}.
     */
    @Test
    public void getValue_shouldReturnEmptyWhenCanonicalHasNoValue() {
        CanonicalType canonical = new CanonicalType(); // default has no value
        assertFalse("CanonicalType should initially report no value", canonical.hasValue());

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(mockCache, canonical);
        Optional<String> result = accessor.getValue();

        assertNotNull("Resulting Optional must not be null", result);
        assertFalse("Optional should be empty when CanonicalType has no value", result.isPresent());
    }

    /**
     * When the wrapped {@link CanonicalType} contains a string value,
     * {@link CanonicalTypeAccessorR5#getValue()} must return an {@link Optional}
     * containing exactly that string.
     */
    @Test
    public void getValue_shouldReturnOptionalWithValueWhenCanonicalHasValue() {
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(expected);
        assertTrue("CanonicalType should report having a value after setValue()", canonical.hasValue());

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(mockCache, canonical);
        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present when CanonicalType has a value", result.isPresent());
        assertEquals("Returned value must match the value set on CanonicalType", expected, result.get());
    }

    /**
     * Ensure that calling {@link CanonicalTypeAccessorR5#getValue()} does not modify
     * the underlying {@link CanonicalType} state.
     */
    @Test
    public void getValue_shouldNotMutateCanonicalType() {
        String value = "urn:uuid:1234-5678-90ab-cdef";
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(value);

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(mockCache, canonical);

        // Capture state before the call
        boolean hadValueBefore = canonical.hasValue();
        String valueBefore = canonical.getValue();

        // Invoke getValue()
        Optional<String> result = accessor.getValue();

        // Verify state unchanged
        assertEquals("hasValue() should remain unchanged after getValue()", hadValueBefore, canonical.hasValue());
        assertEquals("Underlying value should remain unchanged after getValue()", valueBefore, canonical.getValue());
        assertTrue("Resulting Optional must contain the expected value", result.isPresent());
        assertEquals(value, result.get());
    }

    /**
     * Edge case: a CanonicalType that explicitly holds an empty string.
     * According to the FHIR model, an empty string is still a value, so the accessor
     * should return an Optional containing the empty string.
     */
    @Test
    public void getValue_shouldReturnEmptyStringWhenCanonicalValueIsEmpty() {
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(""); // set to empty string
        assertTrue("CanonicalType should consider empty string as a value", canonical.hasValue());

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(mockCache, canonical);
        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present even when the value is an empty string", result.isPresent());
        assertEquals("Returned value should be the empty string", "", result.get());
    }

    /**
     * Verify that the accessor correctly implements {@link java.lang.Object#equals(Object)}
     * and {@link java.lang.Object#hashCode()} as inherited from the superclass.
     * Two accessors wrapping the same CanonicalType instance should be equal.
     */
    @Test
    public void equalsAndHashCode_shouldBeBasedOnWrappedCanonicalType() {
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("http://example.org/fhir/StructureDefinition/AnotherProfile");

        CanonicalTypeAccessorR5 accessor1 = new CanonicalTypeAccessorR5(mockCache, canonical);
        CanonicalTypeAccessorR5 accessor2 = new CanonicalTypeAccessorR5(mockCache, canonical);

        // Equality
        assertEquals("Accessors wrapping the same CanonicalType should be equal", accessor1, accessor2);
        // Consistent hashCode
        assertEquals("Equal objects must have the same hashCode", accessor1.hashCode(), accessor2.hashCode());

        // Different instance should not be equal
        CanonicalType anotherCanonical = new CanonicalType();
        anotherCanonical.setValue("different");
        CanonicalTypeAccessorR5 accessor3 = new CanonicalTypeAccessorR5(mockCache, anotherCanonical);
        assertNotEquals("Accessors wrapping different CanonicalTypes should not be equal", accessor1, accessor3);
    }

    /**
     * The accessor inherits {@link de.fhlintstone.accessors.model.UriTypeAccessorR5} methods.
     * While we cannot test the full hierarchy without the concrete implementations,
     * we can at least assert that calling an inherited method does not throw an exception.
     * Here we call {@link de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5#isType(PrimitiveDatatype)}.
     */
    @Test
    public void inherited_isType_shouldNotThrow() {
        CanonicalType canonical = new CanonicalType();
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(mockCache, canonical);

        // PrimitiveDatatype is an enum – we use a representative constant.
        // Since we do not have the actual enum values, we obtain any constant via reflection.
        PrimitiveDatatype anyDatatype = PrimitiveDatatype.values()[0];

        // The method may return true or false depending on implementation; we only assert that it executes.
        try {
            boolean result = ((IPrimitiveTypeAccessor) accessor).isType(anyDatatype);
            // No assertion on result – just that the call succeeded.
        } catch (Exception e) {
            fail("Calling inherited isType() should not throw an exception, but got: " + e);
        }
    }
}
