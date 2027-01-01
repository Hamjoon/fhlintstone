package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.AccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.InvalidTypeException;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Comprehensive JUnit‑4 test suite for {@link AccessorCache}.
 *
 * <p>The test creates a concrete subclass of {@link AccessorCache}
 * that supplies a simple {@link CacheLoader}.  The loader returns a
 * {@link DummyAccessor} for any key except the special key
 * {@code "bad"} which triggers a runtime exception, allowing us to
 * verify the exception‑handling paths in {@code AccessorCache}.
 *
 * <p>All public methods of {@code AccessorCache} are exercised:
 * <ul>
 *   <li>{@code getAccessor(Object)}</li>
 *   <li>{@code getAccessor(Object, Class<T>)}</li>
 * </ul>
 *
 * <p>Edge‑cases covered include:
 * <ul>
 *   <li>Null model objects (expected {@code NullPointerException})</li>
 *   <li>Unsupported model object types (expected {@code UnsupportedTypeException})</li>
 *   <li>Invalid accessor type casts (expected {@code InvalidTypeException})</li>
 *   <li>Cache memoisation – the same accessor instance is returned for the same key</li>
 * </ul>
 */
public class AccessorCacheTest {

    /** Simple {@link IAccessor} implementation used in tests. */
    private static class DummyAccessor implements IAccessor {
        // No behaviour required for the tests
    }

    /** Another {@link IAccessor} used to test invalid‑type handling. */
    private static class OtherAccessor implements IAccessor {
        // No behaviour required for the tests
    }

    /**
     * Concrete test implementation of {@link AccessorCache}.
     *
     * <p>The {@code provideCacheLoader()} method returns a loader that:
     * <ul>
     *   <li>Returns a new {@link DummyAccessor} for any key other than {@code "bad"}</li>
     *   <li>Throws a {@link RuntimeException} for the key {@code "bad"} to simulate
     *       a failure that should be wrapped as {@link UnsupportedTypeException}</li>
     * </ul>
     */
    private static class TestAccessorCache extends AccessorCache {
        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return new CacheLoader<Object, IAccessor>() {
                @Override
                public IAccessor load(Object key) {
                    if ("bad".equals(key)) {
                        throw new RuntimeException("Simulated loader failure");
                    }
                    return new DummyAccessor();
                }
            };
        }
    }

    /** Helper to obtain a fresh cache instance for each test. */
    private AccessorCache newCache() {
        return new TestAccessorCache();
    }

    // -----------------------------------------------------------------------
    //  Normal usage tests
    // -----------------------------------------------------------------------

    @Test
    public void getAccessor_returnsAccessorInstance() {
        AccessorCache cache = newCache();
        Object model = "someModel";

        IAccessor accessor = cache.getAccessor(model);

        assertNotNull("Accessor should not be null", accessor);
        assertThat(accessor, instanceOf(DummyAccessor.class));
    }

    @Test
    public void getAccessor_withTypedClass_returnsCorrectType() {
        AccessorCache cache = newCache();
        Object model = "typedModel";

        DummyAccessor accessor = cache.getAccessor(model, DummyAccessor.class);

        assertNotNull("Typed accessor should not be null", accessor);
        assertThat(accessor, instanceOf(DummyAccessor.class));
    }

    @Test
    public void getAccessor_sameKey_returnsSameInstance() {
        AccessorCache cache = newCache();
        Object model = "reusedKey";

        IAccessor first = cache.getAccessor(model);
        IAccessor second = cache.getAccessor(model);

        assertSame("Cache should return the same instance for the same key", first, second);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = UnsupportedTypeException.class)
    public void getAccessor_unsupportedModel_throwsUnsupportedTypeException() {
        AccessorCache cache = newCache();
        Object badModel = "bad";

        // The loader throws RuntimeException which AccessorCache wraps.
        cache.getAccessor(badModel);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void getAccessor_typed_unsupportedModel_throwsUnsupportedTypeException() {
        AccessorCache cache = newCache();
        Object badModel = "bad";

        cache.getAccessor(badModel, DummyAccessor.class);
    }

    @Test(expected = InvalidTypeException.class)
    public void getAccessor_typed_invalidAccessorType_throwsInvalidTypeException() {
        AccessorCache cache = newCache();
        Object model = "validModel";

        // Loader will return a DummyAccessor, which is NOT assignable to OtherAccessor
        cache.getAccessor(model, OtherAccessor.class);
    }

    @Test(expected = NullPointerException.class)
    public void getAccessor_nullKey_throwsNullPointerException() {
        AccessorCache cache = newCache();
        cache.getAccessor(null);
    }

    @Test(expected = NullPointerException.class)
    public void getAccessor_typed_nullKey_throwsNullPointerException() {
        AccessorCache cache = newCache();
        cache.getAccessor(null, DummyAccessor.class);
    }

    @Test(expected = NullPointerException.class)
    public void getAccessor_typed_nullClass_throwsNullPointerException() {
        AccessorCache cache = newCache();
        Object model = "someModel";

        // The method will attempt to invoke Class.isAssignableFrom on a null reference
        cache.getAccessor(model, null);
    }
}
