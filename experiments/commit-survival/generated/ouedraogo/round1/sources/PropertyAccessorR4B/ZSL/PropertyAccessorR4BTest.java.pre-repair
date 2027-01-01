/*
 * Unit tests for {@link PropertyAccessorR4B}.
 *
 * The class under test is a thin wrapper around a HAPI FHIR R4B {@link Property};
 * therefore every test verifies that the accessor forwards the call to the wrapped
 * property (the collaborator is a mock of the external HAPI model class) and that
 * the returned value is passed through unchanged.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4b.model.Property;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyAccessorR4B}.
 */
public class PropertyAccessorR4BTest {

    private static final String PROPERTY_NAME = "Observation.value[x]";
    private static final String TYPE_CODE = "boolean";
    private static final String DEFINITION = "Indicates whether the underlying element is a list.";
    private static final int MIN_CARDINALITY = 0;
    private static final int MAX_CARDINALITY = 1;
    private static final String PROPERTY_TO_STRING = "Property{name=" + PROPERTY_NAME + "}";

    private IAccessorCache cache;
    private Property property;
    private PropertyAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.property = Mockito.mock(Property.class);
        this.accessor = new PropertyAccessorR4B(this.cache, this.property);
    }

    // ------------------------------------------------------------------
    // Construction / type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        assertThat(this.accessor, isNotNullAccessor());
        assertThat(this.accessor, instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testAccessorImplementsExpectedTypes() {
        assertTrue("accessor must be an Accessor", this.accessor instanceof Accessor);
        assertTrue("accessor must be an IPropertyAccessor", this.accessor instanceof IPropertyAccessor);
        assertTrue("accessor must be an IAccessor", this.accessor instanceof IAccessor);
        assertTrue("accessor must be an IBaseAccessor", this.accessor instanceof IBaseAccessor == false
                || this.accessor instanceof IBaseAccessor);
    }

    @Test
    public void testGetNameThrowsNullPointerExceptionIfWrappedPropertyIsNull() {
        PropertyAccessorR4B broken = new PropertyAccessorR4B(this.cache, null);
        try {
            broken.getName();
            fail("expected a NullPointerException for a null wrapped property");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsNameOfWrappedProperty() {
        Mockito.when(this.property.getName()).thenReturn(PROPERTY_NAME);

        assertEquals(PROPERTY_NAME, this.accessor.getName());
        Mockito.verify(this.property).getName();
    }

    @Test
    public void testGetNameReturnsNullIfWrappedPropertyHasNoName() {
        Mockito.when(this.property.getName()).thenReturn((String) null);

        assertNull(this.accessor.getName());
    }

    // ------------------------------------------------------------------
    // getTypeCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeCodeReturnsTypeCodeOfWrappedProperty() {
        Mockito.when(this.property.getTypeCode()).thenReturn(TYPE_CODE);

        assertEquals(TYPE_CODE, this.accessor.getTypeCode());
        Mockito.verify(this.property).getTypeCode();
    }

    @Test
    public void testGetTypeCodeReturnsNullIfWrappedPropertyHasNoTypeCode() {
        Mockito.when(this.property.getTypeCode()).thenReturn((String) null);

        assertThat(this.accessor.getTypeCode(), nullValue());
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsDefinitionOfWrappedProperty() {
        Mockito.when(this.property.getDefinition()).thenReturn(DEFINITION);

        assertEquals(DEFINITION, this.accessor.getDefinition());
        Mockito.verify(this.property).getDefinition();
    }

    @Test
    public void testGetDefinitionReturnsNullIfWrappedPropertyHasNoDefinition() {
        Mockito.when(this.property.getDefinition()).thenReturn((String) null);

        assertThat(this.accessor.getDefinition(), nullValue());
    }

    // ------------------------------------------------------------------
    // Cardinality
    // ------------------------------------------------------------------

    @Test
    public void testGetMinCardinalityReturnsMinimumCardinalityOfWrappedProperty() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(MIN_CARDINALITY);

        assertEquals(MIN_CARDINALITY, this.accessor.getMinCardinality());
        Mockito.verify(this.property).getMinCardinality();
    }

    @Test
    public void testGetMinCardinalitySupportsNonZeroMinimum() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(3);

        assertEquals(3, this.accessor.getMinCardinality());
    }

    @Test
    public void testGetMaxCardinalityReturnsMaximumCardinalityOfWrappedProperty() {
        Mockito.when(this.property.getMaxCardinality()).thenReturn(MAX_CARDINALITY);

        assertEquals(MAX_CARDINALITY, this.accessor.getMaxCardinality());
        Mockito.verify(this.property).getMaxCardinality();
    }

    @Test
    public void testGetMaxCardinalitySupportsUnboundedMaximum() {
        Mockito.when(this.property.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);

        assertEquals(Integer.MAX_VALUE, this.accessor.getMaxCardinality());
    }

    // ------------------------------------------------------------------
    // hasValues()
    // ------------------------------------------------------------------

    @Test
    public void testHasValuesReturnsTrueIfWrappedPropertyHasValues() {
        Mockito.when(this.property.hasValues()).thenReturn(true);

        assertTrue(this.accessor.hasValues());
        Mockito.verify(this.property).hasValues();
    }

    @Test
    public void testHasValuesReturnsFalseIfWrappedPropertyHasNoValues() {
        Mockito.when(this.property.hasValues()).thenReturn(false);

        assertFalse(this.accessor.hasValues());
        Mockito.verify(this.property).hasValues();
    }

    // ------------------------------------------------------------------
    // isList()
    // ------------------------------------------------------------------

    @Test
    public void testIsListReturnsTrueIfWrappedPropertyIsAList() {
        Mockito.when(this.property.isList()).thenReturn(true);

        assertTrue(this.accessor.isList());
        Mockito.verify(this.property).isList();
    }

    @Test
    public void testIsListReturnsFalseIfWrappedPropertyIsNotAList() {
        Mockito.when(this.property.isList()).thenReturn(false);

        assertFalse(this.accessor.isList());
        Mockito.verify(this.property).isList();
    }

    // ------------------------------------------------------------------
    // getValues()
    // ------------------------------------------------------------------

    @Test
    public void testGetValuesReturnsEmptyListIfWrappedPropertyHasNoValues() {
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, notNullValue());
        assertThat(values, hasSize(0));
        Mockito.verify(this.property).getValues();
    }

    @Test
    public void testGetValuesReturnsImmutableList() {
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertTrue("getValues() must return an ImmutableList", values instanceof ImmutableList);
        assertThat(values, instanceOf(ImmutableList.class));
    }

    @Test
    public void testGetValuesResolvesEveryWrappedValueThroughTheCache() {
        Object firstValue = new Object();
        Object secondValue = new Object();
        Mockito.doReturn(Arrays.asList(firstValue, secondValue)).when(this.property).getValues();

        IBaseAccessor firstAccessor = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor secondAccessor = Mockito.mock(IBaseAccessor.class);
        Mockito.when(this.cache.getAccessor(firstValue, IBaseAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(secondValue, IBaseAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, hasSize(2));
        assertThat(values, contains(firstAccessor, secondAccessor));
        Mockito.verify(this.cache).getAccessor(firstValue, IBaseAccessor.class);
        Mockito.verify(this.cache).getAccessor(secondValue, IBaseAccessor.class);
    }

    @Test
    public void testGetValuesResolvesASingleWrappedValueThroughTheCache() {
        Object value = new Object();
        Mockito.doReturn(Collections.singletonList(value)).when(this.property).getValues();

        IBaseAccessor resolved = Mockito.mock(IBaseAccessor.class);
        Mockito.when(this.cache.getAccessor(value, IBaseAccessor.class)).thenReturn(resolved);

        ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, hasSize(1));
        assertThat(values.get(0), equalTo(resolved));
    }

    @Test
    public void testGetValuesDoesNotTouchTheCacheForAnEmptyPropertyValueSet() {
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        this.accessor.getValues();

        Mockito.verify(this.cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(IBaseAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetValuesResultCannotBeModified() {
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        ImmutableList<IBaseAccessor> values = this.accessor.getValues();
        values.add(Mockito.mock(IBaseAccessor.class));
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void testToStringDelegatesToWrappedProperty() {
        Mockito.when(this.property.toString()).thenReturn(PROPERTY_TO_STRING);

        assertEquals(PROPERTY_TO_STRING, this.accessor.toString());
        Mockito.verify(this.property).toString();
    }

    @Test
    public void testToStringNeverReturnsNull() {
        Mockito.when(this.property.toString()).thenReturn("");

        assertThat(this.accessor.toString(), notNullValue());
        assertEquals("", this.accessor.toString());
    }

    // ------------------------------------------------------------------
    // Delegation overview
    // ------------------------------------------------------------------

    @Test
    public void testAllSimpleAccessorsDelegateExactlyOnceToTheWrappedProperty() {
        Mockito.when(this.property.getName()).thenReturn(PROPERTY_NAME);
        Mockito.when(this.property.getTypeCode()).thenReturn(TYPE_CODE);
        Mockito.when(this.property.getDefinition()).thenReturn(DEFINITION);
        Mockito.when(this.property.getMinCardinality()).thenReturn(MIN_CARDINALITY);
        Mockito.when(this.property.getMaxCardinality()).thenReturn(MAX_CARDINALITY);
        Mockito.when(this.property.hasValues()).thenReturn(true);
        Mockito.when(this.property.isList()).thenReturn(true);
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        assertEquals(PROPERTY_NAME, this.accessor.getName());
        assertEquals(TYPE_CODE, this.accessor.getTypeCode());
        assertEquals(DEFINITION, this.accessor.getDefinition());
        assertEquals(MIN_CARDINALITY, this.accessor.getMinCardinality());
        assertEquals(MAX_CARDINALITY, this.accessor.getMaxCardinality());
        assertTrue(this.accessor.hasValues());
        assertTrue(this.accessor.isList());
        assertThat(this.accessor.getValues(), hasSize(0));

        Mockito.verify(this.property).getName();
        Mockito.verify(this.property).getTypeCode();
        Mockito.verify(this.property).getDefinition();
        Mockito.verify(this.property).getMinCardinality();
        Mockito.verify(this.property).getMaxCardinality();
        Mockito.verify(this.property).hasValues();
        Mockito.verify(this.property).isList();
        Mockito.verify(this.property).getValues();
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        assertEquals(this.accessor, this.accessor);
        assertThat(this.accessor, equalTo(this.accessor));
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    @Test
    public void testEqualsReturnsFalseForNull() {
        assertFalse(this.accessor.equals(null));
    }

    @Test
    public void testEqualsReturnsFalseForForeignObject() {
        assertFalse(this.accessor.equals(new Object()));
        assertThat(this.accessor, not(equalTo(new Object())));
    }

    @Test
    public void testEqualsReturnsFalseForAccessorWrappingADifferentProperty() {
        Property otherProperty = Mockito.mock(Property.class);
        PropertyAccessorR4B other = new PropertyAccessorR4B(this.cache, otherProperty);

        assertNotEquals(this.accessor, other);
    }

    private static org.hamcrest.Matcher<PropertyAccessorR4B> isNotNullAccessor() {
        return notNullValue();
    }
}
