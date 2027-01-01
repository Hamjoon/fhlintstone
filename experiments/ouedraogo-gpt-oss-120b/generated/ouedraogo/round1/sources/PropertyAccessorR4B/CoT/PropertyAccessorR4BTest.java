package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.Property;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link PropertyAccessorR4B}.
 *
 * Public methods (including signatures) extracted from the class:
 * <ul>
 *   <li>String getName()</li>
 *   <li>String getTypeCode()</li>
 *   <li>String getDefinition()</li>
 *   <li>int getMinCardinality()</li>
 *   <li>int getMaxCardinality()</li>
 *   <li>ImmutableList<IBaseAccessor> getValues()</li>
 *   <li>boolean hasValues()</li>
 *   <li>boolean isList()</li>
 *   <li>String toString()</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge‑cases (nulls, empty strings,
 * zero/negative cardinalities, empty value lists) and an error scenario
 * where the cache returns {@code null} for a value (which should lead to
 * a {@link NullPointerException} when the stream is collected).
 */
public class PropertyAccessorR4BTest {

    /** Simple {@link IBaseAccessor} implementation used by the fake cache. */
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
            return "DummyBaseAccessor[" + wrapped + "]";
        }
    }

    /**
     * Very small {@link IAccessorCache} implementation that returns a
     * {@link DummyBaseAccessor} for any object it receives.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, DummyBaseAccessor> map = new IdentityHashMap<>();

        /** Register a mapping that will be returned by {@code getAccessor}. */
        void register(Object modelObject) {
            map.put(modelObject, new DummyBaseAccessor(modelObject));
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by PropertyAccessorR4B, but required by the interface.
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Only IBaseAccessor is ever requested by the class under test.
            if (accessorType == IBaseAccessor.class) {
                return (T) map.get(modelObject);
            }
            return null;
        }
    }

    private SimpleAccessorCache cache;
    private Property mockedProperty;
    private PropertyAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
        mockedProperty = Mockito.mock(Property.class);
        accessor = new PropertyAccessorR4B(cache, mockedProperty);
    }

    /* ---------- basic functional tests ---------- */

    @Test
    public void testGetName() {
        Mockito.when(mockedProperty.getName()).thenReturn("patient");
        assertEquals("patient", accessor.getName());
    }

    @Test
    public void testGetName_Null() {
        Mockito.when(mockedProperty.getName()).thenReturn(null);
        assertNull(accessor.getName());
    }

    @Test
    public void testGetTypeCode() {
        Mockito.when(mockedProperty.getTypeCode()).thenReturn("Reference");
        assertEquals("Reference", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        Mockito.when(mockedProperty.getDefinition()).thenReturn("A reference to a patient");
        assertEquals("A reference to a patient", accessor.getDefinition());
    }

    @Test
    public void testGetMinCardinality() {
        Mockito.when(mockedProperty.getMinCardinality()).thenReturn(1);
        assertEquals(1, accessor.getMinCardinality());
    }

    @Test
    public void testGetMinCardinality_NegativeEdge() {
        Mockito.when(mockedProperty.getMinCardinality()).thenReturn(-5);
        assertEquals(-5, accessor.getMinCardinality());
    }

    @Test
    public void testGetMaxCardinality() {
        Mockito.when(mockedProperty.getMaxCardinality()).thenReturn(3);
        assertEquals(3, accessor.getMaxCardinality());
    }

    @Test
    public void testGetMaxCardinality_Unbounded() {
        // In FHIR -1 is used to denote “no upper bound”.
        Mockito.when(mockedProperty.getMaxCardinality()).thenReturn(-1);
        assertEquals(-1, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValues_True() {
        Mockito.when(mockedProperty.hasValues()).thenReturn(true);
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testHasValues_False() {
        Mockito.when(mockedProperty.hasValues()).thenReturn(false);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testIsList_True() {
        Mockito.when(mockedProperty.isList()).thenReturn(true);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsList_False() {
        Mockito.when(mockedProperty.isList()).thenReturn(false);
        assertFalse(accessor.isList());
    }

    @Test
    public void testToString_Delegates() {
        Mockito.when(mockedProperty.toString()).thenReturn("Property[patient]");
        assertEquals("Property[patient]", accessor.toString());
    }

    /* ---------- getValues tests ---------- */

    @Test
    public void testGetValues_MultipleElements() {
        // Prepare dummy model objects that the property will return.
        Object value1 = "value1";
        Object value2 = 42;
        List<Object> values = Arrays.asList(value1, value2);
        Mockito.when(mockedProperty.getValues()).thenReturn(values);

        // Register them with the cache so that the accessor can retrieve a DummyBaseAccessor.
        cache.register(value1);
        cache.register(value2);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(
                instanceOf(DummyBaseAccessor.class),
                instanceOf(DummyBaseAccessor.class)
        ));

        // Verify that the wrapped objects are the ones we passed.
        Set<Object> wrapped = new HashSet<>();
        for (IBaseAccessor a : result) {
            wrapped.add(((DummyBaseAccessor) a).wrapped);
        }
        assertThat(wrapped, containsInAnyOrder(value1, value2));
    }

    @Test
    public void testGetValues_EmptyList() {
        Mockito.when(mockedProperty.getValues()).thenReturn(Collections.emptyList());
        ImmutableList<IBaseAccessor> result = accessor.getValues();
        assertTrue(result.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetValues_CacheReturnsNull_ThrowsNPE() {
        // Property returns a list with a single element.
        Object unknown = new Object();
        Mockito.when(mockedProperty.getValues()).thenReturn(Collections.singletonList(unknown));

        // Do NOT register the object with the cache – getAccessor will return null.
        accessor.getValues(); // should throw NPE when stream tries to collect null.
    }

    /* ---------- edge‑case tests for null returns from Property ---------- */

    @Test
    public void testGetValues_NullReturnedFromProperty() {
        // Property.getValues() returning null should be treated as empty.
        Mockito.when(mockedProperty.getValues()).thenReturn(null);
        // The implementation calls .stream() on the result, which would throw NPE.
        // Therefore we assert that a NPE is indeed thrown – this documents the current
        // contract (the class does not guard against null).
        try {
            accessor.getValues();
            fail("Expected NullPointerException because Property#getValues() returned null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetName_EmptyString() {
        Mockito.when(mockedProperty.getName()).thenReturn("");
        assertEquals("", accessor.getName());
    }

    @Test
    public void testGetTypeCode_EmptyString() {
        Mockito.when(mockedProperty.getTypeCode()).thenReturn("");
        assertEquals("", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition_EmptyString() {
        Mockito.when(mockedProperty.getDefinition()).thenReturn("");
        assertEquals("", accessor.getDefinition());
    }
}
