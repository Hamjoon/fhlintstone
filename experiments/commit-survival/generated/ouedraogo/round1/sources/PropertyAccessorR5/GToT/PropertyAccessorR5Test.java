package de.fhlintstone.accessors.model;

import java.util.ArrayList;
import java.util.List;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;

import org.hl7.fhir.r5.model.Property;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link PropertyAccessorR5}.
 *
 * <p>The wrapped {@link Property} is a third party HAPI FHIR R5 model object, therefore it is
 * created as a Mockito mock (its mutators are not part of the API surface under test).
 * Library types ({@code IAccessorCache}, {@code IAccessor}, {@code IBaseAccessor}) are never
 * mocked or implemented; consequently only the paths of the accessor that do not require a
 * working cache are executed, plus one test that proves cache failures are propagated.</p>
 */
public class PropertyAccessorR5Test {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    /** Creates the wrapped FHIR property (third party class -> mocking is allowed). */
    private static Property property() {
        return Mockito.mock(Property.class);
    }

    /**
     * Builds the accessor under test.
     *
     * <p>The cache is irrelevant for every method exercised here except {@code getValues()},
     * which only touches it when the wrapped property really contains values. The public API
     * of this library provides neither a concrete cache nor a factory for one and library
     * interfaces must not be mocked, hence {@code null} is passed.</p>
     */
    private static PropertyAccessorR5 accessor(final Property property) {
        return new PropertyAccessorR5(null, property);
    }

    private static void assertThrowsNullPointerException(final Runnable runnable) {
        try {
            runnable.run();
            fail("Expected a NullPointerException to be thrown");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    /* ------------------------------------------------------------------ */
    /* constructor / type contract                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void testNewlyCreatedAccessorIsAnAccessorForProperties() {
        final PropertyAccessorR5 accessor = accessor(property());

        assertNotNull(accessor);
        assertTrue(accessor instanceof PropertyAccessorR5);
        assertTrue(accessor instanceof IPropertyAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IAccessor);
    }

    /* ------------------------------------------------------------------ */
    /* basic delegation tests                                              */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetNameReturnsNameOfWrappedProperty() {
        final Property wrapped = property();
        Mockito.when(wrapped.getName()).thenReturn("value");

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals("value", accessor.getName());
        assertThat(accessor.getName(), Matchers.equalTo("value"));
        Mockito.verify(wrapped, Mockito.times(2)).getName();
    }

    @Test
    public void testGetTypeCodeReturnsTypeCodeOfWrappedProperty() {
        final Property wrapped = property();
        Mockito.when(wrapped.getTypeCode()).thenReturn("integer");

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals("integer", accessor.getTypeCode());
        Mockito.verify(wrapped).getTypeCode();
    }

    @Test
    public void testGetDefinitionReturnsDefinitionOfWrappedProperty() {
        final Property wrapped = property();
        Mockito.when(wrapped.getDefinition()).thenReturn("The value of the property.");

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals("The value of the property.", accessor.getDefinition());
        Mockito.verify(wrapped).getDefinition();
    }

    @Test
    public void testGetMinCardinalityReturnsMinimumCardinality() {
        final Property wrapped = property();
        Mockito.when(wrapped.getMinCardinality()).thenReturn(1);

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals(1, accessor.getMinCardinality());
        Mockito.verify(wrapped).getMinCardinality();
    }

    @Test
    public void testGetMaxCardinalityReturnsMaximumCardinality() {
        final Property wrapped = property();
        Mockito.when(wrapped.getMaxCardinality()).thenReturn(4);

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals(4, accessor.getMaxCardinality());
        Mockito.verify(wrapped).getMaxCardinality();
    }

    @Test
    public void testGetValuesReturnsEmptyListWhenPropertyHasNoValues() {
        final Property wrapped = property();
        Mockito.when(wrapped.getValues()).thenReturn(new ArrayList<Property>());

        final PropertyAccessorR5 accessor = accessor(wrapped);

        final ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertNotNull(values);
        assertTrue(values.isEmpty());
        Mockito.verify(wrapped).getValues();
    }

    @Test
    public void testHasValuesReturnsTrueWhenPropertyHasValues() {
        final Property wrapped = property();
        Mockito.when(wrapped.hasValues()).thenReturn(true);

        assertTrue(accessor(wrapped).hasValues());
        Mockito.verify(wrapped).hasValues();
    }

    @Test
    public void testHasValuesReturnsFalseWhenPropertyHasNoValues() {
        final Property wrapped = property();
        Mockito.when(wrapped.hasValues()).thenReturn(false);

        assertFalse(accessor(wrapped).hasValues());
        Mockito.verify(wrapped).hasValues();
    }

    @Test
    public void testIsListReturnsTrueForRepeatingProperty() {
        final Property wrapped = property();
        Mockito.when(wrapped.isList()).thenReturn(true);

        assertTrue(accessor(wrapped).isList());
        Mockito.verify(wrapped).isList();
    }

    @Test
    public void testIsListReturnsFalseForSingleValuedProperty() {
        final Property wrapped = property();
        Mockito.when(wrapped.isList()).thenReturn(false);

        assertFalse(accessor(wrapped).isList());
        Mockito.verify(wrapped).isList();
    }

    @Test
    public void testToStringDelegatesToWrappedProperty() {
        final Property wrapped = property();
        Mockito.when(wrapped.toString()).thenReturn("Property{name='value'}");

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals("Property{name='value'}", accessor.toString());
    }

    /* ------------------------------------------------------------------ */
    /* edge cases and error scenarios                                      */
    /* ------------------------------------------------------------------ */

    /** E1: a null property must fail loudly, never return fabricated data. */
    @Test
    public void testNullPropertyIsRejected() {
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).getName());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).getTypeCode());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).getDefinition());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).getMinCardinality());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).getMaxCardinality());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).getValues());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).hasValues());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).isList());
        assertThrowsNullPointerException(() -> new PropertyAccessorR5(null, null).toString());
    }

    /** E2: absent attributes are passed through unchanged. */
    @Test
    public void testNullAttributesOfWrappedPropertyArePassedThroughUnchanged() {
        final Property wrapped = property(); // every stub yields the default value
        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertThat(accessor.getName(), Matchers.nullValue());
        assertThat(accessor.getTypeCode(), Matchers.nullValue());
        assertThat(accessor.getDefinition(), Matchers.nullValue());
        assertEquals(0, accessor.getMinCardinality());
        assertEquals(0, accessor.getMaxCardinality());
        assertFalse(accessor.hasValues());
        assertFalse(accessor.isList());
    }

    /** E3: no normalisation of blank values. */
    @Test
    public void testEmptyStringsAreNotNormalised() {
        final Property wrapped = property();
        Mockito.when(wrapped.getName()).thenReturn("");
        Mockito.when(wrapped.getTypeCode()).thenReturn("");
        Mockito.when(wrapped.getDefinition()).thenReturn("");

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals("", accessor.getName());
        assertEquals("", accessor.getTypeCode());
        assertEquals("", accessor.getDefinition());
    }

    /** E4: cardinality boundaries. */
    @Test
    public void testZeroMinCardinalityAndUnboundedMaxCardinalityAreSupported() {
        final Property wrapped = property();
        Mockito.when(wrapped.getMinCardinality()).thenReturn(0);
        Mockito.when(wrapped.getMaxCardinality()).thenReturn(Integer.MAX_VALUE); // FHIR "*"

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals(0, accessor.getMinCardinality());
        assertEquals(Integer.MAX_VALUE, accessor.getMaxCardinality());
    }

    /** E5: the returned view must be immutable. */
    @Test
    public void testGetValuesReturnsImmutableList() {
        final Property wrapped = property();
        Mockito.when(wrapped.getValues()).thenReturn(new ArrayList<Property>());

        final ImmutableList<IBaseAccessor> values = accessor(wrapped).getValues();

        try {
            values.clear();
            fail("Expected the returned value list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
        assertTrue(values.isEmpty());
    }

    /** E6: the accessor is a thin wrapper, it does not reconcile hasValues()/getValues(). */
    @Test
    public void testHasValuesIsPureDelegationAndNotDerivedFromGetValues() {
        final Property wrapped = property();
        Mockito.when(wrapped.hasValues()).thenReturn(true);
        Mockito.when(wrapped.getValues()).thenReturn(new ArrayList<Property>());

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertTrue(accessor.hasValues());
        assertTrue(accessor.getValues().isEmpty());
    }

    /** E7: a failing cache must not be swallowed. */
    @Test
    public void testGetValuesPropagatesFailuresWhileResolvingChildAccessors() {
        final Property wrapped = property();
        final List<Property> children = new ArrayList<Property>();
        children.add(wrapped);
        Mockito.when(wrapped.getValues()).thenReturn(children);

        final PropertyAccessorR5 accessor = accessor(wrapped);

        try {
            accessor.getValues();
            fail("Expected the unresolved cache to be reported while resolving child values");
        } catch (final RuntimeException expected) {
            // the failure of the (here unavailable) cache must bubble up
        }
    }

    /** E8: no hidden caching, results stay stable. */
    @Test
    public void testRepeatedInvocationsAreStableAndAlwaysDelegate() {
        final Property wrapped = property();
        Mockito.when(wrapped.getName()).thenReturn("value");
        Mockito.when(wrapped.isList()).thenReturn(true);

        final PropertyAccessorR5 accessor = accessor(wrapped);

        assertEquals("value", accessor.getName());
        assertEquals("value", accessor.getName());
        assertTrue(accessor.isList());
        assertTrue(accessor.isList());

        Mockito.verify(wrapped, Mockito.times(2)).getName();
        Mockito.verify(wrapped, Mockito.times(2)).isList();
    }
}
