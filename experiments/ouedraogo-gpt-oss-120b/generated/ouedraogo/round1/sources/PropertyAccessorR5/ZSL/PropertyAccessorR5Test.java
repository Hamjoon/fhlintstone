package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyAccessorR5Test {

    /** Simple cache implementation used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IBaseAccessor> store = new IdentityHashMap<>();

        /** Registers an accessor that will be returned for the given model object. */
        void register(Object modelObject, IBaseAccessor accessor) {
            store.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return store.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor acc = store.get(modelObject);
            if (acc == null) {
                throw new IllegalArgumentException("No accessor registered for object: " + modelObject);
            }
            if (!accessorType.isInstance(acc)) {
                throw new IllegalArgumentException("Registered accessor is not of requested type");
            }
            return (T) acc;
        }
    }

    /** Minimal implementation of {@link IBaseAccessor} used for the tests. */
    private static class DummyBaseAccessor implements IBaseAccessor {
        private final Base wrapped;

        DummyBaseAccessor(Base wrapped) {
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

    /**
     * Helper that creates a {@link Property} with the supplied arguments.
     *
     * @param name          property name
     * @param typeCode      type code
     * @param definition    definition text
     * @param min           minimum cardinality
     * @param max           maximum cardinality
     * @param values        list of {@link Base} values (may be empty)
     * @return a fully initialised {@link Property}
     */
    private Property createProperty(String name,
                                    String typeCode,
                                    String definition,
                                    int min,
                                    int max,
                                    List<Base> values) {
        // The first argument of the Property constructor is the owning FHIR object.
        // For the purpose of these unit tests the owning object is irrelevant, so we pass null.
        return new Property(null, name, typeCode, definition, min, max, values);
    }

    @Test
    public void testSimpleGettersDelegateToProperty() {
        Property prop = createProperty("patientName", "string", "The name of the patient",
                1, 1, Collections.emptyList());

        SimpleAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        assertEquals("patientName", accessor.getName());
        assertEquals("string", accessor.getTypeCode());
        assertEquals("The name of the patient", accessor.getDefinition());
        assertEquals(1, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValuesTrueWhenValuesPresent() {
        List<Base> values = Arrays.asList(new StringType("Alice"), new StringType("Bob"));
        Property prop = createProperty("names", "string", "list of names", 0, 2, values);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        assertTrue("hasValues should be true when the underlying Property contains values", accessor.hasValues());
    }

    @Test
    public void testHasValuesFalseWhenNoValues() {
        Property prop = createProperty("empty", "string", "no values here", 0, 0, Collections.emptyList());

        SimpleAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        assertFalse("hasValues should be false when the underlying Property has an empty list", accessor.hasValues());
    }

    @Test
    public void testIsListBasedOnCardinality() {
        // max > 1 => list
        Property listProp = createProperty("tags", "code", "multiple tags", 0, 5, Collections.emptyList());
        // max == 1 => not a list
        Property singleProp = createProperty("status", "code", "single status", 0, 1, Collections.emptyList());

        SimpleAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR5 listAccessor = new PropertyAccessorR5(cache, listProp);
        PropertyAccessorR5 singleAccessor = new PropertyAccessorR5(cache, singleProp);

        assertTrue("isList should be true when maxCardinality > 1", listAccessor.isList());
        assertFalse("isList should be false when maxCardinality == 1", singleAccessor.isList());
    }

    @Test
    public void testGetValuesReturnsWrappedAccessorsInOrder() {
        Base first = new StringType("first");
        Base second = new StringType("second");
        List<Base> values = Arrays.asList(first, second);

        Property prop = createProperty("orderedValues", "string", "ordered test values", 0, 2, values);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        DummyBaseAccessor firstAcc = new DummyBaseAccessor(first);
        DummyBaseAccessor secondAcc = new DummyBaseAccessor(second);
        cache.register(first, firstAcc);
        cache.register(second, secondAcc);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // Verify immutability and order
        assertThat(result, is(ImmutableList.of(firstAcc, secondAcc)));
        assertEquals(2, result.size());

        // Ensure the returned objects are exactly the ones supplied by the cache
        assertSame(firstAcc, result.get(0));
        assertSame(secondAcc, result.get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetValuesFailsWhenCacheHasNoEntry() {
        Base stray = new StringType("lonely");
        Property prop = createProperty("lonelyProp", "string", "no cache entry", 0, 1,
                Collections.singletonList(stray));

        SimpleAccessorCache cache = new SimpleAccessorCache(); // deliberately empty
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        // This call should trigger the IllegalArgumentException defined in SimpleAccessorCache
        accessor.getValues();
    }

    @Test
    public void testToStringDelegatesToProperty() {
        Property prop = createProperty("toStringTest", "string", "testing toString", 0, 1,
                Collections.emptyList());

        SimpleAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, prop);

        assertEquals("toString should be delegated to the wrapped Property",
                prop.toString(), accessor.toString());
    }
}
