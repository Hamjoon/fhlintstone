package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.AccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class AccessorCacheTest {

    /** Simple {@link IAccessor} implementation used by the test cache loader. */
    static final class DummyAccessor implements IAccessor {
        private final Object key;

        DummyAccessor(Object key) {
            this.key = key;
        }

        Object getKey() {
            return key;
        }
    }

    /** Another {@link IAccessor} implementation – used to provoke an {@link InvalidTypeException}. */
    static final class AnotherAccessor implements IAccessor {
        // no behaviour needed
    }

    /**
     * Concrete {@link AccessorCache} used for the tests.
     *
     * <p>The {@link #provideCacheLoader()} implementation creates a {@link DummyAccessor}
     * for every key except the literal string {@code "bad"} where it deliberately throws
     * an unchecked exception.  This allows us to verify the error‑handling paths
     * inside {@link AccessorCache#getAccessor(Object)} and {@link AccessorCache#getAccessor(Object, Class)}.
     */
    static final class TestAccessorCache extends AccessorCache {
        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return new CacheLoader<Object, IAccessor>() {
                @Override
                public IAccessor load(Object key) {
                    if ("bad".equals(key)) {
                        // Simulate a failure in the loader – this will be wrapped by Guava
                        // into an UncheckedExecutionException.
                        throw new IllegalArgumentException("unsupported key");
                    }
                    return new DummyAccessor(key);
                }
            };
        }
    }

    /** Verify that the same model object yields the same cached accessor instance. */
    @Test
    public void testGetAccessorCachesSameInstance() {
        IAccessorCache cache = new TestAccessorCache();

        Object model = "sameKey";
        IAccessor first = cache.getAccessor(model);
        IAccessor second = cache.getAccessor(model);

        assertSame("Accessor should be cached and identical for the same key", first, second);
        assertTrue(first instanceof DummyAccessor);
        assertEquals(model, ((DummyAccessor) first).getKey());
    }

    /** Different keys must result in different accessor instances. */
    @Test
    public void testGetAccessorDifferentKeysDifferentInstances() {
        IAccessorCache cache = new TestAccessorCache();

        IAccessor a1 = cache.getAccessor("key1");
        IAccessor a2 = cache.getAccessor("key2");

        assertNotSame("Different keys must not share the same accessor instance", a1, a2);
        assertEquals("key1", ((DummyAccessor) a1).getKey());
        assertEquals("key2", ((DummyAccessor) a2).getKey());
    }

    /** {@code getAccessor(Object, Class)} should return the accessor cast to the requested type
     * when the runtime type is assignable. */
    @Test
    public void testGetAccessorWithCorrectType() {
        TestAccessorCache cache = new TestAccessorCache();

        DummyAccessor accessor = cache.getAccessor("typedKey", DummyAccessor.class);
        assertNotNull("Accessor should not be null", accessor);
        assertEquals("typedKey", accessor.getKey());
    }

    /** {@code getAccessor(Object, Class)} must throw {@link InvalidTypeException}
     * when the cached accessor is not assignable to the requested type. */
    @Test(expected = InvalidTypeException.class)
    public void testGetAccessorWithIncorrectTypeThrowsInvalidTypeException() {
        TestAccessorCache cache = new TestAccessorCache();

        // The loader creates a DummyAccessor, which is NOT assignable to AnotherAccessor.
        cache.getAccessor("someKey", AnotherAccessor.class);
    }

    /** When the underlying {@link CacheLoader} throws an unchecked exception,
     * {@link AccessorCache} must translate it to {@link UnsupportedTypeException}. */
    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessorUnsupportedTypeExceptionFromLoader() {
        TestAccessorCache cache = new TestAccessorCache();

        // The loader is designed to fail for the literal key "bad".
        cache.getAccessor("bad");
    }

    /** The same exception handling applies to the typed variant of {@code getAccessor}. */
    @Test(expected = UnsupportedTypeException.class)
    public void testGetTypedAccessorUnsupportedTypeExceptionFromLoader() {
        TestAccessorCache cache = new TestAccessorCache();

        cache.getAccessor("bad", DummyAccessor.class);
    }

    /** The cache must handle {@code null} as a legitimate key (the test loader returns a DummyAccessor). */
    @Test
    public void testGetAccessorWithNullKey() {
        TestAccessorCache cache = new TestAccessorCache();

        IAccessor accessor = cache.getAccessor(null);
        assertNotNull("Accessor for null key should not be null", accessor);
        assertTrue(accessor instanceof DummyAccessor);
        assertNull(((DummyAccessor) accessor).getKey());
    }
}
