package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.Property;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class PropertyAccessorR5Test {

    /** Simple in‑memory cache used only for the tests. */
    private static class TestAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            return accessor == null ? null : (T) accessor;
        }
    }

    /** Minimal implementation of {@link IBaseAccessor} – children are always empty. */
    private static class SimpleBaseAccessor implements IBaseAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private TestAccessorCache cache;
    private Property mockProperty;
    private PropertyAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = new TestAccessorCache();
        mockProperty = mock(Property.class);
        accessor = new PropertyAccessorR5(cache, mockProperty);
    }

    @Test
    public void testGetName() {
        when(mockProperty.getName()).thenReturn("patientName");
        assertEquals("patientName", accessor.getName());
        verify(mockProperty).getName();
    }

    @Test
    public void testGetTypeCode() {
        when(mockProperty.getTypeCode()).thenReturn("String");
        assertEquals("String", accessor.getTypeCode());
        verify(mockProperty).getTypeCode();
    }

    @Test
    public void testGetDefinition() {
        when(mockProperty.getDefinition()).thenReturn("The name of the patient");
        assertEquals("The name of the patient", accessor.getDefinition());
        verify(mockProperty).getDefinition();
    }

    @Test
    public void testCardinalityMethods() {
        when(mockProperty.getMinCardinality()).thenReturn(0);
        when(mockProperty.getMaxCardinality()).thenReturn(1);
        assertEquals(0, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());
        verify(mockProperty).getMinCardinality();
        verify(mockProperty).getMaxCardinality();
    }

    @Test
    public void testHasValuesAndIsList() {
        when(mockProperty.hasValues()).thenReturn(true);
        when(mockProperty.isList()).thenReturn(false);
        assertTrue(accessor.hasValues());
        assertFalse(accessor.isList());
        verify(mockProperty).hasValues();
        verify(mockProperty).isList();
    }

    @Test
    public void testToStringDelegatesToProperty() {
        when(mockProperty.toString()).thenReturn("Property[patientName]");
        assertEquals("Property[patientName]", accessor.toString());
        verify(mockProperty).toString();
    }

    @Test
    public void testGetValues_WithMultipleValues() {
        // prepare dummy model objects
        Object model1 = new Object();
        Object model2 = new Object();

        // register corresponding accessors in the cache
        SimpleBaseAccessor accessor1 = new SimpleBaseAccessor();
        SimpleBaseAccessor accessor2 = new SimpleBaseAccessor();
        cache.register(model1, accessor1);
        cache.register(model2, accessor2);

        // make the Property return those model objects
        when(mockProperty.getValues()).thenReturn(Arrays.asList(model1, model2));
        when(mockProperty.hasValues()).thenReturn(true);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        // verify size and concrete type
        assertThat(values, hasSize(2));
        assertThat(values, contains((IBaseAccessor) accessor1, (IBaseAccessor) accessor2));

        // verify immutability of the returned list
        try {
            values.add(new SimpleBaseAccessor());
            fail("Returned list should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        verify(mockProperty).getValues();
    }

    @Test
    public void testGetValues_EmptyList() {
        when(mockProperty.getValues()).thenReturn(Collections.emptyList());
        when(mockProperty.hasValues()).thenReturn(false);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertTrue(values.isEmpty());
        verify(mockProperty).getValues();
    }
}
