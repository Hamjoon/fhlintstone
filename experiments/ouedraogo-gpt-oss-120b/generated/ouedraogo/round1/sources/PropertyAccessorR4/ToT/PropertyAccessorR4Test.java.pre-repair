package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyAccessorR4}.
 *
 * <p>The tests are written without any mocking frameworks – a tiny in‑memory
 * {@link IAccessorCache} implementation is provided that returns concrete
 * {@link IBaseAccessor} instances.  All behaviours of {@code PropertyAccessorR4}
 * are verified: delegation to the wrapped {@link Property}, correct handling of
 * empty collections, immutability of the returned {@link ImmutableList}, and the
 * {@code toString()} contract.</p>
 */
public class PropertyAccessorR4Test {

    /* -------------------------------------------------------------
     * Helper classes used by the tests
     * ------------------------------------------------------------- */

    /** Simple {@link IBaseAccessor} implementation that records the wrapped model object. */
    private static final class SimpleBaseAccessor implements IBaseAccessor {
        private final Object modelObject;

        SimpleBaseAccessor(Object modelObject) {
            this.modelObject = modelObject;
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
            return "SimpleBaseAccessor{" + modelObject + '}';
        }
    }

    /** Minimal {@link IAccessorCache} that always returns a {@link SimpleBaseAccessor}. */
    private static final class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return new SimpleBaseAccessor(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // In real code the cache would honour accessorType; for the test we
            // simply return a SimpleBaseAccessor cast to the requested type.
            IAccessor accessor = getAccessor(modelObject);
            return (T) accessor;
        }
    }

    /* -------------------------------------------------------------
     * Factory method to create a Property instance with the desired
     * configuration.  The constructor used mirrors the public HAPI‑FHIR
     * API (owner, name, typeCode, min, max, definition, values, list).
     * ------------------------------------------------------------- */
    private static Property createProperty(
            String name,
            String typeCode,
            String definition,
            int min,
            int max,
            List<?> values,
            boolean isList) {

        // The first argument (owner) is not used by the accessor logic; we can pass null.
        return new Property(
                null,               // owner
                name,
                typeCode,
                min,
                max,
                definition,
                values,
                isList);
    }

    /* -------------------------------------------------------------
     * 1️⃣  Test that all simple getters delegate correctly to the
     *     wrapped {@link Property}.
     * ------------------------------------------------------------- */
    @Test
    public void testSimpleDelegatingGetters() {
        Property property = createProperty(
                "patientName",
                "string",
                "The name of the patient",
                1,
                1,
                Collections.emptyList(),
                false);

        IAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        assertEquals("patientName", accessor.getName());
        assertEquals("string", accessor.getTypeCode());
        assertEquals("The name of the patient", accessor.getDefinition());
        assertEquals(1, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());
        assertFalse(accessor.isList());
        assertFalse(accessor.hasValues());
    }

    /* -------------------------------------------------------------
     * 2️⃣  Test {@code getValues()} when the underlying {@link Property}
     *     contains several model objects.  The cache must wrap each
     *     element with a concrete {@link IBaseAccessor} and the resulting
     *     list must be immutable.
     * ------------------------------------------------------------- */
    @Test
    public void testGetValuesWrapsWithCacheAndIsImmutable() {
        // Sample model objects that the Property will expose.
        String value1 = "Alice";
        Integer value2 = 42;
        List<Object> rawValues = List.of(value1, value2);

        Property property = createProperty(
                "mixedValues",
                "any",
                "A property with heterogeneous values",
                0,
                2,
                rawValues,
                true);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        ImmutableList<IBaseAccessor> wrapped = accessor.getValues();

        // Verify size and order
        assertThat(wrapped, hasSize(2));
        assertThat(wrapped.get(0).toString(), containsString(value1));
        assertThat(wrapped.get(1).toString(), containsString(value2.toString()));

        // Verify immutability – attempts to modify should throw UnsupportedOperationException
        try {
            wrapped.add(new SimpleBaseAccessor("new"));
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /* -------------------------------------------------------------
     * 3️⃣  Edge case: Property with an empty (but non‑null) values list.
     *     The accessor must return an empty {@link ImmutableList}
     *     without delegating to the cache.
     * ------------------------------------------------------------- */
    @Test
    public void testGetValuesWithEmptyList() {
        Property property = createProperty(
                "emptyValues",
                "string",
                "No values present",
                0,
                0,
                Collections.emptyList(),
                false);

        // Use a cache that throws if it is called – we should never reach it.
        IAccessorCache cache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                throw new AssertionError("Cache should not be consulted for empty values");
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                throw new AssertionError("Cache should not be consulted for empty values");
            }
        };

        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);
        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertTrue("Expected empty list when property has no values", values.isEmpty());
    }

    /* -------------------------------------------------------------
     * 4️⃣  Verify that {@code toString()} is a pure delegation to the
     *     wrapped Property's {@code toString()} implementation.
     * ------------------------------------------------------------- */
    @Test
    public void testToStringDelegates() {
        Property property = createProperty(
                "desc",
                "string",
                "Just a description",
                0,
                1,
                Collections.emptyList(),
                false);

        PropertyAccessorR4 accessor = new PropertyAccessorR4(new SimpleAccessorCache(), property);

        assertEquals(property.toString(), accessor.toString());
    }

    /* -------------------------------------------------------------
     * 5️⃣  Additional sanity check: calling {@code getValues()} multiple
     *     times must produce equal (but not necessarily identical) lists.
     * ------------------------------------------------------------- */
    @Test
    public void testGetValuesIdempotent() {
        Property property = createProperty(
                "repeat",
                "string",
                "Repeated calls",
                0,
                1,
                List.of("once"),
                false);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, property);

        ImmutableList<IBaseAccessor> firstCall = accessor.getValues();
        ImmutableList<IBaseAccessor> secondCall = accessor.getValues();

        assertEquals(firstCall, secondCall);
        // They are distinct objects (ImmutableList creates a new instance each call)
        assertNotSame(firstCall, secondCall);
    }
}
