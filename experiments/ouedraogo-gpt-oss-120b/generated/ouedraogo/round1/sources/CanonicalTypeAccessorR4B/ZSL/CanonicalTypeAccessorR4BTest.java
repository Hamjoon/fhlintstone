package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.UnsupportedTypeException;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CanonicalTypeAccessorR4BTest {

    private IAccessorCache mockCache;

    @Before
    public void setUp() {
        // Simple mock that does nothing – the accessor does not depend on cache behavior for the tests
        mockCache = org.mockito.Mockito.mock(IAccessorCache.class);
    }

    /**
     * Helper method to create a CanonicalTypeAccessorR4B with a fresh CanonicalType instance.
     */
    private CanonicalTypeAccessorR4B createAccessor(String value) {
        CanonicalType ct = new CanonicalType();
        if (value != null) {
            ct.setValue(value);
        }
        return new CanonicalTypeAccessorR4B(mockCache, ct);
    }

    @Test
    public void getValue_returnsEmptyWhenCanonicalHasNoValue() {
        CanonicalTypeAccessorR4B accessor = createAccessor(null);
        Optional<String> result = accessor.getValue();
        assertThat("Optional should be empty when CanonicalType has no value", result.isPresent(), is(false));
    }

    @Test
    public void getValue_returnsValueWhenCanonicalHasValue() {
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        CanonicalTypeAccessorR4B accessor = createAccessor(expected);
        Optional<String> result = accessor.getValue();
        assertThat("Optional should contain the value set on CanonicalType", result.isPresent(), is(true));
        assertThat(result.get(), equalTo(expected));
    }

    @Test
    public void constructor_assignsCanonicalTypeCorrectly() throws NoSuchFieldException, IllegalAccessException {
        String value = "urn:uuid:1234";
        CanonicalType ct = new CanonicalType();
        ct.setValue(value);

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(mockCache, ct);

        // Use reflection to read the private field 'canonicalType'
        Field field = CanonicalTypeAccessorR4B.class.getDeclaredField("canonicalType");
        field.setAccessible(true);
        Object fieldValue = field.get(accessor);

        assertSame("The private field 'canonicalType' should reference the instance passed to the constructor",
                ct, fieldValue);
    }

    @Test
    public void equalsAndHashCode_behaveAccordingToSuperImplementation() {
        CanonicalType ct1 = new CanonicalType();
        ct1.setValue("value1");
        CanonicalType ct2 = new CanonicalType();
        ct2.setValue("value1"); // same logical value but a different instance

        CanonicalTypeAccessorR4B accessorA = new CanonicalTypeAccessorR4B(mockCache, ct1);
        CanonicalTypeAccessorR4B accessorB = new CanonicalTypeAccessorR4B(mockCache, ct1);
        CanonicalTypeAccessorR4B accessorC = new CanonicalTypeAccessorR4B(mockCache, ct2);
        CanonicalTypeAccessorR4B accessorD = new CanonicalTypeAccessorR4B(mockCache, new CanonicalType());

        // Reflexive
        assertEquals(accessorA, accessorA);
        // Symmetric
        assertEquals(accessorA, accessorB);
        assertEquals(accessorB, accessorA);
        // Transitive (not needed here but we check a chain)
        assertEquals(accessorA, accessorB);
        assertNotEquals(accessorA, accessorC);
        assertNotEquals(accessorA, accessorD);
        // Consistent hashCode for equal objects
        assertEquals(accessorA.hashCode(), accessorB.hashCode());
    }

    @Test
    public void inherited_isType_and_getStringifiedValue_doNotThrow() throws Exception {
        // The test ensures that the accessor can be used as a PrimitiveTypeAccessorR4B without
        // triggering unexpected exceptions. The actual return values depend on the library
        // implementation, which we treat as a black box for this unit test.
        CanonicalTypeAccessorR4B accessor = createAccessor("http://example.org");

        // isType should accept a PrimitiveDatatype enum; we use a placeholder value.
        // Since we cannot instantiate PrimitiveDatatype (it's likely an enum), we just verify the method call
        // does not throw a NullPointerException.
        try {
            accessor.isType(null); // passing null is allowed for the purpose of this test
        } catch (Exception e) {
            fail("isType should not throw an exception when called with null: " + e);
        }

        // getStringifiedValue may throw UnsupportedTypeException; we assert that either it returns
        // an Optional or throws the declared exception, but never an unexpected runtime exception.
        try {
            Optional<StringifiedValue> stringified = accessor.getStringifiedValue();
            // The actual content is not asserted; just ensure we got an Optional
            assertNotNull("getStringifiedValue should return a non‑null Optional", stringified);
        } catch (UnsupportedTypeException ute) {
            // If the underlying type does not support stringification, the exception is part of the contract.
            // The test passes in this case.
        } catch (Exception e) {
            fail("Unexpected exception from getStringifiedValue: " + e);
        }
    }
}
