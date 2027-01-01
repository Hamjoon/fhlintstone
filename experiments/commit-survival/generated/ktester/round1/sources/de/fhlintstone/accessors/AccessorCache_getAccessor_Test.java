package de.fhlintstone.accessors;

import java.io.IOException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.cache.CacheLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.google.common.util.concurrent.UncheckedExecutionException;

@ExtendWith(MockitoExtension.class)
class AccessorCache_getAccessor_Test {

    /**
     * Mock that is handed out by the stubbed cache loader.
     */
    @Mock
    private IAccessor mockAccessor;

    /**
     * A second mock used to prove that distinct keys are loaded separately.
     */
    private IAccessor secondMockAccessor;

    /**
     * Concrete instance of the abstract class under test.
     */
    private AccessorCache accessorCache;

    /**
     * Observable state of the stubbed cache loader.
     */
    private IAccessor accessorToBeReturned;

    private Object lastRequestedKey;

    private int loadCount;

    private boolean failOnLoad;

    private boolean failWithCheckedException;

    /**
     * Number of threads used by the concurrency related tests.
     */
    private static final int THREAD_COUNT = 8;

    /**
     * Index of the model object whose loading is forced to fail in the failure isolation test.
     */
    private static final int FAILING_KEY_INDEX = 3;

    /**
     * Timeout (seconds) for every latch / await based synchronisation point.
     */
    private static final int TIMEOUT_SECONDS = 10;

    /**
     * Message used by the simulated cache initialisation failure.
     */
    private static final String CACHE_INITIALIZATION_FAILURE_MESSAGE = "no accessor registered";

    /**
     * Message of the simulated {@link AssertionError} raised during cache initialisation.
     */
    private static final String BROKEN_CACHE_HOLDER_MESSAGE = "broken cache holder";

    /**
     * Additional, test specific configuration (re-initialised inside the individual tests).
     */
//     private LoaderProviderBehaviour loaderProviderBehaviour;

    private int provideCacheLoaderCallCount;

    private Map<Class<?>, IAccessor> accessorsByKeyClass;

    private Set<Object> failingKeys;

    private Exception loaderFailureToThrow;

    private Runnable onLoadHook;

    /**
     * Atomic counter - required because the concurrency tests perform unsynchronised increments.
     */
    private final AtomicInteger atomicLoadCount = new AtomicInteger();

    /**
     * Plain model object used as a cache key.
     */
    private static class BaseModel {
    }

    /**
     * Supported model type.
     */
    private static class FooModel extends BaseModel {
    }

    /**
     * Supported model type representing a subtype of {@link BaseModel}.
     */
    private static class BarModel extends BaseModel {
    }

    /**
     * Supported model type.
     */
    private static class BazModel extends BaseModel {
    }

    /**
     * Model object with value semantics - two distinct instances still compare equal.
     */
    private static final class ValueModel {

        private final int value;

        private ValueModel(final int value) {
            this.value = value;
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof ValueModel && ((ValueModel) other).value == this.value;
        }

        @Override
        public int hashCode() {
            return Integer.valueOf(value).hashCode();
        }
    }

    /**
     * Minimal concrete implementation of the abstract {@link AccessorCache}.
     * It exposes the configurable stub loader through the protected hook
     * {@code provideCacheLoader()} - no private member of the target class is touched.
     */
    private class TestAccessorCache extends AccessorCache {

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            provideCacheLoaderCallCount++;
            if (loaderProviderBehaviour == LoaderProviderBehaviour.THROW_ILLEGAL_STATE) {
                throw new IllegalStateException(CACHE_INITIALIZATION_FAILURE_MESSAGE);
            }
            if (loaderProviderBehaviour == LoaderProviderBehaviour.THROW_UNCHECKED_EXECUTION) {
                throw new UncheckedExecutionException(new RuntimeException("boom"));
            }
            if (loaderProviderBehaviour == LoaderProviderBehaviour.THROW_ASSERTION_ERROR) {
                throw new AssertionError(BROKEN_CACHE_HOLDER_MESSAGE);
            }
            if (loaderProviderBehaviour == LoaderProviderBehaviour.RETURN_NULL) {
                return null;
            }
            return new StubCacheLoader();
        }

        /**
         * Mirrors the (already implemented) typed convenience overload of the class under test so that
         * this test double is guaranteed to be instantiable, regardless of the concrete declaration.
         */
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            return (T) AccessorCache.this.getAccessor(modelObject);
        }
    }

    /**
     * Fully configurable cache loader used by {@link TestAccessorCache}. It records every invocation and
     * can be instructed to succeed, to fail (checked/unchecked) or to return {@code null}.
     */
    private class StubCacheLoader extends CacheLoader<Object, IAccessor> {

        @Override
        public IAccessor load(final Object key) throws Exception {
            loadCount++;
            atomicLoadCount.incrementAndGet();
            lastRequestedKey = key;
            if (onLoadHook != null) {
                onLoadHook.run();
            }
            if (failOnLoad) {
                if (failWithCheckedException) {
                    throw new IOException("Simulated checked failure while loading an accessor.");
                }
                throw new IllegalStateException("Simulated runtime failure while loading an accessor.");
            }
            if (loaderFailureToThrow != null) {
                throw loaderFailureToThrow;
            }
            if (failingKeys != null && failingKeys.contains(key)) {
                throw new IllegalArgumentException("unsupported type");
            }
            if (accessorsByKeyClass != null) {
                final IAccessor resolved = accessorsByKeyClass.get(key.getClass());
                if (resolved == null) {
                    throw new IllegalArgumentException("No accessor registered for " + key.getClass());
                }
                return resolved;
            }
            return accessorToBeReturned;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        secondMockAccessor = mock(IAccessor.class);
        accessorToBeReturned = mockAccessor;
        lastRequestedKey = null;
        loadCount = 0;
        failOnLoad = false;
        failWithCheckedException = false;
        loaderProviderBehaviour = LoaderProviderBehaviour.NORMAL;
        provideCacheLoaderCallCount = 0;
        accessorsByKeyClass = null;
        failingKeys = null;
        loaderFailureToThrow = null;
        onLoadHook = null;
        atomicLoadCount.set(0);
        // given: a freshly created, independent instance of the class under test
        accessorCache = new TestAccessorCache();
    }

    @AfterEach
    void teardownAfterEach() {
        accessorCache = null;
        accessorToBeReturned = null;
        secondMockAccessor = null;
        lastRequestedKey = null;
        Mockito.framework().clearInlineMocks();
    }

    /**
     * Blocks until the given latch is released - used to hold the cache loader inside a thread.
     */
    private static void awaitLatch(final CountDownLatch latch) {
        try {
            if (!latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out while waiting for a test latch.");
            }
        } catch (final InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interruptedException);
        }
    }

    /**
     * Busy-waits until {@code counter} reached {@code expected} - used to synchronise concurrent tests.
     */
    private static void awaitCounter(final AtomicInteger counter, final int expected) throws InterruptedException {
        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS);
        while (counter.get() < expected && System.nanoTime() < deadline) {
            Thread.sleep(5L);
        }
        assertEquals(expected, counter.get(), "Not all threads reached the point of interest in time.");
    }

    /**
     * Creates the loader failure described by the given name (used by the parameterised test).
     */
    private static Exception createLoaderFailure(final String description) {
        switch(description) {
            case "IllegalArgumentException":
                return new IllegalArgumentException("unsupported type");
            case "IllegalStateException":
                return new IllegalStateException("no accessor registered");
            case "UnsupportedOperationException":
                return new UnsupportedOperationException("cannot build accessor");
            case "IOException":
                return new IOException("cannot build accessor");
            default:
                throw new IllegalArgumentException("Unknown simulated loader failure: " + description);
        }
    }

    @Test
    @DisplayName("getAccessor(Object) returns the accessor provided by the cache loader")
    void testGetAccessorReturnsLoadedAccessor() {
        // given: a supported model object and a loader producing a valid accessor
        final Object modelObject = new FooModel();
        accessorToBeReturned = mockAccessor;
        // when
        final IAccessor result = accessorCache.getAccessor(modelObject);
        // then: the very instance created by the loader is returned (reference identity preserved)
        assertNotNull(result, "The accessor must not be null");
        assertSame(mockAccessor, result, "The accessor delivered by the loader must be returned");
        assertSame(modelObject, lastRequestedKey, "The model object must be used as cache key");
        assertEquals(1, loadCount, "The cache loader must be invoked exactly once");
    }

    @Test
    @DisplayName("getAccessor(Object) serves repeated requests for the same key from the cache")
    void testGetAccessorUsesCacheForIdenticalKeys() {
        // given
        final Object modelObject = new Object();
        accessorToBeReturned = mockAccessor;
        // when
        final IAccessor firstResult = accessorCache.getAccessor(modelObject);
        final IAccessor secondResult = accessorCache.getAccessor(modelObject);
        // then
        assertSame(firstResult, secondResult, "The cached accessor instance must be reused");
        assertEquals(1, loadCount, "The loader must only be called for the first request");
    }

    @Test
    @DisplayName("getAccessor(Object) loads a separate accessor for every distinct model object")
    void testGetAccessorLoadsSeparateAccessorsForDistinctKeys() {
        // given
        final Object firstModelObject = new Object();
        final Object secondModelObject = new Object();
        final Object thirdModelObject = new Object();
        accessorToBeReturned = mockAccessor;
        // when
        final IAccessor firstResult = accessorCache.getAccessor(firstModelObject);
        accessorToBeReturned = secondMockAccessor;
        final IAccessor secondResult = accessorCache.getAccessor(secondModelObject);
        final IAccessor thirdResult = accessorCache.getAccessor(thirdModelObject);
        // then
        assertSame(mockAccessor, firstResult);
        assertSame(secondMockAccessor, secondResult);
        assertSame(secondMockAccessor, thirdResult);
        assertEquals(3, loadCount, "Three distinct keys must trigger three loader invocations");
    }

    @Test
    @DisplayName("getAccessor(Object) throws UnsupportedTypeException when the loader fails with a runtime exception")
    void testGetAccessorThrowsUnsupportedTypeExceptionOnUncheckedFailure() {
        // given
        final Object modelObject = new Object();
        failOnLoad = true;
        failWithCheckedException = false;
        // when / then
        assertThrows(UnsupportedTypeException.class, () -> accessorCache.getAccessor(modelObject), "An unchecked loader failure must be translated into an UnsupportedTypeException");
        assertEquals(1, loadCount);
    }

    @Test
    @DisplayName("getAccessor(Object) throws UnsupportedTypeException when the loader fails with a checked exception")
    void testGetAccessorThrowsUnsupportedTypeExceptionOnCheckedFailure() {
        // given
        final Object modelObject = new Object();
        failOnLoad = true;
        failWithCheckedException = true;
        // when / then
        assertThrows(UnsupportedTypeException.class, () -> accessorCache.getAccessor(modelObject), "A checked loader failure must be translated into an UnsupportedTypeException");
        assertEquals(1, loadCount);
    }

    @Test
    @DisplayName("getAccessor(Object) neither wraps nor copies the accessor supplied by the loader")
    void testGetAccessorDoesNotWrapTheLoadedAccessor() {
        // given: a model object of a supported subtype and a "concrete subclass" accessor instance
        final Object modelObject = new BarModel();
        final IAccessor subTypeAccessor = mock(IAccessor.class, withSettings().extraInterfaces(Runnable.class));
        accessorToBeReturned = subTypeAccessor;
        // when
        final IAccessor result = accessorCache.getAccessor(modelObject);
        // then: no casting, copying or wrapping happened - the identical instance comes back
        assertSame(subTypeAccessor, result, "The accessor instance must be returned untouched");
        assertTrue(result instanceof Runnable, "The returned object must still be the very (subclass flavoured) instance supplied by the loader");
        assertEquals(1, loadCount);
    }

    @Test
    @DisplayName("getAccessor(Object) resolves several distinct model objects to their own accessor")
    void testGetAccessorResolvesEachModelTypeToItsOwnAccessor() {
        // given: a loader dispatching on the runtime class of the requested key
        final FooModel fooModel = new FooModel();
        final BarModel barModel = new BarModel();
        final BazModel bazModel = new BazModel();
        final IAccessor fooAccessor = mockAccessor;
        final IAccessor barAccessor = secondMockAccessor;
        final IAccessor bazAccessor = mock(IAccessor.class);
        accessorsByKeyClass = new HashMap<>();
        accessorsByKeyClass.put(FooModel.class, fooAccessor);
        accessorsByKeyClass.put(BarModel.class, barAccessor);
        accessorsByKeyClass.put(BazModel.class, bazAccessor);
        // when / then: every object is resolved to its own, independent accessor
        assertSame(fooAccessor, accessorCache.getAccessor(fooModel));
        assertSame(barAccessor, accessorCache.getAccessor(barModel));
        assertSame(bazAccessor, accessorCache.getAccessor(bazModel));
        assertEquals(3, loadCount, "Three distinct keys must trigger three loader invocations");
    }

    @ParameterizedTest(name = "[{index}] loader failure: {0}")
    @ValueSource(strings = { "IllegalArgumentException", "IllegalStateException", "UnsupportedOperationException", "IOException" })
    @DisplayName("getAccessor(Object) translates every loader failure into an UnsupportedTypeException")
    void testGetAccessorTranslatesLoaderFailures(final String failureDescription) {
        // given: the loader rejects the requested model object (checked and unchecked variants)
        final Object modelObject = new Object();
        loaderFailureToThrow = createLoaderFailure(failureDescription);
        // when
        final UnsupportedTypeException thrown = assertThrows(UnsupportedTypeException.class, () -> accessorCache.getAccessor(modelObject), "A loader failure must be translated into an UnsupportedTypeException");
        // then
        assertNotNull(thrown);
        assertTrue(thrown instanceof RuntimeException, "The domain exception must be unchecked, otherwise it could not be thrown undeclared");
        assertEquals(1, loadCount, "The loader must have been invoked exactly once");
    }

    @Test
    @DisplayName("getAccessor(Object) treats a null result of the loader as a failed load")
    void testGetAccessorTranslatesNullLoaderResult() {
        // given: the loader "succeeds" but hands back null (Guava raises InvalidCacheLoadException)
        final Object modelObject = new Object();
        accessorToBeReturned = null;
        // when / then
        assertThrows(UnsupportedTypeException.class, () -> accessorCache.getAccessor(modelObject), "A null accessor must surface as UnsupportedTypeException instead of returning null");
        assertEquals(1, loadCount);
    }

    @Test
    @DisplayName("getAccessor(Object) reports a domain specific exception for the rejected model object")
    void testGetAccessorReportsDomainSpecificException() {
        // given: an unsupported model object and a permanently failing loader
        final Object unsupportedModelObject = new Object();
        failOnLoad = true;
        failWithCheckedException = false;
        // when
        final UnsupportedTypeException first = assertThrows(UnsupportedTypeException.class, () -> accessorCache.getAccessor(unsupportedModelObject));
        final UnsupportedTypeException second = assertThrows(UnsupportedTypeException.class, () -> accessorCache.getAccessor(unsupportedModelObject));
        // then: callers always receive the domain exception (never the raw loader failure)
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first.getClass(), second.getClass(), "Repeated lookups of a rejected type must report the same domain exception type");
        if (first.getCause() != null) {
            assertFalse(first.getCause() instanceof IOException, "The raw checked loader failure must not be leaked to the caller");
        }
        assertEquals(2, loadCount, "Failed loads are not cached - every attempt hits the loader again");
    }

    @Test
    @DisplayName("getAccessor(Object) caches equal but distinct model objects separately (weakKeys)")
    void testGetAccessorCachesEqualButDistinctInstancesSeparately() {
        // given: two logically equal, but distinct model object instances
        final ValueModel firstModelObject = new ValueModel(42);
        final ValueModel secondModelObject = new ValueModel(42);
        assertEquals(firstModelObject, secondModelObject);
        assertEquals(firstModelObject.hashCode(), secondModelObject.hashCode());
        assertNotSame(firstModelObject, secondModelObject);
        accessorToBeReturned = mockAccessor;
        // when
        final IAccessor firstResult = accessorCache.getAccessor(firstModelObject);
        accessorToBeReturned = secondMockAccessor;
        final IAccessor secondResult = accessorCache.getAccessor(secondModelObject);
        // then: weakKeys() compares keys by reference, therefore two entries are created
        assertNotSame(firstResult, secondResult, "Distinct instances must be cached individually");
        assertEquals(2, loadCount, "Two distinct keys must trigger two loader invocations");
    }

    @Test
    @DisplayName("getAccessor(null) fails fast with a NullPointerException and never invokes the loader")
    void testGetAccessorWithNullModelObject() {
        // given
        accessorToBeReturned = mockAccessor;
        // when / then: Guava rejects the null key before the loader ever runs
        assertThrows(NullPointerException.class, () -> accessorCache.getAccessor((Object) null), "A null key must fail fast at cache level");
        assertEquals(0, loadCount, "The cache loader must never be invoked for a null key");
        assertNull(lastRequestedKey, "No key must have been handed to the loader");
    }

    @Test
    @DisplayName("the memoized cache supplier is lazy - constructing the holder builds no cache")
    void testCacheSupplierIsLazyUntilFirstLookup() {
        // given: a freshly constructed instance, no accessor requested yet
        // when / then
        assertEquals(0, provideCacheLoaderCallCount, "Constructing the cache holder alone must not build the LoadingCache");
        assertEquals(0, loadCount);
    }

    @Test
    @DisplayName("the memoized cache supplier builds the LoadingCache exactly once")
    void testCacheSupplierIsMemoizedAcrossInvocations() {
        // given
        final Object firstModelObject = new Object();
        final Object secondModelObject = new Object();
        final Object thirdModelObject = new Object();
        accessorToBeReturned = mockAccessor;
        assertEquals(0, provideCacheLoaderCallCount);
        // when: three successive lookups with different model objects
        accessorCache.getAccessor(firstModelObject);
        accessorCache.getAccessor(secondModelObject);
        accessorCache.getAccessor(thirdModelObject);
        // then: one single LoadingCache backs all lookups
        assertEquals(1, provideCacheLoaderCallCount, "provideCacheLoader() must be invoked exactly once");
        assertEquals(3, loadCount, "Every distinct key is still loaded individually");
    }

    @Test
    @DisplayName("concurrent lookups of one model object load the accessor exactly once")
    void testGetAccessorUnderConcurrentAccessLoadsOnce() throws Exception {
        // given: one shared model object, the loader blocks until all threads have entered the method
        final Object sharedModelObject = new Object();
        final IAccessor expectedAccessor = mockAccessor;
        accessorToBeReturned = expectedAccessor;
        final CountDownLatch startSignal = new CountDownLatch(1);
        final CountDownLatch releaseLoader = new CountDownLatch(1);
        final AtomicInteger threadsInsideGetAccessor = new AtomicInteger();
        onLoadHook = () -> awaitLatch(releaseLoader);
        final ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        final List<Future<IAccessor>> futures = new ArrayList<>();
        try {
            // when: all threads request the very same model object simultaneously
            for (int i = 0; i < THREAD_COUNT; i++) {
                final Callable<IAccessor> task = () -> {
                    threadsInsideGetAccessor.incrementAndGet();
                    startSignal.await();
                    return accessorCache.getAccessor(sharedModelObject);
                };
                futures.add(executor.submit(task));
            }
            startSignal.countDown();
            awaitCounter(threadsInsideGetAccessor, THREAD_COUNT);
            releaseLoader.countDown();
            // then: every thread receives the exact same accessor instance ...
            for (final Future<IAccessor> future : futures) {
                assertSame(expectedAccessor, future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS), "All threads must observe the identical accessor instance");
            }
            // ... and the loader ran exactly once (Guava's per-key locking).
            assertEquals(1, atomicLoadCount.get(), "Duplicate loading must be prevented by the cache");
            assertEquals(1, loadCount);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("a loader failure for one key does not corrupt concurrent lookups of other keys")
    void testGetAccessorIsolatesLoaderFailuresBetweenDistinctKeys() throws Exception {
        // given: one distinct model object per thread, exactly one of them fails to load
        final List<Object> modelObjects = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            modelObjects.add(new Object());
        }
        failingKeys = new HashSet<>(Collections.singletonList(modelObjects.get(FAILING_KEY_INDEX)));
        accessorToBeReturned = mockAccessor;
        final ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            // when: every thread looks up its own model object
            final List<Future<IAccessor>> futures = new ArrayList<>();
            for (final Object modelObject : modelObjects) {
                final Callable<IAccessor> task = () -> accessorCache.getAccessor(modelObject);
                futures.add(executor.submit(task));
            }
            // then
            for (int i = 0; i < futures.size(); i++) {
                final Future<IAccessor> future = futures.get(i);
                if (i == FAILING_KEY_INDEX) {
                    final ExecutionException executionException = assertThrows(ExecutionException.class, () -> future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
                    assertTrue(executionException.getCause() instanceof UnsupportedTypeException, "The failing thread must receive an UnsupportedTypeException but got " + executionException.getCause());
                } else {
                    assertSame(mockAccessor, future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS), "Unrelated keys must still be served normally");
                }
            }
            assertEquals(THREAD_COUNT, atomicLoadCount.get(), "Every distinct key must be loaded exactly once");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("an IllegalStateException raised by provideCacheLoader() escapes untranslated")
    void testGetAccessorPropagatesIllegalStateExceptionFromProvideCacheLoader() {
        // given: the cache cannot be built at all
        loaderProviderBehaviour = LoaderProviderBehaviour.THROW_ILLEGAL_STATE;
        final Object modelObject = new FooModel();
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessorCache.getAccessor(modelObject), "A cache construction failure must NOT be translated into an UnsupportedTypeException");
        // then
        assertEquals(CACHE_INITIALIZATION_FAILURE_MESSAGE, thrown.getMessage());
        assertEquals(0, loadCount, "The cache loader must never be invoked");
        assertEquals(1, provideCacheLoaderCallCount);
    }

    @Test
    @DisplayName("a null CacheLoader makes CacheBuilder reject the build with a NullPointerException")
    void testGetAccessorPropagatesNullPointerWhenProvideCacheLoaderReturnsNull() {
        // given
        loaderProviderBehaviour = LoaderProviderBehaviour.RETURN_NULL;
        final Object modelObject = new FooModel();
        // when / then: Guava's null check wins over any domain translation
        assertThrows(NullPointerException.class, () -> accessorCache.getAccessor(modelObject), "CacheBuilder must reject a null loader with a NullPointerException");
        assertEquals(0, loadCount);
        assertEquals(1, provideCacheLoaderCallCount);
    }

    @Test
    @DisplayName("an UncheckedExecutionException raised during cache initialisation is mistranslated")
    void testGetAccessorMistranslatesUncheckedExecutionExceptionFromProvideCacheLoader() {
        // given: the provider itself throws an UncheckedExecutionException
        loaderProviderBehaviour = LoaderProviderBehaviour.THROW_UNCHECKED_EXECUTION;
        final Object modelObject = new FooModel();
        // when / then: the broad catch block cannot distinguish it from a load failure
        assertThrows(UnsupportedTypeException.class, () -> accessorCache.getAccessor(modelObject), "Because cacheSupplier.get() sits inside the try block, the exception is mistranslated");
        assertEquals(0, loadCount, "The cache loader was never invoked");
    }

    @Test
    @DisplayName("an Error raised during cache initialisation is propagated unwrapped")
    void testGetAccessorPropagatesAssertionErrorFromProvideCacheLoader() {
        // given
        loaderProviderBehaviour = LoaderProviderBehaviour.THROW_ASSERTION_ERROR;
        final Object modelObject = new FooModel();
        // when
        final AssertionError thrown = assertThrows(AssertionError.class, () -> accessorCache.getAccessor(modelObject), "JVM errors must not be converted into a domain exception");
        // then
        assertEquals(BROKEN_CACHE_HOLDER_MESSAGE, thrown.getMessage());
        assertEquals(0, loadCount);
    }

    @Test
    @DisplayName("a failed cache initialisation is not memoized - the provider is retried")
    void testFailedCacheInitializationIsRetriedOnNextLookup() {
        // given: the provider is broken
        loaderProviderBehaviour = LoaderProviderBehaviour.THROW_ILLEGAL_STATE;
        final Object modelObject = new FooModel();
        // when: two successive lookups
        assertThrows(IllegalStateException.class, () -> accessorCache.getAccessor(modelObject));
        assertThrows(IllegalStateException.class, () -> accessorCache.getAccessor(modelObject));
        // then: Suppliers.memoize caches only successful results, hence the provider is retried
        assertEquals(2, provideCacheLoaderCallCount, "A failed cache build must not be cached permanently");
        assertEquals(0, loadCount);
        // and when: the provider is fixed afterwards
        loaderProviderBehaviour = LoaderProviderBehaviour.NORMAL;
        accessorToBeReturned = mockAccessor;
        // then: the very same instance recovers and delivers a working accessor
        assertSame(mockAccessor, accessorCache.getAccessor(modelObject), "Recovery after a failed init must work");
        assertEquals(3, provideCacheLoaderCallCount);
        assertEquals(1, loadCount);
    }
}