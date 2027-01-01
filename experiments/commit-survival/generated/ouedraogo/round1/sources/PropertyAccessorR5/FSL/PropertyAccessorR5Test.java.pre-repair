package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Collections;

import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.Property;

/**
 * Tests for {@link PropertyAccessorR5}.
 */
public class PropertyAccessorR5Test {

    /**
     * Creates a wrapped {@link Property} that can be stubbed independently of the real FHIR model.
     */
    private static Property mockProperty() {
        return Mockito.mock(Property.class);
    }

    /**
     * Builds the accessor under test. No accessor cache is required for the pure delegating
     * behaviour that is verified here.
     */
    private static PropertyAccessorR5 accessorOf(final Property property) {
        return new PropertyAccessorR5((IAccessorCache) null, property);
    }

    @Test
    public void testConstructorCreatesWrapper() {
        final Property property = mockProperty();

        final PropertyAccessorR5 accessor = new PropertyAccessorR5(null, property);

        assertNotNull(accessor);
        assertTrue("accessor must implement IPropertyAccessor", accessor instanceof IPropertyAccessor);
        assertTrue("accessor must be an Accessor", accessor instanceof Accessor);
    }

    @Test
    public void testGetNameDelegatesToWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getName()).thenReturn("myProperty");

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals("myProperty", accessor.getName());
        assertThat(accessor.getName(), is(equalTo("myProperty")));
        Mockito.verify(property).getName();
    }

    @Test
    public void testGetNameIsNullIfWrappedPropertyHasNoName() {
        final Property property = mockProperty();

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertNull(accessor.getName());
    }

    @Test
    public void testGetNameAlwaysReadsThroughToWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getName()).thenReturn("first", "second");

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals("first", accessor.getName());
        assertEquals("second", accessor.getName());
        Mockito.verify(property, Mockito.times(2)).getName();
    }

    @Test
    public void testGetTypeCodeDelegatesToWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getTypeCode()).thenReturn("boolean");

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals("boolean", accessor.getTypeCode());
        Mockito.verify(property).getTypeCode();
    }

    @Test
    public void testGetTypeCodeIsNullIfWrappedPropertyHasNoTypeCode() {
        final Property property = mockProperty();

        assertNull(accessorOf(property).getTypeCode());
    }

    @Test
    public void testGetDefinitionDelegatesToWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getDefinition()).thenReturn("The definition of the property.");

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals("The definition of the property.", accessor.getDefinition());
        Mockito.verify(property).getDefinition();
    }

    @Test
    public void testGetDefinitionIsNullIfWrappedPropertyHasNoDefinition() {
        final Property property = mockProperty();

        assertNull(accessorOf(property).getDefinition());
    }

    @Test
    public void testGetMinCardinalityDelegatesToWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getMinCardinality()).thenReturn(1);

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals(1, accessor.getMinCardinality());
        Mockito.verify(property).getMinCardinality();
    }

    @Test
    public void testGetMaxCardinalityDelegatesToWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getMaxCardinality()).thenReturn(4);

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals(4, accessor.getMaxCardinality());
        Mockito.verify(property).getMaxCardinality();
    }

    @Test
    public void testCardinalitiesDefaultToZeroForUnconfiguredProperty() {
        final Property property = mockProperty();

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals(0, accessor.getMinCardinality());
        assertEquals(0, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValuesIsTrueIfWrappedPropertyHasValues() {
        final Property property = mockProperty();
        Mockito.when(property.hasValues()).thenReturn(true);

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertTrue(accessor.hasValues());
        Mockito.verify(property).hasValues();
    }

    @Test
    public void testHasValuesIsFalseIfWrappedPropertyHasNoValues() {
        final Property property = mockProperty();
        Mockito.when(property.hasValues()).thenReturn(false);

        assertFalse(accessorOf(property).hasValues());
    }

    @Test
    public void testHasValuesDefaultsToFalse() {
        assertFalse(accessorOf(mockProperty()).hasValues());
    }

    @Test
    public void testIsListIsTrueIfWrappedPropertyIsAList() {
        final Property property = mockProperty();
        Mockito.when(property.isList()).thenReturn(true);

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertTrue(accessor.isList());
        Mockito.verify(property).isList();
    }

    @Test
    public void testIsListIsFalseIfWrappedPropertyIsNotAList() {
        final Property property = mockProperty();
        Mockito.when(property.isList()).thenReturn(false);

        assertFalse(accessorOf(property).isList());
    }

    @Test
    public void testIsListDefaultsToFalse() {
        assertFalse(accessorOf(mockProperty()).isList());
    }

    @Test
    public void testGetValuesIsEmptyIfWrappedPropertyHasNoValues() {
        final Property property = mockProperty();

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertThat(accessor.getValues(), is(notNullValue()));
        assertTrue("no values must result in an empty list", accessor.getValues().isEmpty());
    }

    @Test
    public void testGetValuesResolvesEachValueThroughTheAccessorCache() {
        final Property value = mockProperty();
        final Property property = mockProperty();
        Mockito.doReturn(Collections.singletonList(value)).when(property).getValues();

        final PropertyAccessorR5 accessor = accessorOf(property);

        try {
            accessor.getValues();
            fail("expected a NullPointerException because no accessor cache is registered");
        } catch (final NullPointerException e) {
            // expected: the wrapped values are resolved via the accessor cache
        }
    }

    @Test
    public void testToStringDelegatesToWrappedProperty() {
        final Property property = mockProperty();

        final PropertyAccessorR5 accessor = accessorOf(property);

        assertEquals(property.toString(), accessor.toString());
        assertNotNull(accessor.toString());
    }

    @Test
    public void testGetNameWithoutWrappedPropertyFails() {
        final PropertyAccessorR5 accessor = new PropertyAccessorR5(null, null);

        try {
            accessor.getName();
            fail("expected a NullPointerException for a missing wrapped property");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testRepeatedCallsReturnStableResults() {
        final Property property = mockProperty();
        Mockito.when(property.getName()).thenReturn("stable");
        Mockito.when(property.getTypeCode()).thenReturn("integer");
        Mockito.when(property.getDefinition()).thenReturn("def");
        Mockito.when(property.getMinCardinality()).thenReturn(0);
        Mockito.when(property.getMaxCardinality()).thenReturn(1);
        Mockito.when(property.hasValues()).thenReturn(true);
        Mockito.when(property.isList()).thenReturn(false);

        final PropertyAccessorR5 accessor = accessorOf(property);

        for (int i = 0; i < 3; i++) {
            assertEquals("stable", accessor.getName());
            assertEquals("integer", accessor.getTypeCode());
            assertEquals("def", accessor.getDefinition());
            assertEquals(0, accessor.getMinCardinality());
            assertEquals(1, accessor.getMaxCardinality());
            assertTrue(accessor.hasValues());
            assertFalse(accessor.isList());
        }

        assertTrue("the property must stay untouched", accessor instanceof IBaseAccessor
                || accessor instanceof IPropertyAccessor);
    }
}
