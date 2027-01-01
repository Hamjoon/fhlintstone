package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ValueSetAccessorR4B}.
 *
 * The tests create real {@link ValueSet} instances and a simple
 * {@link IAccessorCache} implementation that returns a deterministic
 * {@link IValueSetComposeComponentAccessor} when requested.
 *
 * No external mocking frameworks are used – only concrete classes that
 * are part of the public API are instantiated.
 */
public class ValueSetAccessorR4BTest {

    /** Simple {@link IValueSetComposeComponentAccessor} implementation used by the dummy cache. */
    private static class SimpleComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of();
        }
    }

    /**
     * Minimal {@link IAccessorCache} that returns a {@link SimpleComposeAccessor}
     * for {@link ValueSet.ValueSetComposeComponent} objects and records the
     * arguments it receives (so the test can assert that the cache is called
     * with the expected values).
     */
    private static class DummyAccessorCache implements IAccessorCache {
        Object lastModelObject;
        Class<?> lastRequestedType;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in these tests.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastModelObject = modelObject;
            this.lastRequestedType = accessorType;
            if (accessorType.isAssignableFrom(SimpleComposeAccessor.class)) {
                return (T) new SimpleComposeAccessor();
            }
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    /*                     getName() tests                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetName_present() {
        ValueSet vs = new ValueSet();
        vs.setName("TestName");

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<String> result = accessor.getName();
        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void testGetName_absent() {
        ValueSet vs = new ValueSet(); // no name set

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<String> result = accessor.getName();
        assertFalse("Name should be absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*                     getUrl() tests                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetUrl_present() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/fhir/ValueSet/Test");

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<String> result = accessor.getUrl();
        assertTrue("URL should be present", result.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/Test", result.get());
    }

    @Test
    public void testGetUrl_absent() {
        ValueSet vs = new ValueSet(); // no URL set

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<String> result = accessor.getUrl();
        assertFalse("URL should be absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*                     getDescription() tests                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetDescription_present() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A test ValueSet description.");

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<String> result = accessor.getDescription();
        assertTrue("Description should be present", result.isPresent());
        assertEquals("A test ValueSet description.", result.get());
    }

    @Test
    public void testGetDescription_absent() {
        ValueSet vs = new ValueSet(); // no description set

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<String> result = accessor.getDescription();
        assertFalse("Description should be absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*                     getCompose() tests                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCompose_present() {
        // Build a ValueSet with a compose component.
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertTrue("Compose should be present", result.isPresent());

        // Verify that the accessor returned is the one produced by our cache.
        assertTrue("Returned accessor must be instance of SimpleComposeAccessor",
                result.get() instanceof SimpleComposeAccessor);

        // Verify that the cache was called with the exact compose object and the correct accessor type.
        assertSame("Cache should receive the same compose instance",
                compose, cache.lastModelObject);
        assertEquals("Cache should be asked for IValueSetComposeComponentAccessor",
                IValueSetComposeComponentAccessor.class, cache.lastRequestedType);
    }

    @Test
    public void testGetCompose_absent() {
        ValueSet vs = new ValueSet(); // no compose set

        DummyAccessorCache cache = new DummyAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertFalse("Compose should be absent", result.isPresent());

        // When compose is absent the cache must not be invoked.
        assertNull("Cache should not have been called", cache.lastModelObject);
        assertNull("Cache should not have been called", cache.lastRequestedType);
    }
}
