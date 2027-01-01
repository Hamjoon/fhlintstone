package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetAccessorR4Test {

    /** Simple stub implementation of {@link IAccessorCache}. */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** Register a model object together with the accessor that should be returned for it. */
        <T extends IAccessor> void register(Object modelObject, T accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the code under test, but we provide a harmless implementation.
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                // In a real environment the cache would create a new accessor; for the test we
                // simply return null to indicate “not found”.
                return null;
            }
            // The test guarantees that the stored accessor is of the requested type.
            return (T) accessor;
        }
    }

    /** Minimal stub for {@link IValueSetComposeComponentAccessor}. */
    private static class StubComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return com.google.common.collect.ImmutableList.of();
        }

        @Override
        public com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return com.google.common.collect.ImmutableList.of();
        }

        // The remaining methods belong to the super‑interfaces (IBackboneElementAccessor, etc.).
        // They are not needed for the current test suite, so we provide no‑op implementations.

        @Override
        public java.util.Optional<String> getId() {
            return Optional.empty();
        }

        @Override
        public java.util.Optional<String> getExtension() {
            return Optional.empty();
        }

        @Override
        public java.util.Optional<String> getModifierExtension() {
            return Optional.empty();
        }
    }

    /** Helper that creates a fresh {@link ValueSetAccessorR4} with a stub cache. */
    private static ValueSetAccessorR4 createAccessor(ValueSet valueSet, StubAccessorCache cache) {
        return new ValueSetAccessorR4(cache, valueSet);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getName()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetName_whenPresent_returnsOptionalWithValue() {
        ValueSet vs = new ValueSet();
        vs.setName("MyValueSet");

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> name = accessor.getName();
        assertTrue("Name should be present", name.isPresent());
        assertEquals("MyValueSet", name.get());
    }

    @Test
    public void testGetName_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // no name set

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        assertFalse("Name should be absent", accessor.getName().isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getUrl()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetUrl_whenPresent_returnsOptionalWithValue() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/fhir/ValueSet/test");

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/test", url.get());
    }

    @Test
    public void testGetUrl_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // no URL set

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        assertFalse(accessor.getUrl().isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getDescription()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetDescription_whenPresent_returnsOptionalWithValue() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A description for the test ValueSet");

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A description for the test ValueSet", desc.get());
    }

    @Test
    public void testGetDescription_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // no description

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        assertFalse(accessor.getDescription().isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getCompose()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetCompose_whenPresent_returnsAccessorFromCache() {
        // Build a ValueSet with a non‑null compose component.
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);

        // Prepare a stub cache that will return a known compose accessor.
        StubAccessorCache cache = new StubAccessorCache();
        StubComposeAccessor composeAccessor = new StubComposeAccessor();
        cache.register(compose, composeAccessor);

        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<IValueSetComposeComponentAccessor> opt = accessor.getCompose();
        assertTrue("Compose accessor should be present", opt.isPresent());
        assertSame("Returned accessor must be the one supplied by the cache",
                composeAccessor, opt.get());
    }

    @Test
    public void testGetCompose_whenAbsent_returnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // compose is not set (null)

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        assertFalse("Compose should be absent when ValueSet has no compose", accessor.getCompose().isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity test – ensure the accessor correctly delegates to
     *  the cache only for the compose component.
     * --------------------------------------------------------------------- */

    @Test
    public void testGetCompose_usesCacheOnlyWhenComposeExists() {
        ValueSet vs = new ValueSet();

        // 1. No compose – cache should never be consulted.
        StubAccessorCache cacheNeverCalled = new StubAccessorCache() {
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                fail("Cache should not be called when compose is absent");
                return null; // unreachable
            }
        };
        ValueSetAccessorR4 accessorNoCompose = createAccessor(vs, cacheNeverCalled);
        assertFalse(accessorNoCompose.getCompose().isPresent());

        // 2. Compose present – cache must be called and return the registered accessor.
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);
        StubAccessorCache cache = new StubAccessorCache();
        StubComposeAccessor stub = new StubComposeAccessor();
        cache.register(compose, stub);

        ValueSetAccessorR4 accessorWithCompose = createAccessor(vs, cache);
        Optional<IValueSetComposeComponentAccessor> result = accessorWithCompose.getCompose();
        assertTrue(result.isPresent());
        assertSame(stub, result.get());
    }
}
