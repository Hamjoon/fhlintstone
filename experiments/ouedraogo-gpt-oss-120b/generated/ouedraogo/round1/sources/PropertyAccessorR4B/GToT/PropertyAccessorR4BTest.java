package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertyAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic delegation of all public methods to the wrapped {@link Property}</li>
 *   <li>correct handling of empty / non‑empty values lists</li>
 *   <li>proper interaction with {@link IAccessorCache} when converting values to {@link IBaseAccessor}</li>
 *   <li>edge cases such as {@code null} property and empty collections</li>
 * </ul>
 */
public class PropertyAccessorR4BTest {

    /** Simple {@link IBaseAccessor} implementation used by the stub cache. */
    private static final class DummyBaseAccessor implements IBaseAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /**
     * Very small stub implementation of {@link IAccessorCache}.
     *
     * <p>It records which objects it was asked to wrap and always returns a fresh
     * {@link DummyBaseAccessor}. This allows us to verify that
     * {@link PropertyAccessorR4B#getValues()} forwards every value to the cache
     * and returns the accessors in the same order.</p>
     */
    private static final class StubAccessorCache implements IAccessorCache {
        private final List<Object> accessedObjects = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the tested class.
            throw new UnsupportedOperationException("Not required for this test");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            accessedObjects.add(modelObject);
            // The accessor type is always {@code IBaseAccessor} in our tests.
            return (T) new DummyBaseAccessor();
        }

        /** Returns the objects that have been passed to {@link #getAccessor(Object, Class)}. */
        List<Object> getAccessedObjects() {
            return accessedObjects;
        }
    }

    /**
     * Helper that builds a {@link Property} instance with the supplied parameters.
     *
     * <p>The constructor used mirrors the one from HAPI‑FHIR (R4B) and is
     * sufficient for the purpose of these unit tests.</p>
     */
    private static Property createProperty(String name,
                                           String typeCode,
                                           String definition,
                                           int min,
                                           int max,
                                           List<Base> values,
                                           boolean isList) {
        // The first argument is the “owner” of the property – it can be any object.
        Object dummyOwner = new Object();
        return new Property(dummyOwner,
                name,
                typeCode,
                definition,
                min,
                max,
                values,
                isList);
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Delegation of simple getters                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetName() {
        Property p = createProperty("myName", "String", "def", 0, 1,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertEquals("myName", accessor.getName());
    }

    @Test
    public void testGetTypeCode() {
        Property p = createProperty("n", "CodeableConcept", "def", 0, 1,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertEquals("CodeableConcept", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        Property p = createProperty("n", "String", "some definition", 0, 1,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertEquals("some definition", accessor.getDefinition());
    }

    @Test
    public void testGetMinCardinality() {
        Property p = createProperty("n", "String", "def", 2, 5,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertEquals(2, accessor.getMinCardinality());
    }

    @Test
    public void testGetMaxCardinality() {
        Property p = createProperty("n", "String", "def", 0, 3,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertEquals(3, accessor.getMaxCardinality());
    }

    @Test
    public void testIsList_true() {
        Property p = createProperty("n", "String", "def", 0, 1,
                Collections.emptyList(), true);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsList_false() {
        Property p = createProperty("n", "String", "def", 0, 1,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertFalse(accessor.isList());
    }

    @Test
    public void testHasValues_true() {
        List<Base> values = Arrays.asList(new StringType("a"));
        Property p = createProperty("n", "String", "def", 0, 1, values, false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testHasValues_false() {
        Property p = createProperty("n", "String", "def", 0, 1,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testToStringDelegation() {
        Property p = createProperty("n", "String", "def", 0, 1,
                Collections.emptyList(), false);
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), p);
        assertEquals(p.toString(), accessor.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  2.  getValues – normal and edge cases                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValues_mapsAllValuesThroughCache() {
        // two distinct Base values
        Base v1 = new StringType("first");
        Base v2 = new StringType("second");
        List<Base> values = Arrays.asList(v1, v2);

        Property p = createProperty("n", "String", "def", 0, 2, values, true);
        StubAccessorCache cache = new StubAccessorCache();

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, p);
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        // verify size and type
        assertEquals(2, result.size());
        assertTrue(result.get(0) instanceof DummyBaseAccessor);
        assertTrue(result.get(1) instanceof DummyBaseAccessor);

        // verify that the cache received the exact same Base instances in order
        List<Object> accessed = cache.getAccessedObjects();
        assertEquals(values, accessed);
    }

    @Test
    public void testGetValues_emptyList() {
        Property p = createProperty("n", "String", "def", 0, 0,
                Collections.emptyList(), false);
        StubAccessorCache cache = new StubAccessorCache();

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, p);
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertTrue(result.isEmpty());
        assertTrue(cache.getAccessedObjects().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge case – null Property passed to the constructor               */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullProperty_NPE_onMethodCall() {
        // The constructor itself does not throw, but any subsequent call
        // should result in a NPE because the wrapped property is null.
        PropertyAccessorR4B accessor = new PropertyAccessorR4B(new StubAccessorCache(), null);
        accessor.getName(); // should throw NPE
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Verify that the cache is only consulted for getValues()           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCacheNotUsedByOtherMethods() {
        Property p = createProperty("myName", "String", "def", 1, 1,
                Collections.emptyList(), false);
        StubAccessorCache cache = new StubAccessorCache();

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(cache, p);

        // invoke every method except getValues()
        accessor.getName();
        accessor.getTypeCode();
        accessor.getDefinition();
        accessor.getMinCardinality();
        accessor.getMaxCardinality();
        accessor.isList();
        accessor.hasValues();
        accessor.toString();

        // cache should still be empty because only getValues() touches it
        assertTrue(cache.getAccessedObjects().isEmpty());
    }
}
