package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.CacheBuilder;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.util.concurrent.UncheckedExecutionException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ExecutionException;

/**
 * JUnit‑4 test suite for {@link AccessorCache}.
 *
 * <p>Only public APIs that appear in the supplied source code or in the
 * listed dependency signatures are used.  No mocking frameworks are employed;
 * concrete test‑only implementations are provided for the abstract parts.</p>
 */
public class AccessorCacheTest {

    /* --------------------------------------------------------------------- *
     *  Simple domain objects used as cache keys                               *
     * --------------------------------------------------------------------- */
    static final class ModelA { /* empty marker class */ }
    static final class ModelB { /* empty marker class */ }

    /* --------------------------------------------------------------------- *
     *  Simple accessor implementations                                         *
     * --------------------------------------------------------------------- */
    static final class AccessorA implements IAccessor {
        final ModelA model;
        AccessorA(ModelA model) { this.model = model; }
    }

    static final class AccessorB implements IAccessor {
        final ModelB model;
        AccessorB(ModelB model) { this.model = model; }
    }

    /* --------------------------------------------------------------------- *
     *  Concrete AccessorCache used for the tests                               *
     * --------------------------------------------------------------------- */
    static final class TestAccessorCache extends AccessorCache {

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return new CacheLoader<Object, IAccessor>() {
                @Override
                public IAccessor load(Object key) throws Exception {
                    if (key instanceof ModelA) {
                        return new AccessorA((ModelA) key);
                    }
                    if (key instanceof ModelB) {
                        return new AccessorB((ModelB) key);
                    }
                    // Simulate the behaviour of the real implementation when the type is unknown.
                    throw new UnsupportedOperationException("Unsupported model type: " + key);
                }
            };
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to create a fresh cache for every test method                     *
     * --------------------------------------------------------------------- */
    private TestAccessorCache newCache() {
        return new TestAccessorCache();
    }

    /* --------------------------------------------------------------------- *
     *  1. getAccessor(Object) – happy path                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void getAccessor_returnsCorrectAccessor_forKnownModel() {
        TestAccessorCache cache = newCache();
        ModelA a = new ModelA();

        IAccessor accessor = cache.getAccessor(a);
        assertNotNull("Accessor must not be null", accessor);
        assertTrue("Accessor must be of type AccessorA", accessor instanceof AccessorA);
        assertSame("Returned accessor should be cached (same instance)", accessor,
                cache.getAccessor(a));
    }

    /* --------------------------------------------------------------------- *
     *  2. getAccessor(Object) – unknown model type                               *
     * --------------------------------------------------------------------- */
    @Test
    public void getAccessor_throwsUnsupportedTypeException_forUnknownModel() {
        TestAccessorCache cache = newCache();
        Object unknown = new Object();

        try {
            cache.getAccessor(unknown);
            fail("Expected an exception for an unsupported model type");
        } catch (RuntimeException e) {
            // The actual class is UnsupportedTypeException (not part of the stubbed API),
            // but we can verify that the exception originates from the cache implementation.
            assertThat(e.getClass().getSimpleName(), anyOf(equalTo("UnsupportedTypeException"),
                    equalTo("UnsupportedOperationException")));
        }
    }

    /* --------------------------------------------------------------------- *
     *  3. getAccessor(Object, Class) – correct type match                       *
     * --------------------------------------------------------------------- */
    @Test
    public void getAccessor_withType_returnsTypedAccessor_whenAssignable() {
        TestAccessorCache cache = newCache();
        ModelA a = new ModelA();

        AccessorA accessor = cache.getAccessor(a, AccessorA.class);
        assertNotNull(accessor);
        assertSame("Returned accessor must be cached", accessor,
                cache.getAccessor(a, AccessorA.class));
    }

    /* --------------------------------------------------------------------- *
     *  4. getAccessor(Object, Class) – type mismatch                              *
     * --------------------------------------------------------------------- */
    @Test
    public void getAccessor_withType_throwsInvalidTypeException_whenNotAssignable() {
        TestAccessorCache cache = newCache();
        ModelA a = new ModelA();

        try {
            cache.getAccessor(a, AccessorB.class); // AccessorB is not assignable from AccessorA
            fail("Expected InvalidTypeException due to type mismatch");
        } catch (InvalidTypeException e) {
            assertThat(e.getMessage(), containsString("ModelA"));
            assertThat(e.getMessage(), containsString(AccessorB.class.getSimpleName()));
        }
    }

    /* --------------------------------------------------------------------- *
     *  5. getAccessor(Object) – null key                                         *
     * --------------------------------------------------------------------- */
    @Test
    public void getAccessor_withNullKey_throwsException() {
        TestAccessorCache cache = newCache();

        try {
            cache.getAccessor(null);
            fail("Expected an exception when the key is null");
        } catch (RuntimeException e) {
            // The concrete CacheLoader we supplied will receive null and throw
            // a NullPointerException or UnsupportedOperationException.
            assertThat(e.getClass().getSimpleName(),
                    anyOf(equalTo("NullPointerException"), equalTo("UnsupportedOperationException")));
        }
    }

    /* --------------------------------------------------------------------- *
     *  6. Cache memoisation – ensure the same instance is returned for the same
     *     key while it is strongly reachable.                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void cache_isMemoized_forSameKey() {
        TestAccessorCache cache = newCache();
        ModelB b = new ModelB();

        IAccessor first = cache.getAccessor(b);
        IAccessor second = cache.getAccessor(b);
        assertSame("Cache must return the same accessor instance for the same key", first, second);
    }

}
