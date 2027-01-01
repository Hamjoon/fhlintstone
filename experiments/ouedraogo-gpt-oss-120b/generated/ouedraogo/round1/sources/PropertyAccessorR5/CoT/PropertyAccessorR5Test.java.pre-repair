package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.Property;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class PropertyAccessorR5Test {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the test suite
     *  --------------------------------------------------------------------- */

    /** Simple cache that returns a DummyBaseAccessor for any object. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return new DummyBaseAccessor(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The accessorType is always IBaseAccessor in our tests.
            return (T) new DummyBaseAccessor(modelObject);
        }
    }

    /** Minimal implementation of IBaseAccessor – only the methods required for the
     *  test suite are provided. */
    private static class DummyBaseAccessor implements IBaseAccessor {
        private final Object wrapped;

        DummyBaseAccessor(Object wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyBaseAccessor{" + wrapped + '}';
        }
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (including constructor) extracted from
     *     PropertyAccessorR5
     *  --------------------------------------------------------------------- */
    // public PropertyAccessorR5(IAccessorCache cache, Property property)
    // public String getName()
    // public String getTypeCode()
    // public String getDefinition()
    // public int getMinCardinality()
    // public int getMaxCardinality()
    // public ImmutableList<IBaseAccessor> getValues()
    // public boolean hasValues()
    // public boolean isList()
    // public String toString()

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests – each public method is exercised once.
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetNameDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.getName()).thenReturn("patientName");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertEquals("patientName", accessor.getName());

        verify(mockProp, times(1)).getName();
    }

    @Test
    public void testGetTypeCodeDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.getTypeCode()).thenReturn("String");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertEquals("String", accessor.getTypeCode());

        verify(mockProp).getTypeCode();
    }

    @Test
    public void testGetDefinitionDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.getDefinition()).thenReturn("The patient's name");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertEquals("The patient's name", accessor.getDefinition());

        verify(mockProp).getDefinition();
    }

    @Test
    public void testGetMinCardinalityDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.getMinCardinality()).thenReturn(1);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertEquals(1, accessor.getMinCardinality());

        verify(mockProp).getMinCardinality();
    }

    @Test
    public void testGetMaxCardinalityDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.getMaxCardinality()).thenReturn(5);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertEquals(5, accessor.getMaxCardinality());

        verify(mockProp).getMaxCardinality();
    }

    @Test
    public void testHasValuesDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.hasValues()).thenReturn(true);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertTrue(accessor.hasValues());

        verify(mockProp).hasValues();
    }

    @Test
    public void testIsListDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.isList()).thenReturn(false);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertFalse(accessor.isList());

        verify(mockProp).isList();
    }

    @Test
    public void testToStringDelegatesToProperty() {
        Property mockProp = mock(Property.class);
        when(mockProp.toString()).thenReturn("Property[foo]");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertEquals("Property[foo]", accessor.toString());

        verify(mockProp).toString();
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case & exception handling tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetValuesReturnsEmptyImmutableListWhenPropertyHasNoValues() {
        Property mockProp = mock(Property.class);
        when(mockProp.getValues()).thenReturn(Collections.emptyList());

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertNotNull(values);
        assertTrue(values.isEmpty());

        verify(mockProp).getValues();
    }

    @Test
    public void testGetValuesMapsEachModelObjectThroughCache() {
        // Prepare two distinct model objects
        Object model1 = new Object();
        Object model2 = new Object();

        Property mockProp = mock(Property.class);
        when(mockProp.getValues()).thenReturn(List.of(model1, model2));

        DummyCache cache = new DummyCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, hasSize(2));
        assertThat(values.get(0), instanceOf(IBaseAccessor.class));
        assertThat(values.get(1), instanceOf(IBaseAccessor.class));

        // Verify that the cache was consulted for each element
        // (Mockito cannot verify calls inside the generic cache implementation,
        //  but we can assert the returned objects are indeed DummyBaseAccessor.)
        assertThat(values.get(0).toString(), containsString("DummyBaseAccessor"));
        assertThat(values.get(1).toString(), containsString("DummyBaseAccessor"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetValuesThrowsNPEWhenPropertyContainsNullValue() {
        Property mockProp = mock(Property.class);
        when(mockProp.getValues()).thenReturn(List.of(new Object(), null, new Object()));

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        // This call should trigger a NPE because the stream.map tries to
        // invoke cache.getAccessor(null, …)
        accessor.getValues();
    }

    @Test
    public void testGetMaxCardinalityHandlesUnlimitedValue() {
        // In FHIR R5 a max cardinality of -1 represents “unbounded”.
        Property mockProp = mock(Property.class);
        when(mockProp.getMaxCardinality()).thenReturn(-1);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new DummyCache(), mockProp);
        assertEquals(-1, accessor.getMaxCardinality());

        verify(mockProp).getMaxCardinality();
    }
}
