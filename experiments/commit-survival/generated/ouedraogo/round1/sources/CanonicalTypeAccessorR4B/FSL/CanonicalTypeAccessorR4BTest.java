package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;

/**
 * Tests for {@link CanonicalTypeAccessorR4B}.
 */
public class CanonicalTypeAccessorR4BTest {

    private static final String CANONICAL_URL = "http://example.org/fhir/StructureDefinition/Patient";
    private static final String OTHER_CANONICAL_URL = "https://other.example.org/ValueSet/some-valueset";

    /**
     * Helper building a real {@link CanonicalType} carrying the given value.
     */
    private static CanonicalType canonicalTypeWithValue(final String value) {
        final CanonicalType type = new CanonicalType();
        type.setValue(value);
        return type;
    }

    /**
     * Helper creating the accessor under test with a plain cache instance.
     */
    private static CanonicalTypeAccessorR4B accessorFor(final CanonicalType type) {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        return new CanonicalTypeAccessorR4B(cache, type);
    }

    @Test
    public void testConstructorCreatesInstanceOfExpectedTypes() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(canonicalTypeWithValue(CANONICAL_URL));

        assertNotNull(accessor);
        assertEquals(CanonicalTypeAccessorR4B.class, accessor.getClass());
        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof UriTypeAccessorR4B);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4B<?>);
        assertTrue(accessor instanceof de.fhlintstone.accessors.Accessor);
    }

    @Test
    public void testGetValueReturnsValueIfPresent() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(canonicalTypeWithValue(CANONICAL_URL));

        final Optional<String> result = accessor.getValue();

        assertTrue("value must be present", result.isPresent());
        assertEquals(CANONICAL_URL, result.get());
    }

    @Test
    public void testGetValueReturnsOtherValueIfPresent() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(canonicalTypeWithValue(OTHER_CANONICAL_URL));

        final Optional<String> result = accessor.getValue();

        assertTrue(result.isPresent());
        assertEquals(OTHER_CANONICAL_URL, result.get());
        assertNotEquals(CANONICAL_URL, result.get());
    }

    @Test
    public void testGetValueReturnsEmptyOptionalIfNoValueIsSet() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(new CanonicalType());

        final Optional<String> result = accessor.getValue();

        assertNotNull(result);
        assertFalse("no value must lead to an empty optional", result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetValueReturnsEmptyOptionalForEmptyStringValue() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(canonicalTypeWithValue(""));

        assertFalse(accessor.getValue().isPresent());
        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testGetValueDelegatesToWrappedTypeDynamically() {
        final CanonicalType type = new CanonicalType();
        final CanonicalTypeAccessorR4B accessor = accessorFor(type);

        // nothing set yet -> empty
        assertEquals(Optional.empty(), accessor.getValue());

        // now set the value on the wrapped model object
        type.setValue(CANONICAL_URL);
        assertEquals(Optional.of(CANONICAL_URL), accessor.getValue());

        // and change it again
        type.setValue(OTHER_CANONICAL_URL);
        assertEquals(Optional.of(OTHER_CANONICAL_URL), accessor.getValue());
    }

    @Test
    public void testAccessorsAreIndependentForEachWrappedType() {
        final CanonicalType first = canonicalTypeWithValue(CANONICAL_URL);
        final CanonicalType second = new CanonicalType();

        final CanonicalTypeAccessorR4B firstAccessor = accessorFor(first);
        final CanonicalTypeAccessorR4B secondAccessor = accessorFor(second);

        assertEquals(Optional.of(CANONICAL_URL), firstAccessor.getValue());
        assertEquals(Optional.empty(), secondAccessor.getValue());

        second.setValue(OTHER_CANONICAL_URL);
        assertEquals(Optional.of(OTHER_CANONICAL_URL), secondAccessor.getValue());
        assertEquals(Optional.of(CANONICAL_URL), firstAccessor.getValue());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(canonicalTypeWithValue(CANONICAL_URL));

        // reflexive
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());

        // not equal to null or other types
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, CANONICAL_URL);
    }

    @Test
    public void testToStringDoesNotFail() {
        final CanonicalTypeAccessorR4B accessor = accessorFor(canonicalTypeWithValue(CANONICAL_URL));

        assertNotNull(accessor.toString());
    }
}
