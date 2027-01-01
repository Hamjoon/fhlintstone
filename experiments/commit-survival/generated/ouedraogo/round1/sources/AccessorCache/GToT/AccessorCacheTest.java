package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AccessorCache}.
 *
 * <p>{@code AccessorCache} is abstract, therefore the test provides the smallest possible concrete
 * subclass ({@link TestableAccessorCache}) that supplies a real Guava {@code CacheLoader}. No part
 * of the library is mocked: every collaborator is a real object built through its constructor.</p>
 */
public class AccessorCacheTest {

    /* ------------------------------------------------------------------ */
    /* Fixtures                                                            */
    /* ------------------------------------------------------------------ */

    /** Minimal accessor implementation representing a "supported" model object type. */
    private static class SimpleAccessor implements IAccessor {
    }

    /** Derives from {@link SimpleAccessor}; used to verify assignability (not exact match). */
    private static class DerivedAccessor extends SimpleAccessor {
    }

    /** Completely unrelated accessor type; used for the invalid-type scenario. */
    private static class OtherAccessor implements IAccessor {
    }

    /** Creates fresh accessor instances for the test loaders. */
    private interface AccessorFactory {
        IAccessor create();
    }

    /** Smallest concrete subclass of the class under test, with call counters. */
    private static final class TestableAccessorCache extends AccessorCache {

        private final AtomicInteger loaderCreations = new AtomicInteger();
        private final AtomicInteger loadCalls;
        private final CacheLoader<Object, IAccessor> loader;

        private TestableAccessorCache(final CacheLoader<Object, IAccessor> loader,
                                      final AtomicInteger loadCalls) {
            this.loader = loader;
            this.loadCalls = loadCalls;
        }

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            loaderCreations.incrementAndGet();
            return loader;
        }

        int loaderCreations() {
            return loaderCreations.get();
        }

        int loadCalls() {
            return loadCalls.get();
        }
    }

    /* ------------------------------------------------------------------ */
    /* Factory helpers                                                     */
    /* ------------------------------------------------------------------ */

    private static TestableAccessorCache cacheFrom(final AccessorFactory factory) {
        final AtomicInteger loadCalls = new AtomicInteger();
        final CacheLoader<Object, IAccessor> loader = new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) throws Exception {
                loadCalls.incrementAndGet();
                return factory.create();
            }
        };
        return new TestableAccessorCache(loader, loadCalls);
    }

    private static TestableAccessorCache cacheFailingWith(final Exception failure) {
        final AtomicInteger loadCalls = new AtomicInteger();
        final CacheLoader<Object, IAccessor> loader = new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) throws Exception {
                loadCalls.incrementAndGet();
                throw failure;
            }
        };
        return new TestableAccessorCache(loader, loadCalls);
    }

    /** Fails on the very first load, succeeds afterwards (transient failure). */
    private static TestableAccessorCache cacheFailingFirstLoad() {
        final AtomicInteger loadCalls = new AtomicInteger();
        final CacheLoader<Object, IAccessor> loader = new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) throws Exception {
                if (loadCalls.incrementAndGet() == 1) {
                    throw new IllegalStateException("transient loader failure");
                }
                return new SimpleAccessor();
            }
        };
        return new TestableAccessorCache(loader, loadCalls);
    }

    /* ------------------------------------------------------------------ */
    /* IAccessor getAccessor(Object modelObject)                           */
    /* ------------------------------------------------------------------ */

    @Test
    public void getAccessorReturnsAccessorProvidedByTheCacheLoader() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        final IAccessor accessor = cache.getAccessor(modelObject);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(SimpleAccessor.class));
        assertEquals(1, cache.loadCalls());
    }

    @Test
    public void getAccessorReturnsSameAccessorForRepeatedLookups() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        final IAccessor first = cache.getAccessor(modelObject);
        final IAccessor second = cache.getAccessor(modelObject);

        assertSame(first, second);
        assertEquals(1, cache.loadCalls());
    }

    @Test
    public void cacheLoaderIsProvidedOnlyOnce() {
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        cache.getAccessor(new Object());
        cache.getAccessor(new Object());
        cache.getAccessor(new Object());

        // Suppliers.memoize(...) guarantees a single CacheLoader construction ...
        assertEquals(1, cache.loaderCreations());
        // ... while every distinct key is still loaded individually.
        assertEquals(3, cache.loadCalls());
    }

    @Test
    public void getAccessorReturnsDistinctAccessorsForDistinctModelObjects() {
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        final IAccessor first = cache.getAccessor(new Object());
        final IAccessor second = cache.getAccessor(new Object());

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
        assertEquals(2, cache.loadCalls());
    }

    @Test
    public void accessorCacheCanAlsoBeUsedThroughItsInterface() {
        final IAccessorCache cache = cacheFrom(SimpleAccessor::new);
        final Object modelObject = new Object();

        final IAccessor untyped = cache.getAccessor(modelObject);
        final SimpleAccessor typed = cache.getAccessor(modelObject, SimpleAccessor.class);

        assertSame(untyped, typed);
    }

    /* ------------------------------------------------------------------ */
    /* <T extends IAccessor> T getAccessor(Object, Class<T>)               */
    /* ------------------------------------------------------------------ */

    @Test
    public void getAccessorWithTypeReturnsTheRequestedAccessor() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        final SimpleAccessor accessor = cache.getAccessor(modelObject, SimpleAccessor.class);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(SimpleAccessor.class));
        assertEquals(1, cache.loadCalls());
    }

    @Test
    public void getAccessorWithTypeAcceptsSuperTypesOfTheProvidedAccessor() {
        final TestableAccessorCache cache = cacheFrom(DerivedAccessor::new);
        final Object modelObject = new Object();

        final IAccessor asInterface = cache.getAccessor(modelObject, IAccessor.class);
        final SimpleAccessor asSuperClass = cache.getAccessor(modelObject, SimpleAccessor.class);

        assertNotNull(asInterface);
        assertSame(asInterface, asSuperClass);
        assertThat(asSuperClass, Matchers.instanceOf(DerivedAccessor.class));
    }

    /* ------------------------------------------------------------------ */
    /* Edge cases                                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void getAccessorUsesReferenceEqualityForKeys() {
        final Object firstKey = new String("same-content");
        final Object secondKey = new String("same-content");
        assertEquals(firstKey, secondKey);
        assertNotSame(firstKey, secondKey);

        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        final IAccessor first = cache.getAccessor(firstKey);
        final IAccessor second = cache.getAccessor(secondKey);

        // weakKeys() => identity semantics, so equal keys are two distinct entries
        assertNotSame(first, second);
        assertEquals(2, cache.loadCalls());

        // the identical key object is still served from the cache
        assertSame(first, cache.getAccessor(firstKey));
        assertEquals(2, cache.loadCalls());
    }

    @Test
    public void eachCacheInstanceHasItsOwnCache() {
        final Object modelObject = new Object();
        final TestableAccessorCache first = cacheFrom(SimpleAccessor::new);
        final TestableAccessorCache second = cacheFrom(OtherAccessor::new);

        final IAccessor fromFirst = first.getAccessor(modelObject);
        final IAccessor fromSecond = second.getAccessor(modelObject);

        assertThat(fromFirst, Matchers.instanceOf(SimpleAccessor.class));
        assertThat(fromSecond, Matchers.instanceOf(OtherAccessor.class));
        assertNotSame(fromFirst, fromSecond);
    }

    @Test
    public void failedLookupIsNotCachedAndIsRetriedOnTheNextCall() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache = cacheFailingFirstLoad();

        try {
            cache.getAccessor(modelObject);
            fail("Expected the transient loader failure to be reported as UnsupportedTypeException");
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }

        final IAccessor retried = cache.getAccessor(modelObject);

        assertNotNull(retried);
        assertThat(retried, Matchers.instanceOf(SimpleAccessor.class));
        assertEquals(2, cache.loadCalls());
    }

    @Test(timeout = 30000)
    public void getAccessorIsSafeForConcurrentAccess() throws Exception {
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);
        final Object modelObject = new Object();
        final int threadCount = 8;

        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<IAccessor>> futures = new ArrayList<Future<IAccessor>>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(new Callable<IAccessor>() {
                    @Override
                    public IAccessor call() throws Exception {
                        startGate.await();
                        return cache.getAccessor(modelObject);
                    }
                }));
            }
            startGate.countDown();

            IAccessor expected = null;
            for (final Future<IAccessor> future : futures) {
                final IAccessor result = future.get(20, TimeUnit.SECONDS);
                assertNotNull(result);
                if (expected == null) {
                    expected = result;
                }
                assertSame(expected, result);
            }
            assertEquals(1, cache.loadCalls());
        } finally {
            pool.shutdownNow();
        }
    }

    /* ------------------------------------------------------------------ */
    /* Exception handling                                                  */
    /* ------------------------------------------------------------------ */

    @Test
    public void getAccessorThrowsUnsupportedTypeExceptionWhenTheLoaderFailsWithACheckedException() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache = cacheFailingWith(new Exception("unsupported model object"));

        try {
            cache.getAccessor(modelObject);
            fail("Expected UnsupportedTypeException");
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorThrowsUnsupportedTypeExceptionWhenTheLoaderFailsWithARuntimeException() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache =
                cacheFailingWith(new IllegalStateException("unsupported model object"));

        try {
            cache.getAccessor(modelObject);
            fail("Expected UnsupportedTypeException");
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorWithTypeThrowsUnsupportedTypeExceptionWhenTheLoaderFails() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache =
                cacheFailingWith(new IllegalArgumentException("unsupported model object"));

        try {
            cache.getAccessor(modelObject, SimpleAccessor.class);
            fail("Expected UnsupportedTypeException");
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorWithTypeThrowsInvalidTypeExceptionForIncompatibleAccessorType() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        try {
            cache.getAccessor(modelObject, OtherAccessor.class);
            fail("Expected InvalidTypeException");
        } catch (final InvalidTypeException expected) {
            assertNotNull(expected);
        }

        // the accessor was created and cached before the type check rejected it
        assertEquals(1, cache.loadCalls());
    }

    @Test
    public void getAccessorRejectsANullModelObject() {
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        try {
            cache.getAccessor(null);
            fail("Expected a NullPointerException for a null model object");
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        }

        // the failure happens inside the cache, the loader is never invoked
        assertEquals(0, cache.loadCalls());
    }

    @Test
    public void getAccessorWithTypeRejectsANullAccessorType() {
        final Object modelObject = new Object();
        final TestableAccessorCache cache = cacheFrom(SimpleAccessor::new);

        try {
            cache.<IAccessor>getAccessor(modelObject, null);
            fail("Expected a NullPointerException for a null accessor type");
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        }

        // lookup succeeded, the NPE originates from the subsequent assignability check
        assertEquals(1, cache.loadCalls());
    }
}
