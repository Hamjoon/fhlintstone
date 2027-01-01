package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

import com.google.common.collect.ImmutableList;

/**
 * JUnit‑4 test suite for {@link ValueSetAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour when the wrapped {@link ValueSet} contains a value.</li>
 *   <li>Behaviour when the wrapped {@link ValueSet} does **not** contain a value.</li>
 *   <li>Edge cases such as empty strings.</li>
 *   <li>Verification that the {@link IAccessorCache} is consulted for the compose component.</li>
 * </ul>
 */
public class ValueSetAccessorR4Test {

    /** Simple in‑memory implementation of {@link IAccessorCache} used by the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return (T) accessor;
        }

        /** Register a model‑object → accessor mapping. */
        public void put(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }
    }

    /** Minimal concrete implementation of {@link IValueSetComposeComponentAccessor}. */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of();
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper method to create a fresh accessor under test.
     * --------------------------------------------------------------------- */
    private ValueSetAccessorR4 createAccessor(ValueSet vs, SimpleAccessorCache cache) {
        return new ValueSetAccessorR4(cache, vs);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getName()
     * --------------------------------------------------------------------- */
    @Test
    public void testGetName_Present() {
        ValueSet vs = new ValueSet();
        vs.setName("TestName");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> result = accessor.getName();

        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void testGetName_Absent() {
        ValueSet vs = new ValueSet(); // no name set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> result = accessor.getName();

        assertFalse("Name should be absent", result.isPresent());
    }

    @Test
    public void testGetName_EmptyString() {
        ValueSet vs = new ValueSet();
        vs.setName("");                     // empty string is a legal value for FHIR
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> result = accessor.getName();

        // hasName() returns true for an empty string (FHIR treats it as “present”)
        assertTrue("Empty string should be reported as present", result.isPresent());
        assertEquals("", result.get());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getUrl()
     * --------------------------------------------------------------------- */
    @Test
    public void testGetUrl_Present() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/valueset");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals("http://example.org/valueset", result.get());
    }

    @Test
    public void testGetUrl_Absent() {
        ValueSet vs = new ValueSet(); // no URL set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getDescription()
     * --------------------------------------------------------------------- */
    @Test
    public void testGetDescription_Present() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A sample ValueSet description");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals("A sample ValueSet description", result.get());
    }

    @Test
    public void testGetDescription_Absent() {
        ValueSet vs = new ValueSet(); // description not set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getCompose()
     * --------------------------------------------------------------------- */
    @Test
    public void testGetCompose_Present() {
        // Build a ValueSet with a compose component
        ValueSet vs = new ValueSet();
        ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();
        vs.setCompose(compose);

        // Prepare a cache that returns a dummy accessor for the compose component
        SimpleAccessorCache cache = new SimpleAccessorCache();
        DummyComposeAccessor dummyAccessor = new DummyComposeAccessor();
        cache.put(compose, dummyAccessor);

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertTrue("Compose accessor should be present", result.isPresent());
        assertSame("Returned accessor must be the one supplied by the cache",
                dummyAccessor, result.get());
    }

    @Test
    public void testGetCompose_Absent() {
        // ValueSet without a compose component
        ValueSet vs = new ValueSet();
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertFalse("Compose accessor should be absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / defensive tests
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache() {
        // According to the implementation, the superclass constructor will NPE
        // when it tries to store the cache. We assert that this is indeed the case.
        new ValueSetAccessorR4(null, new ValueSet());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullValueSet() {
        // The superclass expects a non‑null metadata resource; passing null should NPE.
        SimpleAccessorCache cache = new SimpleAccessorCache();
        new ValueSetAccessorR4(cache, null);
    }

    @Test
    public void testRepeatedCallsReturnSameOptionalInstance() {
        // Verify that repeated calls do not alter state.
        ValueSet vs = new ValueSet();
        vs.setName("StableName");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IValueSetAccessor accessor = createAccessor(vs, cache);
        Optional<String> first = accessor.getName();
        Optional<String> second = accessor.getName();

        assertEquals(first, second);
        assertSame(first, second); // Optional objects are immutable, same instance is allowed
    }
}
