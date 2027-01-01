package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Collections;

import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.Property;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;

/**
 * Tests for {@link PropertyAccessorR4}.
 */
public class PropertyAccessorR4Test {

    private IAccessorCache cache;

    private Property property;

    private PropertyAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.property = Mockito.mock(Property.class);
        this.accessor = new PropertyAccessorR4(this.cache, this.property);
    }

    @Test
    public void testAccessorIsAnAccessorAndPropertyAccessor() {
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IPropertyAccessor);
    }

    @Test
    public void testGetName() {
        Mockito.when(this.property.getName()).thenReturn("Patient.name");

        assertEquals("Patient.name", this.accessor.getName());
        assertThat(this.accessor.getName(), Matchers.equalTo("Patient.name"));
        Mockito.verify(this.property).getName();
    }

    @Test
    public void testGetTypeCode() {
        Mockito.when(this.property.getTypeCode()).thenReturn("boolean");

        assertEquals("boolean", this.accessor.getTypeCode());
        Mockito.verify(this.property).getTypeCode();
    }

    @Test
    public void testGetDefinition() {
        Mockito.when(this.property.getDefinition()).thenReturn("The name of the patient.");

        assertEquals("The name of the patient.", this.accessor.getDefinition());
        Mockito.verify(this.property).getDefinition();
    }

    @Test
    public void testGetMinCardinality() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(0);

        assertEquals(0, this.accessor.getMinCardinality());
        Mockito.verify(this.property).getMinCardinality();
    }

    @Test
    public void testGetMaxCardinality() {
        Mockito.when(this.property.getMaxCardinality()).thenReturn(1);

        assertEquals(1, this.accessor.getMaxCardinality());
        Mockito.verify(this.property).getMaxCardinality();
    }

    @Test
    public void testGetCardinalitiesOfOptionalListProperty() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(1);
        Mockito.when(this.property.getMaxCardinality()).thenReturn(11);

        assertEquals(1, this.accessor.getMinCardinality());
        assertEquals(11, this.accessor.getMaxCardinality());
    }

    @Test
    public void testHasValuesTrue() {
        Mockito.when(this.property.hasValues()).thenReturn(true);

        assertTrue(this.accessor.hasValues());
        Mockito.verify(this.property).hasValues();
    }

    @Test
    public void testHasValuesFalse() {
        Mockito.when(this.property.hasValues()).thenReturn(false);

        assertFalse(this.accessor.hasValues());
        Mockito.verify(this.property).hasValues();
    }

    @Test
    public void testIsListTrue() {
        Mockito.when(this.property.isList()).thenReturn(true);

        assertTrue(this.accessor.isList());
        Mockito.verify(this.property).isList();
    }

    @Test
    public void testIsListFalse() {
        Mockito.when(this.property.isList()).thenReturn(false);

        assertFalse(this.accessor.isList());
        Mockito.verify(this.property).isList();
    }

    @Test
    public void testGetValuesWithoutValues() {
        Mockito.when(this.property.getValues()).thenReturn(Collections.emptyList());

        ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, Matchers.empty());
        assertEquals(0, values.size());
        Mockito.verify(this.property).getValues();
    }

    @Test
    public void testGetValuesReturnsImmutableList() {
        Mockito.when(this.property.getValues()).thenReturn(Collections.emptyList());

        assertTrue(this.accessor.getValues() instanceof ImmutableList);
    }

    @Test
    public void testGetValuesIsConsistent() {
        Mockito.when(this.property.getValues()).thenReturn(Collections.emptyList());

        assertEquals(this.accessor.getValues(), this.accessor.getValues());
    }

    @Test
    public void testToStringDelegatesToFhirProperty() {
        assertEquals(this.property.toString(), this.accessor.toString());
    }

    @Test
    public void testEqualsAndHashCodeForSamePropertyAndCache() {
        PropertyAccessorR4 same = new PropertyAccessorR4(this.cache, this.property);

        assertEquals(this.accessor, same);
        assertEquals(this.accessor.hashCode(), same.hashCode());
        assertEquals(this.accessor, this.accessor);
    }

    @Test
    public void testNotEqualsForDifferentProperty() {
        Property otherProperty = Mockito.mock(Property.class);

        assertFalse(this.accessor.equals(new PropertyAccessorR4(this.cache, otherProperty)));
    }

    @Test
    public void testNotEqualsForDifferentCache() {
        IAccessorCache otherCache = Mockito.mock(IAccessorCache.class);

        assertFalse(this.accessor.equals(new PropertyAccessorR4(otherCache, this.property)));
    }

    @Test
    public void testNotEqualsForNullAndForeignObject() {
        assertFalse(this.accessor.equals(null));
        assertFalse(this.accessor.equals("Patient.name"));
    }

    @Test
    public void testNullPropertyCausesNullPointerException() {
        PropertyAccessorR4 nullPropertyAccessor = new PropertyAccessorR4(this.cache, null);

        try {
            nullPropertyAccessor.getName();
            fail("Expected a NullPointerException for a null FHIR Property");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
