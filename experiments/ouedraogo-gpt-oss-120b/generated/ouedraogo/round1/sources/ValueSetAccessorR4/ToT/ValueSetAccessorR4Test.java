package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;

import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ValueSetAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical (field present) and edge (field absent) scenarios for {@code getName()}, {@code getUrl()}, {@code getDescription()}.</li>
 *   <li>Correct handling of the {@code compose} component, including interaction with {@link IAccessorCache}.</li>
 *   <li>Verification that the accessor never returns {@code null} and respects the contract of {@link Optional}.</li>
 * </ul>
 *
 * No external mocking framework is used – a tiny in‑test implementation of {@link IAccessorCache}
 * supplies the required accessor objects.
 */
public class ValueSetAccessorR4Test {

    /** Simple {@link IAccessorCache} implementation that returns pre‑registered accessors. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> registry = new HashMap<>();

        /** Register an accessor for a specific model object. */
        void register(Object modelObject, IAccessor accessor) {
            registry.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return registry.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = registry.get(modelObject);
            if (accessor == null) {
                return null;
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException("Registered accessor is not of type " + accessorType);
            }
            return (T) accessor;
        }
    }

    /** Minimal stub for {@link IValueSetComposeComponentAccessor}. */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {
        private final ImmutableList<IConceptSetComponentAccessor> include;
        private final ImmutableList<IConceptSetComponentAccessor> exclude;

        DummyComposeAccessor() {
            this.include = ImmutableList.of();
            this.exclude = ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return include;
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return exclude;
        }

        // The remaining methods are inherited from IBackboneElementAccessor / IAccessor.
        // They are not required for the current test suite, so we leave them unimplemented.
    }

    /** Helper to create a {@link ValueSetAccessorR4} with a fresh cache. */
    private ValueSetAccessorR4 createAccessor(ValueSet valueSet, SimpleAccessorCache cache) {
        // The super‑classes only need the cache; the actual model object is the ValueSet itself.
        return new ValueSetAccessorR4(cache, valueSet);
    }

    /* -----------------------------------------------------------------------
     *  getName() tests
     * ----------------------------------------------------------------------- */

    @Test
    public void getName_ReturnsOptionalWithName_WhenNameIsSet() {
        ValueSet vs = new ValueSet();
        vs.setName("TestValueSet");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> result = accessor.getName();
        assertTrue("Expected name to be present", result.isPresent());
        assertEquals("TestValueSet", result.get());
    }

    @Test
    public void getName_ReturnsEmptyOptional_WhenNameIsNotSet() {
        ValueSet vs = new ValueSet(); // name left unset

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> result = accessor.getName();
        assertFalse("Expected name to be absent", result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  getUrl() tests
     * ----------------------------------------------------------------------- */

    @Test
    public void getUrl_ReturnsOptionalWithUrl_WhenUrlIsSet() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/ValueSet/Test");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> result = accessor.getUrl();
        assertTrue(result.isPresent());
        assertEquals("http://example.org/ValueSet/Test", result.get());
    }

    @Test
    public void getUrl_ReturnsEmptyOptional_WhenUrlIsNotSet() {
        ValueSet vs = new ValueSet(); // url left unset

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> result = accessor.getUrl();
        assertFalse(result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  getDescription() tests
     * ----------------------------------------------------------------------- */

    @Test
    public void getDescription_ReturnsOptionalWithDescription_WhenDescriptionIsSet() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A sample description for testing.");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> result = accessor.getDescription();
        assertTrue(result.isPresent());
        assertEquals("A sample description for testing.", result.get());
    }

    @Test
    public void getDescription_ReturnsEmptyOptional_WhenDescriptionIsNotSet() {
        ValueSet vs = new ValueSet(); // description left unset

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<String> result = accessor.getDescription();
        assertFalse(result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  getCompose() tests
     * ----------------------------------------------------------------------- */

    @Test
    public void getCompose_ReturnsAccessorFromCache_WhenComposeIsPresent() {
        // Build a ValueSet that contains a compose component
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = new ValueSetComposeComponent();
        // (no include/exclude needed for this test)
        vs.setCompose(compose);

        // Prepare a cache that will return a DummyComposeAccessor for the compose object
        SimpleAccessorCache cache = new SimpleAccessorCache();
        DummyComposeAccessor dummyAccessor = new DummyComposeAccessor();
        cache.register(compose, dummyAccessor);

        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertTrue("Expected compose accessor to be present", result.isPresent());
        assertSame("Cache should have returned the registered accessor", dummyAccessor, result.get());
    }

    @Test
    public void getCompose_ReturnsEmptyOptional_WhenComposeIsAbsent() {
        ValueSet vs = new ValueSet(); // compose not set

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertFalse("Expected compose accessor to be absent", result.isPresent());
    }

    @Test
    public void getCompose_ThrowsWhenCacheReturnsWrongType() {
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = new ValueSetComposeComponent();
        vs.setCompose(compose);

        // Register an accessor of an unrelated type (here we reuse DummyComposeAccessor but
        // pretend the accessor type requested is different). To simulate the error we
        // register a plain Accessor instance.
        SimpleAccessorCache cache = new SimpleAccessorCache();
        cache.register(compose, new Accessor(cache) {});

        ValueSetAccessorR4 accessor = createAccessor(vs, cache);

        try {
            accessor.getCompose();
            fail("Expected IllegalArgumentException due to type mismatch in cache");
        } catch (IllegalArgumentException expected) {
            // success – the accessor propagates the cache's type‑check failure
        }
    }
}
