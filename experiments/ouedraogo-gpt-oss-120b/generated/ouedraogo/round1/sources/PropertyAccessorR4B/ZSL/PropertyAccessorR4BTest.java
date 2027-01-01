package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.Property;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyAccessorR4BTest {

    /** Simple stub implementation of {@link IBaseAccessor}. */
    private static class StubBaseAccessor extends Accessor implements IBaseAccessor {
        private final Object wrapped;

        StubBaseAccessor(IAccessorCache cache, Object wrapped) {
            super(cache);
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
            return "StubBaseAccessor[" + wrapped + "]";
        }
    }

    /** Minimal cache that always returns a {@link StubBaseAccessor} for any object. */
    private static class StubCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // raw accessor – not used in the tested code
            return new StubBaseAccessor(this, modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The test only asks for IBaseAccessor, so we ignore accessorType and cast.
            return (T) new StubBaseAccessor(this, modelObject);
        }
    }

    /** Helper to build a {@link Property} instance with the given parameters. */
    private Property buildProperty(
            String name,
            Class<?> type,
            String definition,
            int minCard,
            int maxCard,
            boolean isList,
            List<Object> values) {

        // The constructor used by HAPI‑FHIR (R4B) is:
        // Property(Object instance, String name, Class<?> type,
        //          String definition, int minCardinality, int maxCardinality,
        //          boolean isList, List<Object> values)
        return new Property(
                /* theInstance = */ this,
                name,
                type,
                definition,
                minCard,
                maxCard,
                isList,
                values);
    }

    @Test
    public void testBasicMetadataMethods() {
        Property prop = buildProperty(
                "testName",
                String.class,
                "A simple definition",
                1,
                3,
                false,
                Collections.emptyList());

        IAccessorCache cache = new StubCache();
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, prop);

        assertEquals("testName", accessor.getName());
        assertEquals("string", accessor.getTypeCode()); // HAPI returns lower‑case type code
        assertEquals("A simple definition", accessor.getDefinition());
        assertEquals(1, accessor.getMinCardinality());
        assertEquals(3, accessor.getMaxCardinality());
        assertFalse(accessor.isList());
        assertFalse(accessor.hasValues());
        assertTrue(accessor.getValues().isEmpty());

        // toString should delegate to Property.toString()
        assertEquals(prop.toString(), accessor.toString());
    }

    @Test
    public void testListPropertyWithValues() {
        List<Object> values = ImmutableList.of("value1", "value2");
        Property prop = buildProperty(
                "listProp",
                Integer.class,
                "List of integers",
                0,
                Integer.MAX_VALUE,
                true,
                values);

        IAccessorCache cache = new StubCache();
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, prop);

        // verify flags
        assertTrue(accessor.isList());
        assertTrue(accessor.hasValues());

        // verify values conversion
        ImmutableList<IBaseAccessor> wrapped = accessor.getValues();
        assertThat(wrapped, hasSize(2));
        assertThat(wrapped, everyItem(instanceOf(IBaseAccessor.class)));

        // the underlying objects should be the same as the original values
        // (our StubBaseAccessor stores the original object; we can inspect toString)
        assertThat(wrapped.get(0).toString(), containsString("value1"));
        assertThat(wrapped.get(1).toString(), containsString("value2"));
    }

    @Test
    public void testGetValuesIsImmutable() {
        List<Object> values = ImmutableList.of("onlyOne");
        Property prop = buildProperty(
                "immutableTest",
                Boolean.class,
                "Single boolean",
                1,
                1,
                false,
                values);

        IAccessorCache cache = new StubCache();
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, prop);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // Guava's ImmutableList throws UnsupportedOperationException on modification attempts
        try {
            result.add(new StubBaseAccessor(cache, "new"));
            fail("ImmutableList should not allow add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testCacheIntegrationWithGenericAccessorMethod() {
        // Prepare a property with a single custom object as value
        Object customValue = new Object() {
            @Override
            public String toString() {
                return "CustomValueObject";
            }
        };
        Property prop = buildProperty(
                "customProp",
                Object.class,
                "Custom object property",
                0,
                1,
                false,
                ImmutableList.of(customValue));

        // Use a cache that records the objects it receives
        class RecordingCache implements IAccessorCache {
            Object lastRequested = null;

            @Override
            public IAccessor getAccessor(Object modelObject) {
                lastRequested = modelObject;
                return new StubBaseAccessor(this, modelObject);
            }

            @SuppressWarnings("unchecked")
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                lastRequested = modelObject;
                return (T) new StubBaseAccessor(this, modelObject);
            }
        }

        RecordingCache cache = new RecordingCache();
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, prop);

        // Trigger getValues – this should cause the cache to be invoked with our custom object
        ImmutableList<IBaseAccessor> values = accessor.getValues();
        assertThat(values, hasSize(1));
        assertEquals(customValue, cache.lastRequested);
    }
}
