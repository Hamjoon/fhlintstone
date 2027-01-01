package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;

import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4b.model.Property;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache}. */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IBaseAccessor> stubMap = new HashMap<>();

        /** registers a model object together with the {@link IBaseAccessor} that should be returned for it. */
        void register(Object modelObject, IBaseAccessor accessor) {
            stubMap.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by PropertyAccessorR4B – return whatever we have or null.
            return stubMap.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = stubMap.get(modelObject);
            if (accessor == null) {
                return null;
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException("Registered accessor is not of type " + accessorType);
            }
            return (T) accessor;
        }
    }

    /** Minimal {@link IBaseAccessor} implementation used in the tests. */
    private static class DummyBaseAccessor implements IBaseAccessor {
        private final String id;

        DummyBaseAccessor(String id) {
            this.id = id;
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
            return "DummyBaseAccessor(" + id + ")";
        }
    }

    private StubAccessorCache cache;
    private Property mockProperty;
    private PropertyAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new StubAccessorCache();
        mockProperty = Mockito.mock(Property.class);
        accessor = new PropertyAccessorR4B(cache, mockProperty);
    }

    @Test
    public void testGetName() {
        Mockito.when(mockProperty.getName()).thenReturn("patient");
        assertEquals("patient", accessor.getName());
    }

    @Test
    public void testGetTypeCode() {
        Mockito.when(mockProperty.getTypeCode()).thenReturn("Reference");
        assertEquals("Reference", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        Mockito.when(mockProperty.getDefinition()).thenReturn("Reference to a patient");
        assertEquals("Reference to a patient", accessor.getDefinition());
    }

    @Test
    public void testCardinality() {
        Mockito.when(mockProperty.getMinCardinality()).thenReturn(0);
        Mockito.when(mockProperty.getMaxCardinality()).thenReturn(1);
        assertEquals(0, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValues_true() {
        Mockito.when(mockProperty.hasValues()).thenReturn(true);
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testHasValues_false() {
        Mockito.when(mockProperty.hasValues()).thenReturn(false);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testIsList_true() {
        Mockito.when(mockProperty.isList()).thenReturn(true);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsList_false() {
        Mockito.when(mockProperty.isList()).thenReturn(false);
        assertFalse(accessor.isList());
    }

    @Test
    public void testToStringDelegates() {
        Mockito.when(mockProperty.toString()).thenReturn("Property[name=foo]");
        assertEquals("Property[name=foo]", accessor.toString());
    }

    @Test
    public void testGetValues_EmptyList() {
        Mockito.when(mockProperty.getValues()).thenReturn(Collections.emptyList());

        ImmutableList<IBaseAccessor> values = accessor.getValues();
        assertNotNull(values);
        assertTrue(values.isEmpty());
    }

    @Test
    public void testGetValues_NonEmptyList() {
        // Prepare mock return values from Property
        List<Object> modelValues = Arrays.asList("val1", "val2", 42);
        Mockito.when(mockProperty.getValues()).thenReturn(modelValues);

        // Register corresponding DummyBaseAccessor instances in the cache
        DummyBaseAccessor acc1 = new DummyBaseAccessor("val1");
        DummyBaseAccessor acc2 = new DummyBaseAccessor("val2");
        DummyBaseAccessor acc3 = new DummyBaseAccessor("42");
        cache.register("val1", acc1);
        cache.register("val2", acc2);
        cache.register(42, acc3);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // Verify immutability and content
        assertThat(result, hasSize(3));
        assertThat(result, contains(acc1, acc2, acc3));

        // Trying to modify the list should throw an UnsupportedOperationException
        try {
            result.add(new DummyBaseAccessor("new"));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetValues_CacheReturnsNull() {
        // Property returns a single value for which the cache does not have an accessor.
        Mockito.when(mockProperty.getValues()).thenReturn(Collections.singletonList("unknown"));
        // No registration in cache -> getAccessor returns null
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // The stream in PropertyAccessorR4B will collect a null element; we expect it to be present.
        assertThat(result, hasSize(1));
        assertNull(result.get(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCacheWrongTypeThrows() {
        // Property returns a value that is registered with an accessor of the wrong type.
        Object modelObj = "stringValue";
        Mockito.when(mockProperty.getValues()).thenReturn(Collections.singletonList(modelObj));

        // Register an accessor that does NOT implement IBaseAccessor (e.g., a plain Accessor)
        IAccessor wrongAccessor = new Accessor(cache) { };
        cache.register(modelObj, (IBaseAccessor) wrongAccessor); // will cause a ClassCastException later

        // The call should trigger IllegalArgumentException from StubAccessorCache
        accessor.getValues();
    }
}
