package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyAccessorR4Test {

    /** Simple in‑memory cache used only for the unit tests. */
    private static class TestCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor a = map.get(modelObject);
            if (a == null) {
                return null;
            }
            return accessorType.cast(a);
        }
    }

    /** Minimal implementation of {@link IBaseAccessor} used for the tests. */
    private static class TestBaseAccessor implements IBaseAccessor {
        private final Object wrapped;

        TestBaseAccessor(Object wrapped) {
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
            return "TestBaseAccessor{" + wrapped + '}';
        }
    }

    private TestCache cache;

    @Before
    public void setUp() {
        cache = new TestCache();
    }

    /* ----------------------------------------------------------------------
     *  Extraction of public methods (for reference – not part of the test run)
     * ----------------------------------------------------------------------
     *  String getName()
     *  String getTypeCode()
     *  String getDefinition()
     *  int getMinCardinality()
     *  int getMaxCardinality()
     *  ImmutableList<IBaseAccessor> getValues()
     *  boolean hasValues()
     *  boolean isList()
     *  String toString()
     * ---------------------------------------------------------------------- */

    /** Helper to create a PropertyAccessorR4 instance with the supplied Property. */
    private PropertyAccessorR4 createAccessor(Property property) {
        return new PropertyAccessorR4(cache, property);
    }

    @Test
    public void testGetName() {
        Property p = new Property("myName", "String", "definition", 0, 1, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertEquals("myName", accessor.getName());
    }

    @Test
    public void testGetTypeCode() {
        Property p = new Property("name", "CodeableConcept", "def", 0, 1, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertEquals("CodeableConcept", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        Property p = new Property("name", "String", "my definition", 0, 1, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertEquals("my definition", accessor.getDefinition());
    }

    @Test
    public void testGetDefinition_Null() {
        Property p = new Property("name", "String", null, 0, 1, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertNull(accessor.getDefinition());
    }

    @Test
    public void testGetMinCardinality() {
        Property p = new Property("n", "String", "d", 2, 5, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertEquals(2, accessor.getMinCardinality());
    }

    @Test
    public void testGetMaxCardinality() {
        Property p = new Property("n", "String", "d", 0, 3, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertEquals(3, accessor.getMaxCardinality());
    }

    @Test
    public void testIsList_TrueWhenMaxGreaterThanOne() {
        Property p = new Property("n", "String", "d", 0, 2, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsList_FalseWhenMaxEqualsOne() {
        Property p = new Property("n", "String", "d", 0, 1, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertFalse(accessor.isList());
    }

    @Test
    public void testIsList_FalseWhenMaxIsZero() {
        Property p = new Property("n", "String", "d", 0, 0, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertFalse(accessor.isList());
    }

    @Test
    public void testHasValues_True() {
        StringType value = new StringType("value");
        Property p = new Property("n", "String", "d", 0, 1, Collections.singletonList(value));
        PropertyAccessorR4 accessor = createAccessor(p);
        // Register a dummy accessor for the value so that getValues() can retrieve it.
        cache.register(value, new TestBaseAccessor(value));
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testHasValues_False() {
        Property p = new Property("n", "String", "d", 0, 0, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testGetValues_EmptyList() {
        Property p = new Property("n", "String", "d", 0, 0, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        ImmutableList<IBaseAccessor> values = accessor.getValues();
        assertNotNull(values);
        assertTrue(values.isEmpty());
        // ImmutableList must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> values.add(null));
    }

    @Test
    public void testGetValues_NonEmpty() {
        StringType v1 = new StringType("first");
        StringType v2 = new StringType("second");
        List<StringType> rawValues = Arrays.asList(v1, v2);
        Property p = new Property("n", "String", "d", 0, 2, rawValues);
        // Register accessors for each raw value
        cache.register(v1, new TestBaseAccessor(v1));
        cache.register(v2, new TestBaseAccessor(v2));

        PropertyAccessorR4 accessor = createAccessor(p);
        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder(
                instanceOf(TestBaseAccessor.class),
                instanceOf(TestBaseAccessor.class)
        ));
        // Verify that the underlying objects are the ones we supplied
        Set<Object> wrapped = new HashSet<>();
        for (IBaseAccessor a : values) {
            wrapped.add(((TestBaseAccessor) a).wrapped);
        }
        assertThat(wrapped, containsInAnyOrder(v1, v2));
    }

    @Test
    public void testGetValues_NullReturnedFromCache() {
        // Create a property with a value for which the cache does NOT contain an accessor.
        StringType unknown = new StringType("unknown");
        Property p = new Property("n", "String", "d", 0, 1, Collections.singletonList(unknown));
        PropertyAccessorR4 accessor = createAccessor(p);

        // The cache returns null – the stream will map to null, and ImmutableList will contain null.
        // The class under test does not guard against this, so we expect a NullPointerException
        // when trying to collect the list (Guava's ImmutableList does not allow null elements).
        assertThrows(NullPointerException.class, accessor::getValues);
    }

    @Test
    public void testToStringDelegatesToProperty() {
        Property p = new Property("myName", "String", "def", 0, 1, Collections.emptyList());
        PropertyAccessorR4 accessor = createAccessor(p);
        assertEquals(p.toString(), accessor.toString());
    }
}
