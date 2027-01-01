package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import org.junit.Test;

import static org.junit.Assert.*;

public class AccessorCacheTest {

    /**
     * Simple {@link IAccessor} implementation that records the model object it was created for.
     */
    public static class TestAccessor implements IAccessor {
        private final Object modelObject;

        public TestAccessor(Object modelObject) {
            this.modelObject = modelObject;
        }

        public Object getModelObject() {
            return modelObject;
        }
    }

    /**
     * Another {@link IAccessor} implementation used to test type‑mismatch handling.
     */
    public static class AnotherAccessor implements IAccessor {
        // empty – only the type matters for the test
    }

    /**
     * Concrete implementation of the abstract {@link AccessorCache}.
     * The loader creates a {@link TestAccessor} for any key except the literal string "bad",
     * for which it deliberately throws an exception to trigger the error‑handling paths.
     */
    private static class TestAccessorCache extends AccessorCache {
        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return new CacheLoader<Object, IAccessor>() {
                @Override
                public IAccessor load(Object key) throws Exception {
                    if ("bad".equals(key)) {
                        // Simulate a failure that should be wrapped as UnsupportedTypeException
                        throw new IllegalArgumentException("unsupported key");
                    }
                    // Normal case – return a new TestAccessor
                    return new TestAccessor(key);
                }
            };
        }
    }

    /** Helper to create a fresh cache for each test method. */
    private AccessorCache newCache() {
        return new TestAccessorCache();
    }

    @Test
    public void getAccessor_returnsAccessorForSupportedObject() {
        AccessorCache cache = newCache();
        Object model = "foo";

        IAccessor accessor = cache.getAccessor(model);
        assertNotNull("Accessor must not be null", accessor);
        assertTrue("Returned accessor should be a TestAccessor", accessor instanceof TestAccessor);
        assertEquals("Accessor should hold the original model object",
                model, ((TestAccessor) accessor).getModelObject());
    }

    @Test
    public void getAccessor_cachesResultReturningSameInstance() {
        AccessorCache cache = newCache();
        Object model = "foo";

        IAccessor first = cache.getAccessor(model);
        IAccessor second = cache.getAccessor(model);

        assertSame("Subsequent calls for the same key must return the cached instance",
                first, second);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void getAccessor_unsupportedObject_throwsUnsupportedTypeException() {
        AccessorCache cache = newCache();
        // The loader is programmed to fail for the literal "bad"
        cache.getAccessor("bad");
    }

    @Test
    public void getAccessor_withCorrectType_returnsTypedAccessor() {
        AccessorCache cache = newCache();
        Object model = "foo";

        TestAccessor accessor = cache.getAccessor(model, TestAccessor.class);
        assertNotNull("Typed accessor must not be null", accessor);
        assertEquals("Typed accessor should reference the same model object",
                model, accessor.getModelObject());
    }

    @Test(expected = InvalidTypeException.class)
    public void getAccessor_withMismatchedType_throwsInvalidTypeException() {
        AccessorCache cache = newCache();
        // The cache will create a TestAccessor, but we request AnotherAccessor
        cache.getAccessor("foo", AnotherAccessor.class);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void getAccessor_withCorrectTypeButUnsupportedObject_throwsUnsupportedTypeException() {
        AccessorCache cache = newCache();
        // Even though we request a specific type, the underlying load fails first
        cache.getAccessor("bad", TestAccessor.class);
    }
}
