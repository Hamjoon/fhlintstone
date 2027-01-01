package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;

public class CanonicalTypeAccessorR4Test {

    private static final String VALUE = "http://hl7.org/fhir/ValueSet/example";

    private static CanonicalTypeAccessorR4 createAccessor(final CanonicalType type) {
        return new CanonicalTypeAccessorR4(null, type);
    }

    @Test
    public void testConstructorWithCanonicalTypeHavingValue() {
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(VALUE);

        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        assertNotNull(accessor);
        assertTrue(accessor instanceof CanonicalTypeAccessorR4);
        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof UriTypeAccessorR4);
    }

    @Test
    public void testConstructorWithoutCanonicalType() {
        final CanonicalTypeAccessorR4 accessor = createAccessor(new CanonicalType());

        assertNotNull(accessor);
    }

    @Test
    public void testGetValueReturnsValueWhenPresent() {
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(VALUE);

        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        final Optional<String> result = accessor.getValue();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(VALUE, result.get());
    }

    @Test
    public void testGetValueIsStableAcrossInvocations() {
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(VALUE);

        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        assertEquals(accessor.getValue(), accessor.getValue());
        assertEquals(accessor.getValue(), Optional.of(VALUE));
    }

    @Test
    public void testGetValueReflectsLaterChangesOfWrappedType() {
        final CanonicalType canonicalType = new CanonicalType();
        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        assertFalse(accessor.getValue().isPresent());

        canonicalType.setValue(VALUE);

        assertTrue(accessor.getValue().isPresent());
        assertEquals(VALUE, accessor.getValue().get());
    }

    @Test
    public void testGetValueReturnsEmptyOptionalWhenNoValue() {
        final CanonicalType canonicalType = new CanonicalType();

        assertFalse(canonicalType.hasValue());

        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        final Optional<String> result = accessor.getValue();

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetValueReturnsEmptyStringWhenValueIsEmpty() {
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("");

        assertTrue(canonicalType.hasValue());

        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        final Optional<String> result = accessor.getValue();

        assertTrue(result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void testGetValueHandlesSpecialCharacters() {
        final String special = "http://example.com/fhir/StructureDefinition/patient#_foo|1.2.3";
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(special);

        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        assertEquals(Optional.of(special), accessor.getValue());
    }

    @Test
    public void testInheritedToStringIsNotNull() {
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(VALUE);

        final CanonicalTypeAccessorR4 accessor = createAccessor(canonicalType);

        assertNotNull(accessor.toString());
    }

    @Test
    public void testEqualsAndHashCodeForEqualWrappers() {
        final CanonicalType first = new CanonicalType();
        first.setValue(VALUE);
        final CanonicalType second = new CanonicalType();
        second.setValue(VALUE);

        final CanonicalTypeAccessorR4 accessorOne = createAccessor(first);
        final CanonicalTypeAccessorR4 accessorTwo = createAccessor(second);

        assertEquals(accessorOne, accessorTwo);
        assertEquals(accessorTwo, accessorOne);
        assertEquals(accessorOne.hashCode(), accessorTwo.hashCode());
        assertEquals(accessorOne, accessorOne);
        assertNotEquals(accessorOne, null);
        assertNotEquals(accessorOne, new Object());
    }

    @Test
    public void testNotEqualsForDifferentValues() {
        final CanonicalType first = new CanonicalType();
        first.setValue(VALUE);
        final CanonicalType second = new CanonicalType();
        second.setValue("http://example.com/fhir/ValueSet/other");

        final CanonicalTypeAccessorR4 accessorOne = createAccessor(first);
        final CanonicalTypeAccessorR4 accessorTwo = createAccessor(second);

        assertNotEquals(accessorOne, accessorTwo);
    }

    @Test
    public void testNotEqualsForEmptyAndNonEmptyValues() {
        final CanonicalType empty = new CanonicalType();
        final CanonicalType filled = new CanonicalType();
        filled.setValue(VALUE);

        assertNotEquals(createAccessor(empty), createAccessor(filled));
        assertNotEquals(createAccessor(filled), createAccessor(empty));
    }

    @Test
    public void testNullCacheIsSupported() {
        final IAccessorCache cache = null;
        final CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(VALUE);

        final CanonicalTypeAccessorR4 accessor = new CanonicalTypeAccessorR4(cache, canonicalType);

        assertEquals(Optional.of(VALUE), accessor.getValue());
    }
}
