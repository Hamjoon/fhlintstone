package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4b.model.Property;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyAccessorR4BTest {

    /** Simple stub implementation of {@link IBaseAccessor}. */
    private static class StubBaseAccessor implements IBaseAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Simple cache that can be pre‑populated with model‑object → accessor mappings. */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new IdentityHashMap<>();

        /** Register a mapping that will be returned by {@code getAccessor(..., type)}. */
        <T extends IAccessor> void register(Object modelObject, T accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor acc = map.get(modelObject);
            if (acc == null) {
                return null;
            }
            // The stub cache only stores objects of the correct type, so a cast is safe for the tests.
            return (T) acc;
        }
    }

    @Test
    public void testGetName() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getName()).thenReturn("patientName");

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertEquals("patientName", accessor.getName());
    }

    @Test
    public void testGetTypeCode() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getTypeCode()).thenReturn("String");

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertEquals("String", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getDefinition()).thenReturn("The human readable definition.");

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertEquals("The human readable definition.", accessor.getDefinition());
    }

    @Test
    public void testCardinality() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getMinCardinality()).thenReturn(0);
        Mockito.when(property.getMaxCardinality()).thenReturn(1);

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertEquals(0, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValuesTrue() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.hasValues()).thenReturn(true);

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testHasValuesFalse() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.hasValues()).thenReturn(false);

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testIsListTrue() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.isList()).thenReturn(true);

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsListFalse() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.isList()).thenReturn(false);

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertFalse(accessor.isList());
    }

    @Test
    public void testToString() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.toString()).thenReturn("Property{name='age'}");

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        assertEquals("Property{name='age'}", accessor.toString());
    }

    @Test
    public void testGetValuesMultipleElements() {
        // Prepare a mock Property that returns two model objects.
        Property property = Mockito.mock(Property.class);
        Object modelObj1 = new Object();
        Object modelObj2 = new Object();
        List<Object> modelValues = Arrays.asList(modelObj1, modelObj2);
        Mockito.when(property.getValues()).thenReturn(modelValues);

        // Prepare a stub cache that knows how to turn those model objects into accessors.
        StubAccessorCache cache = new StubAccessorCache();
        StubBaseAccessor accessor1 = new StubBaseAccessor();
        StubBaseAccessor accessor2 = new StubBaseAccessor();
        cache.register(modelObj1, accessor1);
        cache.register(modelObj2, accessor2);

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, property);
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertThat(result, hasSize(2));
        assertSame(accessor1, result.get(0));
        assertSame(accessor2, result.get(1));
    }

    @Test
    public void testGetValuesEmptyList() {
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getValues()).thenReturn(Collections.emptyList());

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetValuesWhenCacheReturnsNull() {
        // Property returns a single value but the cache does not have a mapping for it.
        Property property = Mockito.mock(Property.class);
        Object unknown = new Object();
        Mockito.when(property.getValues()).thenReturn(Collections.singletonList(unknown));

        // Cache is empty – getAccessor will return null.
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), property);
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // The stream maps a null accessor, so the resulting list contains a single null element.
        assertThat(result, hasSize(1));
        assertNull(result.get(0));
    }
}
