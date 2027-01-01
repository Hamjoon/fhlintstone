package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import com.google.common.util.concurrent.UncheckedExecutionException;
import org.junit.Test;

import java.util.concurrent.ExecutionException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorCacheTest {

    /** Simple accessor implementation used for the happy‑path tests. */
    static class SimpleAccessor implements IAccessor {
        private final Object model;

        SimpleAccessor(Object model) {
            this.model = model;
        }

        Object getModel() {
            return model;
        }
    }

    /** A different accessor type used to trigger an InvalidTypeException. */
    static class AnotherAccessor implements IAccessor {
    }

    /**
     * Concrete {@link AccessorCache} used in the tests.
     * The cache loader is supplied from the test constructor so each test can decide the behaviour.
     */
    static class TestAccessorCache extends AccessorCache {
        private final CacheLoader<Object, IAccessor> loader;

        TestAccessorCache(CacheLoader<Object, IAccessor> loader) {
            this.loader = loader;
        }

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return loader;
        }
    }

    /** -----------------------------------------------------------------
     *  LIST OF PUBLIC METHODS (signatures) extracted from AccessorCache
     *  -----------------------------------------------------------------
     *  IAccessor getAccessor(Object modelObject)
     *  <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType)
     *  -----------------------------------------------------------------
     */

    /** --------------------------------------------------------------
     *  BASIC HAPPY‑PATH TESTS
     *  -------------------------------------------------------------- */

    @Test
    public void testGetAccessorReturnsAccessor() throws Exception {
        Object model = new Object();
        CacheLoader<Object, IAccessor> loader = CacheLoader.from(key -> new SimpleAccessor(key));
        AccessorCache cache = new TestAccessorCache(loader);

        IAccessor accessor = cache.getAccessor(model);
        assertNotNull("Accessor must not be null", accessor);
        assertTrue("Returned accessor must be instance of SimpleAccessor",
                accessor instanceof SimpleAccessor);
        assertSame("Cache should return the same instance for the same key",
                accessor, cache.getAccessor(model));
        assertEquals("Accessor should hold the original model object",
                model, ((SimpleAccessor) accessor).getModel());
    }

    @Test
    public void testGetAccessorWithCorrectTypeReturnsCastedAccessor() throws Exception {
        Object model = "testString";
        CacheLoader<Object, IAccessor> loader = CacheLoader.from(key -> new SimpleAccessor(key));
        AccessorCache cache = new TestAccessorCache(loader);

        SimpleAccessor accessor = cache.getAccessor(model, SimpleAccessor.class);
        assertNotNull(accessor);
        assertEquals("testString", accessor.getModel());
    }

    /** --------------------------------------------------------------
     *  EDGE CASE / EXCEPTION TESTS
     *  -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetAccessorWithNullModelThrowsNPE() throws Exception {
        CacheLoader<Object, IAccessor> loader = CacheLoader.from(key -> new SimpleAccessor(key));
        AccessorCache cache = new TestAccessorCache(loader);
        cache.getAccessor(null); // Guava LoadingCache does not accept null keys → NPE
    }

    @Test(expected = NullPointerException.class)
    public void testGetAccessorWithNullModelAndTypeThrowsNPE() throws Exception {
        CacheLoader<Object, IAccessor> loader = CacheLoader.from(key -> new SimpleAccessor(key));
        AccessorCache cache = new TestAccessorCache(loader);
        cache.getAccessor(null, SimpleAccessor.class);
    }

    @Test
    public void testGetAccessorWhenLoaderThrowsCheckedExceptionResultsInUnsupportedTypeException() {
        Object badKey = "bad";
        CacheLoader<Object, IAccessor> loader = new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(Object key) throws Exception {
                if (badKey.equals(key)) {
                    throw new IllegalArgumentException("unsupported type");
                }
                return new SimpleAccessor(key);
            }
        };
        AccessorCache cache = new TestAccessorCache(loader);

        try {
            cache.getAccessor(badKey);
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (UnsupportedTypeException e) {
            assertThat(e.getMessage(), containsString("unsupported type"));
            assertThat(e.getMessage(), containsString(badKey.toString()));
        }
    }

    @Test
    public void testGetAccessorWhenLoaderThrowsUncheckedExceptionResultsInUnsupportedTypeException() {
        Object badKey = "badUnchecked";
        CacheLoader<Object, IAccessor> loader = new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(Object key) {
                if (badKey.equals(key)) {
                    throw new IllegalStateException("unchecked problem");
                }
                return new SimpleAccessor(key);
            }
        };
        AccessorCache cache = new TestAccessorCache(loader);

        try {
            cache.getAccessor(badKey);
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (UnsupportedTypeException e) {
            assertThat(e.getMessage(), containsString("unchecked problem"));
            assertThat(e.getMessage(), containsString(badKey.toString()));
        }
    }

    @Test
    public void testGetAccessorWithMismatchedTypeThrowsInvalidTypeException() {
        Object model = new Object();
        CacheLoader<Object, IAccessor> loader = CacheLoader.from(key -> new SimpleAccessor(key));
        AccessorCache cache = new TestAccessorCache(loader);

        try {
            cache.getAccessor(model, AnotherAccessor.class);
            fail("Expected InvalidTypeException to be thrown");
        } catch (InvalidTypeException e) {
            assertSame("The offending model object must be preserved", model, e.getModelObject());
            assertEquals("The requested accessor type must be stored",
                    AnotherAccessor.class, e.getRequestedType());
        }
    }

    /** --------------------------------------------------------------
     *  ADDITIONAL BEHAVIOUR VERIFICATION
     *  -------------------------------------------------------------- */

    @Test
    public void testCacheIsMemoizedAndReturnsSameInstanceAcrossCalls() throws Exception {
        Object model = new Object();
        CacheLoader<Object, IAccessor> loader = CacheLoader.from(key -> new SimpleAccessor(key));
        AccessorCache cache = new TestAccessorCache(loader);

        IAccessor first = cache.getAccessor(model);
        IAccessor second = cache.getAccessor(model);
        assertSame("Memoized cache must return the identical accessor instance", first, second);
    }
}
