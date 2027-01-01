
/*
 * JUnit 4 test suite for de.fhlintstone.accessors.model.PropertyAccessorR5
 *
 * The FHIR R5 model object (org.hl7.fhir.r5.model.Property) and the library
 * abstraction IAccessorCache are supplied as Mockito test doubles so that the
 * accessor's delegation logic can be verified in isolation. All model/API
 * members used in the tests are exactly the ones used by the class under test.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.Property;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;

public class PropertyAccessorR5Test {

    private IAccessorCache cache;
    private Property property;
    private PropertyAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        property = Mockito.mock(Property.class);
        accessor = new PropertyAccessorR5(cache, property);
    }

    /* ==================================================================
     * Construction
     * ================================================================== */

    @Test
    public void testConstructorWrapsPropertyAndExposesInterfaceTypes() {
        PropertyAccessorR5 subject = new PropertyAccessorR5(cache, property);

        assertNotNull(subject);
        assertTrue(subject instanceof IPropertyAccessor);
        assertTrue(subject instanceof IAccessor);
    }

    @Test
    public void testTwoAccessorsCanWrapTheSamePropertyIndependently() {
        Mockito.when(property.getName()).thenReturn("shared");

        PropertyAccessorR5 second = new PropertyAccessorR5(cache, property);

        assertEquals("shared", accessor.getName());
        assertEquals("shared", second.getName());
    }

    /* ==================================================================
     * getName()
     * ================================================================== */

    @Test
    public void testGetNameReturnsWrappedPropertyName() {
        Mockito.when(property.getName()).thenReturn("Patient.name");

        assertEquals("Patient.name", accessor.getName());
        Mockito.verify(property).getName();
    }

    @Test
    public void testGetNameReturnsNullIfPropertyHasNoName() {
        Mockito.when(property.getName()).thenReturn(null);

        assertNull(accessor.getName());
    }

    @Test
    public void testGetNameDelegatesOnEveryInvocation() {
        Mockito.when(property.getName()).thenReturn("Observation.code");

        assertEquals("Observation.code", accessor.getName());
        assertEquals("Observation.code", accessor.getName());
        Mockito.verify(property, Mockito.times(2)).getName();
    }

    /* ==================================================================
     * getTypeCode()
     * ================================================================== */

    @Test
    public void testGetTypeCodeReturnsWrappedTypeCode() {
        Mockito.when(property.getTypeCode()).thenReturn("decimal");

        assertEquals("decimal", accessor.getTypeCode());
        Mockito.verify(property).getTypeCode();
    }

    @Test
    public void testGetTypeCodeReturnsNullIfPropertyHasNoType() {
        Mockito.when(property.getTypeCode()).thenReturn(null);

        assertNull(accessor.getTypeCode());
    }

    /* ==================================================================
     * getDefinition()
     * ================================================================== */

    @Test
    public void testGetDefinitionReturnsWrappedDefinition() {
        Mockito.when(property.getDefinition()).thenReturn("The name of the patient.");

        assertEquals("The name of the patient.", accessor.getDefinition());
        Mockito.verify(property).getDefinition();
    }

    @Test
    public void testGetDefinitionReturnsNullIfPropertyHasNoDefinition() {
        Mockito.when(property.getDefinition()).thenReturn(null);

        assertNull(accessor.getDefinition());
    }

    /* ==================================================================
     * getMinCardinality()
     * ================================================================== */

    @Test
    public void testGetMinCardinalityReturnsWrappedMinimum() {
        Mockito.when(property.getMinCardinality()).thenReturn(0);

        assertEquals(0, accessor.getMinCardinality());
        Mockito.verify(property).getMinCardinality();
    }

    @Test
    public void testGetMinCardinalityReturnsMandatoryMinimum() {
        Mockito.when(property.getMinCardinality()).thenReturn(1);

        assertEquals(1, accessor.getMinCardinality());
    }

    @Test
    public void testGetMinCardinalityIsNotClampedOrValidated() {
        Mockito.when(property.getMinCardinality()).thenReturn(-1);

        assertEquals(-1, accessor.getMinCardinality());
    }

    /* ==================================================================
     * getMaxCardinality()
     * ================================================================== */

    @Test
    public void testGetMaxCardinalityReturnsWrappedMaximum() {
        Mockito.when(property.getMaxCardinality()).thenReturn(1);

        assertEquals(1, accessor.getMaxCardinality());
        Mockito.verify(property).getMaxCardinality();
    }

    @Test
    public void testGetMaxCardinalitySupportsUnboundedCardinality() {
        Mockito.when(property.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);

        assertEquals(Integer.MAX_VALUE, accessor.getMaxCardinality());
    }

    @Test
    public void testGetMaxCardinalitySupportsZeroMaximum() {
        Mockito.when(property.getMaxCardinality()).thenReturn(0);

        assertEquals(0, accessor.getMaxCardinality());
    }

    /* ==================================================================
     * getValues()
     * ================================================================== */

    @Test
    public void testGetValuesMapsEveryWrappedValueThroughTheCache() {
        Property v1 = Mockito.mock(Property.class);
        Property v2 = Mockito.mock(Property.class);
        Property v3 = Mockito.mock(Property.class);
        IBaseAccessor a1 = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor a2 = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor a3 = Mockito.mock(IBaseAccessor.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v1, v2, v3));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class)).thenReturn(a1);
        Mockito.when(cache.getAccessor(v2, IBaseAccessor.class)).thenReturn(a2);
        Mockito.when(cache.getAccessor(v3, IBaseAccessor.class)).thenReturn(a3);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, Matchers.contains(a1, a2, a3));
        assertEquals(ImmutableList.of(a1, a2, a3), values);
        Mockito.verify(cache).getAccessor(v1, IBaseAccessor.class);
        Mockito.verify(cache).getAccessor(v2, IBaseAccessor.class);
        Mockito.verify(cache).getAccessor(v3, IBaseAccessor.class);
    }

    @Test
    public void testGetValuesReturnsImmutableListInstance() {
        Property v1 = Mockito.mock(Property.class);
        IBaseAccessor a1 = Mockito.mock(IBaseAccessor.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v1));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class)).thenReturn(a1);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertTrue(values instanceof ImmutableList);
        assertEquals(1, values.size());
    }

    @Test
    public void testGetValuesReturnsEmptyListWhenPropertyHasNoValues() {
        Mockito.when(property.getValues()).thenReturn(Collections.<Property>emptyList());

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertNotNull(values);
        assertTrue(values.isEmpty());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IBaseAccessor.class));
    }

    @Test
    public void testGetValuesPreservesOrderAndDuplicates() {
        Property v1 = Mockito.mock(Property.class);
        Property v2 = Mockito.mock(Property.class);
        IBaseAccessor a1 = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor a2 = Mockito.mock(IBaseAccessor.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v2, v1, v2));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class)).thenReturn(a1);
        Mockito.when(cache.getAccessor(v2, IBaseAccessor.class)).thenReturn(a2);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, Matchers.contains(a2, a1, a2));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(v2, IBaseAccessor.class);
    }

    @Test
    public void testGetValuesHandlesLargeValueList() {
        List<Property> raw = new ArrayList<Property>();
        ImmutableList.Builder<IBaseAccessor> expected = ImmutableList.builder();
        for (int i = 0; i < 50; i++) {
            Property v = Mockito.mock(Property.class);
            IBaseAccessor a = Mockito.mock(IBaseAccessor.class);
            raw.add(v);
            expected.add(a);
            Mockito.when(cache.getAccessor(v, IBaseAccessor.class)).thenReturn(a);
        }
        Mockito.when(property.getValues()).thenReturn(raw);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertEquals(50, values.size());
        assertEquals(expected.build(), values);
    }

    @Test
    public void testGetValuesRebuildsListOnEveryCall() {
        Property v1 = Mockito.mock(Property.class);
        IBaseAccessor a1 = Mockito.mock(IBaseAccessor.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v1));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class)).thenReturn(a1);

        ImmutableList<IBaseAccessor> first = accessor.getValues();
        ImmutableList<IBaseAccessor> second = accessor.getValues();

        assertNotSame(first, second);
        assertEquals(first, second);
        Mockito.verify(cache, Mockito.times(2)).getAccessor(v1, IBaseAccessor.class);
    }

    @Test
    public void testGetValuesResultCannotBeModified() {
        Property v1 = Mockito.mock(Property.class);
        IBaseAccessor a1 = Mockito.mock(IBaseAccessor.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v1));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class)).thenReturn(a1);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        try {
            values.add(a1);
            fail("Expected UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /* ==================================================================
     * hasValues()
     * ================================================================== */

    @Test
    public void testHasValuesReturnsTrueWhenPropertyHasValues() {
        Mockito.when(property.hasValues()).thenReturn(true);

        assertTrue(accessor.hasValues());
        Mockito.verify(property).hasValues();
    }

    @Test
    public void testHasValuesReturnsFalseWhenPropertyHasNoValues() {
        Mockito.when(property.hasValues()).thenReturn(false);

        assertFalse(accessor.hasValues());
    }

    /* ==================================================================
     * isList()
     * ================================================================== */

    @Test
    public void testIsListReturnsTrueForListTypedProperty() {
        Mockito.when(property.isList()).thenReturn(true);

        assertTrue(accessor.isList());
        Mockito.verify(property).isList();
    }

    @Test
    public void testIsListReturnsFalseForScalarProperty() {
        Mockito.when(property.isList()).thenReturn(false);

        assertFalse(accessor.isList());
    }

    /* ==================================================================
     * toString()
     * ================================================================== */

    @Test
    public void testToStringDelegatesToWrappedProperty() {
        assertEquals(property.toString(), accessor.toString());
    }

    @Test
    public void testToStringOfRealFhirPropertyMatchesProperty() {
        Property realProperty = new Property();
        PropertyAccessorR5 subject = new PropertyAccessorR5(cache, realProperty);

        assertNotNull(subject.toString());
        assertEquals(realProperty.toString(), subject.toString());
    }

    /* ==================================================================
     * equals() / hashCode()  (Lombok @EqualsAndHashCode(callSuper = true))
     * ================================================================== */

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not an accessor");
        assertFalse(accessor.equals(new Object()));
    }

    @Test
    public void testAccessorsWrappingDifferentPropertiesAreNotEqual() {
        Property otherProperty = Mockito.mock(Property.class);
        PropertyAccessorR5 other = new PropertyAccessorR5(cache, otherProperty);

        assertNotEquals(accessor, other);
        assertNotEquals(other, accessor);
    }

    @Test
    public void testHashCodeIsStable() {
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    /* ==================================================================
     * Edge cases: missing wrapped Property (no defensive checks implemented)
     * ================================================================== */

    @Test(expected = NullPointerException.class)
    public void testGetNameWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).getName();
    }

    @Test(expected = NullPointerException.class)
    public void testGetTypeCodeWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).getTypeCode();
    }

    @Test(expected = NullPointerException.class)
    public void testGetDefinitionWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).getDefinition();
    }

    @Test(expected = NullPointerException.class)
    public void testGetMinCardinalityWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).getMinCardinality();
    }

    @Test(expected = NullPointerException.class)
    public void testGetMaxCardinalityWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).getMaxCardinality();
    }

    @Test(expected = NullPointerException.class)
    public void testGetValuesWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).getValues();
    }

    @Test(expected = NullPointerException.class)
    public void testHasValuesWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).hasValues();
    }

    @Test(expected = NullPointerException.class)
    public void testIsListWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).isList();
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullPropertyThrowsNullPointer() {
        new PropertyAccessorR5(cache, null).toString();
    }

    /* ==================================================================
     * Edge cases: misbehaving accessor cache
     * ================================================================== */

    @Test(expected = NullPointerException.class)
    public void testGetValuesFailsFastWhenCacheReturnsNullAccessor() {
        Property v1 = Mockito.mock(Property.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v1));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class)).thenReturn(null);

        accessor.getValues();
    }

    @Test(expected = IllegalStateException.class)
    public void testGetValuesPropagatesCacheFailure() {
        Property v1 = Mockito.mock(Property.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v1));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class))
                .thenThrow(new IllegalStateException("cache broken"));

        accessor.getValues();
    }

    @Test
    public void testGetValuesOnlyAsksTheCacheForBaseAccessors() {
        Property v1 = Mockito.mock(Property.class);
        IBaseAccessor a1 = Mockito.mock(IBaseAccessor.class);

        Mockito.when(property.getValues()).thenReturn(Arrays.asList(v1));
        Mockito.when(cache.getAccessor(v1, IBaseAccessor.class)).thenReturn(a1);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertEquals(1, values.size());
        assertSame(a1, values.get(0));
        Mockito.verify(cache).getAccessor(v1, IBaseAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}

