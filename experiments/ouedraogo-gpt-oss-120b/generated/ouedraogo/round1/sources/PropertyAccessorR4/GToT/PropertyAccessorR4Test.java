package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4.model.Property;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyAccessorR4}.
 *
 * The suite covers:
 *   • basic happy‑path verification of each public method,
 *   • edge‑case scenarios (empty values, multiple values, immutable result list),
 *   • error handling (null {@code Property} argument, null cache handling inside the accessor).
 *
 * No external mocking frameworks are used – a tiny in‑memory {@link IAccessorCache}
 * implementation and a dummy {@link IBaseAccessor} are provided to exercise the
 * {@code getValues()} mapping logic.
 */
public class PropertyAccessorR4Test {

    /* --------------------------------------------------------------------- *
     *  Helper test doubles
     * --------------------------------------------------------------------- */

    /** Simple {@link IBaseAccessor} implementation used for the {@code getValues()} tests. */
    private static final class DummyBaseAccessor implements IBaseAccessor {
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

    /**
     * Minimal {@link IAccessorCache} that returns a {@link DummyBaseAccessor}
     * for any model object when asked for an {@link IBaseAccessor}.
     * It also records the last call parameters for verification.
     */
    private static final class RecordingCache implements IAccessorCache {
        Object lastModelObject;
        Class<?> lastRequestedType;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite
            throw new UnsupportedOperationException("Not needed");
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastModelObject = modelObject;
            this.lastRequestedType = accessorType;
            // The only accessor type we ever request is IBaseAccessor
            if (IBaseAccessor.class.isAssignableFrom(accessorType)) {
                return (T) new DummyBaseAccessor(modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Factory methods for reusable Property instances
     * --------------------------------------------------------------------- */

    private static Property createProperty(String name,
                                            String typeCode,
                                            String definition,
                                            int min,
                                            int max,
                                            List<Object> values,
                                            boolean isList) {
        // HAPI‑FHIR's Property has a public constructor matching these parameters.
        return new Property(name, typeCode, definition, min, max, values, isList);
    }

    private static Property simpleProperty() {
        return createProperty(
                "status",
                "code",
                "The status of the resource",
                1,
                1,
                Collections.emptyList(),
                false);
    }

    private static Property propertyWithValues(List<Object> values, boolean isList) {
        return createProperty(
                "identifier",
                "Identifier",
                "Business identifier",
                0,
                values.size(),
                values,
                isList);
    }

    /* --------------------------------------------------------------------- *
     *  Basic happy‑path tests – one per public method
     * --------------------------------------------------------------------- */

    @Test
    public void testGetName() {
        Property p = simpleProperty();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertEquals("status", accessor.getName());
    }

    @Test
    public void testGetTypeCode() {
        Property p = simpleProperty();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertEquals("code", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        Property p = simpleProperty();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertEquals("The status of the resource", accessor.getDefinition());
    }

    @Test
    public void testGetMinCardinality() {
        Property p = simpleProperty();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertEquals(1, accessor.getMinCardinality());
    }

    @Test
    public void testGetMaxCardinality() {
        Property p = simpleProperty();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertEquals(1, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValues_whenEmpty() {
        Property p = simpleProperty(); // no values
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testHasValues_whenNonEmpty() {
        Property p = propertyWithValues(Arrays.asList("v1", "v2"), true);
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testIsList_true() {
        Property p = propertyWithValues(Collections.singletonList("only"), true);
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsList_false() {
        Property p = simpleProperty(); // isList == false
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertFalse(accessor.isList());
    }

    @Test
    public void testToString_delegatesToProperty() {
        Property p = simpleProperty();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        assertEquals(p.toString(), accessor.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case & exception tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetValues_singleValue() {
        String value = "singleValue";
        Property p = propertyWithValues(Collections.singletonList(value), false);
        RecordingCache cache = new RecordingCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, p);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // verify mapping via cache
        assertEquals(1, result.size());
        assertThat(result.get(0).toString(), containsString(value));

        // ensure cache was called with the correct type token
        assertSame(value, cache.lastModelObject);
        assertEquals(IBaseAccessor.class, cache.lastRequestedType);
    }

    @Test
    public void testGetValues_multipleValues() {
        List<Object> values = Arrays.asList("a", 42, new Date(0));
        Property p = propertyWithValues(values, true);
        RecordingCache cache = new RecordingCache();
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache, p);

        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertEquals(values.size(), result.size());

        // each element should be a DummyBaseAccessor wrapping the original value
        for (int i = 0; i < values.size(); i++) {
            assertTrue(result.get(i) instanceof DummyBaseAccessor);
            assertEquals(values.get(i), ((DummyBaseAccessor) result.get(i)).wrapped);
        }
    }

    @Test
    public void testGetValues_returnsImmutableList() {
        Property p = propertyWithValues(Collections.singletonList("immutable"), false);
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        ImmutableList<IBaseAccessor> values = accessor.getValues();

        try {
            values.add(new DummyBaseAccessor("shouldFail"));
            fail("ImmutableList should throw UnsupportedOperationException on mutation");
        } catch (UnsupportedOperationException expected) {
            // expected – test passes
        }
    }

    @Test
    public void testConstructor_nullProperty_throwsNPE() {
        try {
            new PropertyAccessorR4(new RecordingCache(), null);
            fail("Constructor should throw NullPointerException when property is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testConstructor_nullCache_throwsNPE() {
        Property p = simpleProperty();
        try {
            new PropertyAccessorR4(null, p);
            fail("Constructor should throw NullPointerException when cache is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetValues_whenPropertyHasNoValues_returnsEmptyImmutableList() {
        Property p = simpleProperty(); // empty values
        PropertyAccessorR4 accessor = new PropertyAccessorR4(new RecordingCache(), p);
        ImmutableList<IBaseAccessor> result = accessor.getValues();
        assertTrue(result.isEmpty());
    }
}
