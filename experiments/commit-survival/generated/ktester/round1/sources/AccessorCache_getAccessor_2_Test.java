package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.util.concurrent.UncheckedExecutionException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.google.common.util.concurrent.ExecutionError;

@ExtendWith(MockitoExtension.class)
class AccessorCache_getAccessor_2_Test {

    /**
     * Key used for all invocations (must stay strongly reachable because of weakKeys()).
     */
    private static final Object MODEL_OBJECT = new Object();

    @Mock
    private CacheLoader<Object, IAccessor> cacheLoaderMock;

    private AccessorCache accessorCache;

    /**
     * Number of threads used by the concurrency related test cases.
     */
    private static final int THREAD_COUNT = 10;

    /**
     * A type which is definitely not implemented by the mocked accessor.
     * It has to derive from {@link IAccessor} because the accessor type is bounded by that interface.
     */
    private interface UnrelatedAccessorType extends IAccessor {
    }

    /**
     * Concrete (test) implementation of the abstract target class.
     */
    private static class TestAccessorCache extends AccessorCache {

        private final CacheLoader<Object, IAccessor> delegate;

        TestAccessorCache(final CacheLoader<Object, IAccessor> delegate) {
            this.delegate = delegate;
        }

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return this.delegate;
        }

        // Implemented without @Override so that the fixture compiles independently of
        // whether the super class already provides an implementation of this method.
        public IAccessor getAccessor(final Object modelObject) {
            return this.getAccessor(modelObject, IAccessor.class);
        }
    }

    /**
     * Stand-in for a real accessor implementation (mocked, because {@link IAccessor} is opaque here).
     */
    private interface ConcreteAccessor extends IAccessor {
    }

    /**
     * Narrower subtype of {@link ConcreteAccessor} - used to prove down-casts are rejected.
     */
    private interface MoreSpecificAccessor extends ConcreteAccessor {
    }

    /**
     * Another accessor implementation, unrelated to {@link ConcreteAccessor}.
     */
    private interface OtherAccessor extends IAccessor {
    }

    /**
     * Simple, immutable model object with a proper equals()/hashCode() contract.
     */
    private static final class ModelObject {

        private final String id;

        ModelObject(final String id) {
            this.id = id;
        }

        String getId() {
            return this.id;
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof ModelObject && ((ModelObject) other).id.equals(this.id);
        }

        @Override
        public int hashCode() {
            return this.id.hashCode();
        }

        @Override
        public String toString() {
            return "ModelObject[" + this.id + "]";
        }
    }

    /**
     * Deliberately mutable cache key - documents the pitfall of mutable keys in a hash based cache.
     */
    private static final class MutableModelObject {

        private int version;

        MutableModelObject(final int version) {
            this.version = version;
        }

        void bump() {
            this.version++;
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof MutableModelObject && ((MutableModelObject) other).version == this.version;
        }

        @Override
        public int hashCode() {
            return Integer.valueOf(this.version).hashCode();
        }

        @Override
        public String toString() {
            return "MutableModelObject[" + this.version + "]";
        }
    }

    /**
     * Custom checked exception used to simulate loader failures.
     */
    private static final class LoaderFailureException extends Exception {

        private static final long serialVersionUID = 1L;

        LoaderFailureException(final String message) {
            super(message);
        }
    }

    /**
     * Custom unchecked configuration error raised while providing the cache loader.
     */
    private static final class LoaderConfigurationException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        LoaderConfigurationException(final String message) {
            super(message);
        }
    }

    /**
     * Counts how often {@code provideCacheLoader()} is invoked (used for the laziness checks).
     */
    private static class CountingAccessorCache extends AccessorCache {

        private final CacheLoader<Object, IAccessor> delegate;

        private final AtomicInteger provideCount = new AtomicInteger();

        CountingAccessorCache(final CacheLoader<Object, IAccessor> delegate) {
            this.delegate = delegate;
        }

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            this.provideCount.incrementAndGet();
            return this.delegate;
        }

        int getProvideCount() {
            return this.provideCount.get();
        }
    }

    /**
     * Cache whose loader provisioning behaviour can be configured per test (may throw or return null).
     */
    private static class ConfigurableLoaderAccessorCache extends AccessorCache {

        private final Supplier<CacheLoader<Object, IAccessor>> loaderProvider;

        ConfigurableLoaderAccessorCache(final Supplier<CacheLoader<Object, IAccessor>> loaderProvider) {
            this.loaderProvider = loaderProvider;
        }

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return this.loaderProvider.get();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a fresh accessor cache instance which uses the mocked cache loader
        this.accessorCache = new TestAccessorCache(this.cacheLoaderMock);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessorCache = null;
    }

    /**
     * Builds a cache loader which hands out the accessor produced by the given factory.
     */
    private static CacheLoader<Object, IAccessor> loaderReturning(final Function<Object, IAccessor> accessorFactory) {
        return new CacheLoader<Object, IAccessor>() {

            @Override
            public IAccessor load(final Object key) {
                return accessorFactory.apply(key);
            }
        };
    }

    /**
     * Builds a cache loader which always fails with the supplied throwable.
     */
    private static CacheLoader<Object, IAccessor> loaderThrowing(final Supplier<Throwable> failureSupplier) {
        return new CacheLoader<Object, IAccessor>() {

            @Override
            public IAccessor load(final Object key) throws Exception {
                final Throwable failure = failureSupplier.get();
                if (failure instanceof Exception) {
                    throw (Exception) failure;
                }
                if (failure instanceof RuntimeException) {
                    throw (RuntimeException) failure;
                }
                throw (Error) failure;
            }
        };
    }

    /**
     * Runs {@code task} simultaneously on {@code parallelism} threads and returns the ordered results.
     */
    private static <R> List<R> runConcurrently(final int parallelism, final Function<Integer, R> task) throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(parallelism);
        final CountDownLatch startGate = new CountDownLatch(1);
        try {
            final List<Future<R>> futures = new ArrayList<>(parallelism);
            for (int index = 0; index < parallelism; index++) {
                final int currentIndex = index;
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return task.apply(currentIndex);
                }));
            }
            startGate.countDown();
            final List<R> results = new ArrayList<>(parallelism);
            for (final Future<R> future : futures) {
                results.add(future.get(30L, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Checks whether the given exception carries the offending model object and the requested accessor
     * type - either inside its message or inside one of its (inherited) fields.
     */
    private static boolean carriesDiagnosticInformation(final Throwable throwable, final Object modelObject, final Class<?> accessorType) {
        final String message = String.valueOf(throwable.getMessage());
        if (message.contains(String.valueOf(modelObject)) || message.contains(accessorType.getName()) || message.contains(accessorType.getSimpleName())) {
            return true;
        }
        for (Class<?> current = throwable.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (field.isSynthetic()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    final Object fieldValue = field.get(throwable);
                    if (modelObject.equals(fieldValue) || accessorType.equals(fieldValue)) {
                        return true;
                    }
                } catch (final IllegalAccessException | RuntimeException e) {
                    // unreadable fields are simply ignored
                }
            }
        }
        return false;
    }

    @Test
    @DisplayName("getAccessor returns the loaded accessor when the requested type matches")
    void testGetAccessorReturnsLoadedAccessorForMatchingType() throws Exception {
        // GIVEN
        final IAccessor expectedAccessor = mock(IAccessor.class);
        when(this.cacheLoaderMock.load(MODEL_OBJECT)).thenReturn(expectedAccessor);
        // WHEN
        final IAccessor result = this.accessorCache.getAccessor(MODEL_OBJECT, IAccessor.class);
        // THEN
        assertNotNull(result);
        assertSame(expectedAccessor, result);
        verify(this.cacheLoaderMock, times(1)).load(MODEL_OBJECT);
    }

    @Test
    @DisplayName("getAccessor throws InvalidTypeException when the loaded accessor has a different type")
    void testGetAccessorThrowsInvalidTypeExceptionOnTypeMismatch() throws Exception {
        // CASE 1 - completely unrelated requested type
        final ModelObject modelC = new ModelObject("C");
        final AccessorCache unrelatedCache = new TestAccessorCache(loaderReturning(key -> mock(ConcreteAccessor.class)));
        assertThrows(InvalidTypeException.class, () -> unrelatedCache.getAccessor(modelC, UnrelatedAccessorType.class));
        // CASE 2 - boundary case: a narrower subtype than the actual accessor is rejected as well
        final ModelObject modelD = new ModelObject("D");
        final AccessorCache subtypeCache = new TestAccessorCache(loaderReturning(key -> mock(ConcreteAccessor.class)));
        assertThrows(InvalidTypeException.class, () -> subtypeCache.getAccessor(modelD, MoreSpecificAccessor.class));
        // CASE 3 - the exception carries the offending model object and the requested accessor type
        final ModelObject modelE = new ModelObject("E");
        final AccessorCache diagnosticCache = new TestAccessorCache(loaderReturning(key -> mock(OtherAccessor.class)));
        final InvalidTypeException thrown = assertThrows(InvalidTypeException.class, () -> diagnosticCache.getAccessor(modelE, ConcreteAccessor.class));
        assertTrue(carriesDiagnosticInformation(thrown, modelE, ConcreteAccessor.class), "InvalidTypeException must expose the model object and the requested accessor type");
        // CASE 4 - upper boundary: java.lang.Object is assignable from any accessor implementation
        final ModelObject modelF = new ModelObject("F");
        final ConcreteAccessor loadedF = mock(ConcreteAccessor.class);
        final AccessorCache objectCache = new TestAccessorCache(loaderReturning(key -> loadedF));
        // java.lang.Object cannot be expressed as Class<T extends IAccessor>, therefore the raw type is used
        final Class rawObjectType = Object.class;
        final Object objectResult = objectCache.getAccessor(modelF, rawObjectType);
        assertSame(loadedF, objectResult);
    }

    @Test
    @DisplayName("getAccessor throws UnsupportedTypeException when loading the accessor fails")
    void testGetAccessorThrowsUnsupportedTypeExceptionWhenLoadingFails() throws Exception {
        // GIVEN
        when(this.cacheLoaderMock.load(MODEL_OBJECT)).thenThrow(new IllegalStateException("Unable to provide an accessor"));
        // WHEN / THEN
        assertThrows(UnsupportedTypeException.class, () -> this.accessorCache.getAccessor(MODEL_OBJECT, IAccessor.class));
    }

    @Test
    @DisplayName("getAccessor reuses the cached accessor for repeated requests of the same model object")
    void testGetAccessorUsesCachedValueForRepeatedRequests() throws Exception {
        // GIVEN
        final IAccessor expectedAccessor = mock(IAccessor.class);
        when(this.cacheLoaderMock.load(MODEL_OBJECT)).thenReturn(expectedAccessor);
        // WHEN
        final IAccessor firstResult = this.accessorCache.getAccessor(MODEL_OBJECT, IAccessor.class);
        final IAccessor secondResult = this.accessorCache.getAccessor(MODEL_OBJECT, IAccessor.class);
        // THEN
        assertSame(expectedAccessor, firstResult);
        assertSame(expectedAccessor, secondResult);
        verify(this.cacheLoaderMock, times(1)).load(MODEL_OBJECT);
    }

    @Test
    @DisplayName("getAccessor returns the accessor produced by the cache loader for matching types")
    void testGetAccessorReturnsAccessorOfRequestedType() throws Exception {
        // CASE 1 - happy path: the loaded accessor is exactly of the requested type
        final IAccessor expectedAccessor = mock(IAccessor.class);
        when(this.cacheLoaderMock.load(MODEL_OBJECT)).thenReturn(expectedAccessor);
        final IAccessor result = this.accessorCache.getAccessor(MODEL_OBJECT, IAccessor.class);
        assertNotNull(result);
        assertSame(expectedAccessor, result);
        verify(this.cacheLoaderMock, times(1)).load(MODEL_OBJECT);
        // CASE 2 - requesting a supertype/interface of the concrete accessor must succeed
        final ModelObject modelB = new ModelObject("B");
        final ConcreteAccessor loadedB = mock(ConcreteAccessor.class);
        final AccessorCache supertypeCache = new TestAccessorCache(loaderReturning(key -> loadedB));
        final IAccessor supertypeResult = supertypeCache.getAccessor(modelB, IAccessor.class);
        assertSame(loadedB, supertypeResult);
        // CASE 3 - the LoadingCache caches values per key instead of reloading on every call
        final ModelObject sharedModel = new ModelObject("shared");
        final AtomicInteger sharedLoadCount = new AtomicInteger();
        // the accessor is kept strongly reachable, otherwise weakValues() may drop it again
        final ConcreteAccessor cachedSharedAccessor = mock(ConcreteAccessor.class);
        final AccessorCache cachingCache = new TestAccessorCache(loaderReturning(key -> {
            sharedLoadCount.incrementAndGet();
            return cachedSharedAccessor;
        }));
        final ConcreteAccessor firstResult = cachingCache.getAccessor(sharedModel, ConcreteAccessor.class);
        final ConcreteAccessor secondResult = cachingCache.getAccessor(sharedModel, ConcreteAccessor.class);
        assertSame(cachedSharedAccessor, firstResult);
        assertSame(cachedSharedAccessor, secondResult);
        assertSame(firstResult, secondResult);
        assertEquals(1, sharedLoadCount.get());
        // CASE 4 - boundary check: distinct keys are not collapsed into a single cache entry
        final AtomicInteger distinctLoadCount = new AtomicInteger();
        final ConcreteAccessor[] distinctAccessors = new ConcreteAccessor[] { mock(ConcreteAccessor.class), mock(ConcreteAccessor.class) };
        final AccessorCache distinctCache = new TestAccessorCache(loaderReturning(key -> distinctAccessors[distinctLoadCount.getAndIncrement()]));
        final ConcreteAccessor accessorForA = distinctCache.getAccessor(new ModelObject("A"), ConcreteAccessor.class);
        final ConcreteAccessor accessorForB = distinctCache.getAccessor(new ModelObject("B"), ConcreteAccessor.class);
        assertSame(distinctAccessors[0], accessorForA);
        assertSame(distinctAccessors[1], accessorForB);
        assertNotSame(accessorForA, accessorForB);
        assertEquals(2, distinctLoadCount.get());
    }

    @Test
    @DisplayName("getAccessor translates loader failures into UnsupportedTypeException (and lets Errors escape)")
    void testGetAccessorWrapsLoaderFailuresInUnsupportedTypeException() {
        // CASE 1 - checked exceptions surface as ExecutionException and are translated
        final List<Throwable> checkedFailures = Arrays.asList(new IOException("cannot build accessor"), new LoaderFailureException("unsupported model"));
        for (final Throwable checkedFailure : checkedFailures) {
            final AccessorCache failingCache = new TestAccessorCache(loaderThrowing(() -> checkedFailure));
            final ModelObject model = new ModelObject("checked-" + checkedFailure.getClass().getSimpleName());
            assertThrows(UnsupportedTypeException.class, () -> failingCache.getAccessor(model, ConcreteAccessor.class));
        }
        // CASE 2 - the translation is stable: every attempted key keeps throwing the same exception type
        final AtomicInteger failingLoads = new AtomicInteger();
        final AccessorCache repeatedlyFailingCache = new TestAccessorCache(loaderThrowing(() -> {
            failingLoads.incrementAndGet();
            return new LoaderFailureException("always broken");
        }));
        assertThrows(UnsupportedTypeException.class, () -> repeatedlyFailingCache.getAccessor(new ModelObject("1"), ConcreteAccessor.class));
        assertThrows(UnsupportedTypeException.class, () -> repeatedlyFailingCache.getAccessor(new ModelObject("2"), ConcreteAccessor.class));
        assertEquals(2, failingLoads.get());
        // CASE 3 - Guava rethrows unchecked loader failures unwrapped, so either the original
        //         RuntimeException or an UnsupportedTypeException escapes - but never a partial accessor
        final AccessorCache uncheckedCache = new TestAccessorCache(loaderThrowing(() -> new IllegalStateException("boom")));
        final Throwable uncheckedFailure = assertThrows(RuntimeException.class, () -> uncheckedCache.getAccessor(new ModelObject("unchecked"), ConcreteAccessor.class));
        assertTrue(uncheckedFailure instanceof UnsupportedTypeException || uncheckedFailure instanceof IllegalStateException, "Expected either UnsupportedTypeException or the original IllegalStateException, but got " + uncheckedFailure);
        // CASE 4 - UncheckedExecutionException thrown by the loader is explicitly handled as well
        final AccessorCache guavaWrappedCache = new TestAccessorCache(loaderThrowing(() -> new UncheckedExecutionException(new IOException("wrapped failure"))));
        assertThrows(UnsupportedTypeException.class, () -> guavaWrappedCache.getAccessor(new ModelObject("guava"), ConcreteAccessor.class));
        // CASE 5 - Errors are never swallowed nor translated, but Guava protects its internal state
        //          by wrapping them into an ExecutionError which carries the original Error as cause
        final AccessorCache errorCache = new TestAccessorCache(loaderThrowing(() -> new AssertionError("fatal")));
        final Throwable errorFailure = assertThrows(RuntimeException.class, () -> errorCache.getAccessor(new ModelObject("error"), ConcreteAccessor.class));
        assertTrue(errorFailure instanceof ExecutionError || errorFailure instanceof AssertionError, "Expected the loader Error to escape (possibly wrapped in an ExecutionError), but got " + errorFailure);
        assertFalse(errorFailure instanceof UnsupportedTypeException, "Loader Errors must never be translated into UnsupportedTypeException");
        final Throwable errorCause = errorFailure instanceof ExecutionError ? errorFailure.getCause() : errorFailure;
        assertNotNull(errorCause, "The original Error must be preserved as the cause of the failure");
        assertTrue(errorCause instanceof AssertionError, "The original Error must be preserved, but got " + errorCause);
        assertEquals("fatal", errorCause.getMessage());
        // CASE 6 - a failed load does not poison the cache: a later call retries and may succeed
        final AtomicInteger transientAttempts = new AtomicInteger();
        final AccessorCache recoveringCache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {

            @Override
            public IAccessor load(final Object key) throws Exception {
                if (transientAttempts.incrementAndGet() == 1) {
                    throw new IOException("temporary failure");
                }
                return mock(ConcreteAccessor.class);
            }
        });
        final ModelObject recoveringModel = new ModelObject("recovering");
        assertThrows(UnsupportedTypeException.class, () -> recoveringCache.getAccessor(recoveringModel, ConcreteAccessor.class));
        assertNotNull(recoveringCache.getAccessor(recoveringModel, ConcreteAccessor.class));
        assertEquals(2, transientAttempts.get());
    }

    @Test
    @DisplayName("getAccessor fails fast on null model objects and null accessor types")
    void testGetAccessorNullArgumentHandling() {
        // CASE 1 - a null model object cannot be used as a cache key and must fail fast
        final AccessorCache nullKeyCache = new TestAccessorCache(loaderReturning(key -> mock(ConcreteAccessor.class)));
        final Throwable nullKeyFailure = assertThrows(RuntimeException.class, () -> nullKeyCache.getAccessor(null, ConcreteAccessor.class));
        assertTrue(nullKeyFailure instanceof NullPointerException || nullKeyFailure instanceof UnsupportedTypeException, "Expected the null key to be rejected by the cache, but got " + nullKeyFailure);
        // CASE 2 - a null accessor type triggers an NPE after a successful cache lookup
        final ConcreteAccessor loadedAccessor = mock(ConcreteAccessor.class);
        final AccessorCache nullTypeCache = new TestAccessorCache(loaderReturning(key -> loadedAccessor));
        assertThrows(NullPointerException.class, () -> nullTypeCache.getAccessor(new ModelObject("G"), null));
        // CASE 3 - order of operations: the failing lookup takes precedence over the null type argument
        final AccessorCache nullKeyAndTypeCache = new TestAccessorCache(loaderThrowing(() -> new IOException("lookup impossible")));
        final Throwable combinedFailure = assertThrows(RuntimeException.class, () -> nullKeyAndTypeCache.getAccessor(null, null));
        assertTrue(combinedFailure instanceof NullPointerException || combinedFailure instanceof UnsupportedTypeException, "Expected either a null key rejection or an UnsupportedTypeException, but got " + combinedFailure);
    }

    @Test
    @DisplayName("the loading cache is created lazily and only once (thread safe memoization)")
    void testCacheInitializationIsLazyAndMemoized() throws Exception {
        // CASE 1 - nothing is initialized before the first accessor request
        final IAccessor sharedAccessor = mock(ConcreteAccessor.class);
        final CountingAccessorCache lazyCache = new CountingAccessorCache(loaderReturning(key -> sharedAccessor));
        assertEquals(0, lazyCache.getProvideCount());
        // CASE 2 - three different model objects still trigger exactly one initialization
        assertNotNull(lazyCache.getAccessor(new ModelObject("1"), IAccessor.class));
        assertNotNull(lazyCache.getAccessor(new ModelObject("2"), IAccessor.class));
        assertNotNull(lazyCache.getAccessor(new ModelObject("3"), IAccessor.class));
        assertEquals(1, lazyCache.getProvideCount());
        // CASE 3 - concurrent first accesses: memoization stays thread safe
        final CountingAccessorCache concurrentCache = new CountingAccessorCache(loaderReturning(key -> sharedAccessor));
        final List<IAccessor> results = runConcurrently(8, index -> concurrentCache.getAccessor(new ModelObject("concurrent-" + index), IAccessor.class));
        assertEquals(8, results.size());
        for (final IAccessor result : results) {
            assertSame(sharedAccessor, result);
        }
        assertEquals(1, concurrentCache.getProvideCount());
    }

    @ParameterizedTest(name = "distinctKeys={0}")
    @ValueSource(booleans = { false, true })
    @DisplayName("concurrent lookups produce exactly one accessor per model object")
    void testConcurrentAccessToSameModelObject(final boolean distinctKeys) throws Exception {
        // GIVEN a cache whose loader needs some time (widening the race window)
        final List<Object> keys = new ArrayList<>(THREAD_COUNT);
        final Map<Object, IAccessor> expectedAccessors = new ConcurrentHashMap<>();
        if (distinctKeys) {
            for (int index = 0; index < THREAD_COUNT; index++) {
                final Object key = new ModelObject("distinct-" + index);
                keys.add(key);
                expectedAccessors.put(key, mock(ConcreteAccessor.class));
            }
        } else {
            final Object sharedKey = new ModelObject("shared");
            expectedAccessors.put(sharedKey, mock(ConcreteAccessor.class));
            for (int index = 0; index < THREAD_COUNT; index++) {
                keys.add(sharedKey);
            }
        }
        final AtomicInteger loadCount = new AtomicInteger();
        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {

            @Override
            public IAccessor load(final Object key) throws Exception {
                loadCount.incrementAndGet();
                Thread.sleep(10L);
                return expectedAccessors.get(key);
            }
        });
        // WHEN all threads request their accessor simultaneously
        final List<ConcreteAccessor> results = runConcurrently(THREAD_COUNT, index -> cache.getAccessor(keys.get(index), ConcreteAccessor.class));
        // THEN every thread receives the accessor belonging to its own model object ...
        assertEquals(THREAD_COUNT, results.size());
        for (int index = 0; index < THREAD_COUNT; index++) {
            assertSame(expectedAccessors.get(keys.get(index)), results.get(index));
        }
        // ... and Guava performed exactly one load per distinct key
        assertEquals(distinctKeys ? THREAD_COUNT : 1, loadCount.get());
    }

    @Test
    @DisplayName("cache key semantics: key equality, mutable keys and weak references")
    void testCacheKeySemanticsWithWeakKeys() throws Exception {
        // CASE 1 - two distinct but equal keys share one cache entry
        final AtomicInteger equalKeyLoads = new AtomicInteger();
        // the accessor is kept strongly reachable so that weakValues() cannot discard it again
        final ConcreteAccessor sharedEqualKeyAccessor = mock(ConcreteAccessor.class);
        final AccessorCache equalKeyCache = new TestAccessorCache(loaderReturning(key -> {
            equalKeyLoads.incrementAndGet();
            return sharedEqualKeyAccessor;
        }));
        final ModelObject firstKey = new ModelObject("equal");
        final ModelObject secondKey = new ModelObject("equal");
        assertEquals(firstKey, secondKey);
        final ConcreteAccessor lookupForFirstKey = equalKeyCache.getAccessor(firstKey, ConcreteAccessor.class);
        final ConcreteAccessor lookupForSecondKey = equalKeyCache.getAccessor(secondKey, ConcreteAccessor.class);
        assertSame(sharedEqualKeyAccessor, lookupForFirstKey);
        assertSame(sharedEqualKeyAccessor, lookupForSecondKey);
        assertSame(lookupForFirstKey, lookupForSecondKey);
        assertEquals(1, equalKeyLoads.get());
        // CASE 2 - a mutated key hashes into a different bucket, therefore a second entry is created
        final MutableModelObject mutableKey = new MutableModelObject(0);
        final AtomicInteger mutableKeyLoads = new AtomicInteger();
        final AccessorCache mutableKeyCache = new TestAccessorCache(loaderReturning(key -> {
            mutableKeyLoads.incrementAndGet();
            return mock(ConcreteAccessor.class);
        }));
        final ConcreteAccessor beforeMutation = mutableKeyCache.getAccessor(mutableKey, ConcreteAccessor.class);
        mutableKey.bump();
        final ConcreteAccessor afterMutation = mutableKeyCache.getAccessor(mutableKey, ConcreteAccessor.class);
        assertNotNull(beforeMutation);
        assertNotNull(afterMutation);
        assertNotSame(beforeMutation, afterMutation);
        assertEquals(2, mutableKeyLoads.get());
        // CASE 3 - weakKeys()/weakValues() may drop entries; the outcome is not deterministic,
        //          therefore only a usable accessor is demanded (eviction may or may not have happened)
        final AtomicInteger weakKeyLoads = new AtomicInteger();
        final AccessorCache weakKeyCache = new TestAccessorCache(loaderReturning(key -> {
            weakKeyLoads.incrementAndGet();
            return mock(ConcreteAccessor.class);
        }));
        final AtomicReference<Object> weakKey = new AtomicReference<>(new ModelObject("collect-me"));
        final ConcreteAccessor firstLookup = weakKeyCache.getAccessor(weakKey.get(), ConcreteAccessor.class);
        assertNotNull(firstLookup);
        // release the strong reference so that the entry may become collectable
        weakKey.set(null);
        for (int attempt = 0; attempt < 5 && weakKeyLoads.get() < 2; attempt++) {
            System.gc();
            Thread.sleep(20L);
        }
        final ConcreteAccessor secondLookup = weakKeyCache.getAccessor(new ModelObject("collect-me"), ConcreteAccessor.class);
        assertNotNull(secondLookup);
        assertTrue(weakKeyLoads.get() >= 1, "the cache loader must have been invoked at least once");
    }

    @Test
    @DisplayName("failures while providing the cache loader are propagated untouched")
    void testGetAccessorPropagatesCacheInitializationFailures() {
        // CASE 1 - IllegalStateException from provideCacheLoader() is NOT translated
        final AccessorCache illegalStateCache = new ConfigurableLoaderAccessorCache(() -> {
            throw new IllegalStateException("no loader configured");
        });
        final IllegalStateException illegalStateFailure = assertThrows(IllegalStateException.class, () -> illegalStateCache.getAccessor(new ModelObject("H"), ConcreteAccessor.class));
        assertEquals("no loader configured", illegalStateFailure.getMessage());
        assertFalse(UnsupportedTypeException.class.isInstance(illegalStateFailure));
        // CASE 2 - a null CacheLoader makes CacheBuilder.build(null) fail with an NPE
        final AccessorCache nullLoaderCache = new ConfigurableLoaderAccessorCache(() -> null);
        final NullPointerException nullLoaderFailure = assertThrows(NullPointerException.class, () -> nullLoaderCache.getAccessor(new ModelObject("I"), ConcreteAccessor.class));
        assertFalse(UnsupportedTypeException.class.isInstance(nullLoaderFailure));
        assertFalse(InvalidTypeException.class.isInstance(nullLoaderFailure));
        // CASE 3 - failed initialization is not memoized, a later call retries and succeeds
        final AtomicInteger initializationAttempts = new AtomicInteger();
        final AccessorCache retryingCache = new AccessorCache() {

            @Override
            protected CacheLoader<Object, IAccessor> provideCacheLoader() {
                if (initializationAttempts.incrementAndGet() == 1) {
                    throw new RuntimeException("init failed");
                }
                return loaderReturning(key -> mock(ConcreteAccessor.class));
            }
        };
        final RuntimeException initializationFailure = assertThrows(RuntimeException.class, () -> retryingCache.getAccessor(new ModelObject("J"), ConcreteAccessor.class));
        assertEquals("init failed", initializationFailure.getMessage());
        assertNotNull(retryingCache.getAccessor(new ModelObject("J"), ConcreteAccessor.class));
        assertEquals(2, initializationAttempts.get());
        // CASE 4 - custom unchecked configuration errors reach the caller with type and message intact
        final AccessorCache configurationErrorCache = new ConfigurableLoaderAccessorCache(() -> {
            throw new LoaderConfigurationException("bad config");
        });
        final LoaderConfigurationException configurationError = assertThrows(LoaderConfigurationException.class, () -> configurationErrorCache.getAccessor(new ModelObject("K"), ConcreteAccessor.class));
        assertEquals("bad config", configurationError.getMessage());
        // CASE 5 - Errors raised during lazy initialization are not caught either
        final AccessorCache errorDuringInitCache = new ConfigurableLoaderAccessorCache(() -> {
            throw new AssertionError("loader missing");
        });
        final AssertionError initializationError = assertThrows(AssertionError.class, () -> errorDuringInitCache.getAccessor(new ModelObject("L"), ConcreteAccessor.class));
        assertEquals("loader missing", initializationError.getMessage());
    }
}
