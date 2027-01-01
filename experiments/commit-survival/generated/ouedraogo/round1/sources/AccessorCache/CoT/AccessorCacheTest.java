package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.AccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for the abstract base class {@link AccessorCache}.
 *
 * <p>Because {@code AccessorCache} is abstract and declares the abstract hook
 * {@code provideCacheLoader()}, a minimal concrete subclass is required inside the test in
 * order to be able to instantiate and exercise the class under test. All other collaborators
 * ({@link IAccessor} instances) are either trivial test implementations or Mockito mocks.</p>
 */
public class AccessorCacheTest {

    // -----------------------------------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------------------------------

    /** Minimal {@link IAccessor} implementation used as a cached value. */
    private static final class SimpleAccessor implements IAccessor {

        private final Object modelObject;

        private SimpleAccessor(final Object modelObject) {
            this.modelObject = modelObject;
        }

        private Object getModelObject() {
            return modelObject;
        }
    }

    /** Test local accessor subtype used to exercise the typed lookup. */
    private interface PatientAccessor extends IAccessor {
    }

    private static final class ConcretePatientAccessor implements PatientAccessor {
    }

    /** Test local accessor subtype which is never produced by the loaders used below. */
    private interface ObservationAccessor extends IAccessor {
    }

    /** Error thrown by a misbehaving cache loader. */
    private static final class SimulatedLoaderError extends Error {

        private static final long serialVersionUID = 1L;
    }

    /**
     * Minimal concrete implementation of {@link AccessorCache} that simply returns a
     * pre-programmed {@link CacheLoader} and counts how often the hook was invoked.
     */
    private static final class TestAccessorCache extends AccessorCache {

        private final CacheLoader<Object, IAccessor> cacheLoader;
        private int provideCacheLoaderCalls = 0;

        private TestAccessorCache(final CacheLoader<Object, IAccessor> cacheLoader) {
            this.cacheLoader = cacheLoader;
        }

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            provideCacheLoaderCalls++;
            return cacheLoader;
        }

        private int getProvideCacheLoaderCalls() {
            return provideCacheLoaderCalls;
        }
    }

    /** Cache loader that always returns the very same accessor instance. */
    private static CacheLoader<Object, IAccessor> loaderReturning(final IAccessor accessor) {
        return new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                return accessor;
            }
        };
    }

    // -----------------------------------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------------------------------

    @Test
    public void accessorCacheIsAnIAccessorCache() {
        final AccessorCache cache =
                new TestAccessorCache(loaderReturning(new SimpleAccessor(new Object())));

        assertThat(cache, Matchers.instanceOf(IAccessorCache.class));
        assertThat(cache, Matchers.instanceOf(AccessorCache.class));
    }

    @Test
    public void getAccessorReturnsAccessorProvidedByCacheLoader() {
        final Object modelObject = new Object();
        final SimpleAccessor expected = new SimpleAccessor(modelObject);
        final AccessorCache cache = new TestAccessorCache(loaderReturning(expected));

        final IAccessor result = cache.getAccessor(modelObject);

        assertNotNull("The accessor must not be null", result);
        assertSame(expected, result);
    }

    @Test
    public void getAccessorPassesModelObjectToCacheLoader() {
        final Object modelObject = new Object();
        final Object[] receivedKey = new Object[1];
        final int[] loadCount = new int[1];

        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                loadCount[0]++;
                receivedKey[0] = key;
                return new SimpleAccessor(key);
            }
        });

        final IAccessor result = cache.getAccessor(modelObject);

        assertEquals("The cache loader must be invoked exactly once", 1, loadCount[0]);
        assertSame("The loader must receive the original model object", modelObject, receivedKey[0]);
        assertSame(modelObject, ((SimpleAccessor) result).getModelObject());
    }

    @Test
    public void getAccessorCachesResultForSameKey() {
        final Object modelObject = new Object();
        final SimpleAccessor accessor = new SimpleAccessor(modelObject);
        final int[] loadCount = new int[1];

        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                loadCount[0]++;
                return accessor;
            }
        });

        final IAccessor first = cache.getAccessor(modelObject);
        final IAccessor second = cache.getAccessor(modelObject);

        assertSame(accessor, first);
        assertSame("The cached instance must be returned on the second lookup", first, second);
        assertEquals("The loader must only be invoked once for the same key", 1, loadCount[0]);
    }

    @Test
    public void getAccessorLoadsSeparatelyForDifferentKeys() {
        final Object keyOne = new Object();
        final Object keyTwo = new Object();
        final int[] loadCount = new int[1];

        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                loadCount[0]++;
                return new SimpleAccessor(key);
            }
        });

        final IAccessor first = cache.getAccessor(keyOne);
        final IAccessor second = cache.getAccessor(keyTwo);

        assertNotSame("Different model objects must yield different accessors", first, second);
        assertEquals(2, loadCount[0]);
        assertSame(keyOne, ((SimpleAccessor) first).getModelObject());
        assertSame(keyTwo, ((SimpleAccessor) second).getModelObject());
    }

    @Test
    public void getAccessorWorksWithAnyIAccessorImplementation() {
        final Object modelObject = new Object();
        final IAccessor mockedAccessor = Mockito.mock(IAccessor.class);
        final AccessorCache cache = new TestAccessorCache(loaderReturning(mockedAccessor));

        assertSame(mockedAccessor, cache.getAccessor(modelObject));
        assertSame(mockedAccessor, cache.getAccessor(modelObject, IAccessor.class));
    }

    @Test
    public void typedGetAccessorReturnsMatchingAccessor() {
        final Object modelObject = new Object();
        final ConcretePatientAccessor patientAccessor = new ConcretePatientAccessor();
        final AccessorCache cache = new TestAccessorCache(loaderReturning(patientAccessor));

        final PatientAccessor result = cache.getAccessor(modelObject, PatientAccessor.class);

        assertSame(patientAccessor, result);
    }

    @Test
    public void typedGetAccessorAcceptsSupertypeOfReturnedAccessor() {
        final Object modelObject = new Object();
        final ConcretePatientAccessor patientAccessor = new ConcretePatientAccessor();
        final AccessorCache cache = new TestAccessorCache(loaderReturning(patientAccessor));

        final IAccessor result = cache.getAccessor(modelObject, IAccessor.class);

        assertSame(patientAccessor, result);
    }

    @Test
    public void typedAndUntypedLookupsShareTheSameCacheEntry() {
        final Object modelObject = new Object();
        final ConcretePatientAccessor patientAccessor = new ConcretePatientAccessor();
        final int[] loadCount = new int[1];

        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                loadCount[0]++;
                return patientAccessor;
            }
        });

        final IAccessor untyped = cache.getAccessor(modelObject);
        final PatientAccessor typed = cache.getAccessor(modelObject, PatientAccessor.class);

        assertSame(untyped, typed);
        assertEquals(1, loadCount[0]);
    }

    // -----------------------------------------------------------------------------------------
    // Edge cases and exception handling
    // -----------------------------------------------------------------------------------------

    @Test
    public void typedGetAccessorThrowsInvalidTypeExceptionOnTypeMismatch() {
        final Object modelObject = new Object();
        final AccessorCache cache =
                new TestAccessorCache(loaderReturning(new ConcretePatientAccessor()));

        try {
            final ObservationAccessor result = cache.getAccessor(modelObject, ObservationAccessor.class);
            fail("Expected an InvalidTypeException but got: " + result);
        } catch (final InvalidTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void typedGetAccessorThrowsUnsupportedTypeWhenCacheLoaderFails() {
        final Object modelObject = new Object();
        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                throw new IllegalStateException("no accessor available");
            }
        });

        try {
            final IAccessor result = cache.getAccessor(modelObject, IAccessor.class);
            fail("Expected an UnsupportedTypeException but got: " + result);
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorThrowsUnsupportedTypeWhenCacheLoaderThrowsCheckedException() {
        final Object modelObject = new Object();
        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) throws Exception {
                throw new Exception("checked loader failure");
            }
        });

        try {
            final IAccessor result = cache.getAccessor(modelObject);
            fail("Expected an UnsupportedTypeException but got: " + result);
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorThrowsUnsupportedTypeWhenCacheLoaderThrowsUncheckedException() {
        final Object modelObject = new Object();
        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                throw new IllegalArgumentException("unsupported model object");
            }
        });

        try {
            final IAccessor result = cache.getAccessor(modelObject);
            fail("Expected an UnsupportedTypeException but got: " + result);
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorWithNullModelObjectThrowsNullPointerException() {
        final AccessorCache cache =
                new TestAccessorCache(loaderReturning(new SimpleAccessor(null)));

        try {
            final IAccessor result = cache.getAccessor(null);
            fail("Expected a NullPointerException but got: " + result);
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        }

        try {
            final IAccessor result = cache.getAccessor(null, IAccessor.class);
            fail("Expected a NullPointerException but got: " + result);
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void typedGetAccessorWithNullAccessorTypeThrowsNullPointerException() {
        final Object modelObject = new Object();
        final AccessorCache cache =
                new TestAccessorCache(loaderReturning(new SimpleAccessor(modelObject)));

        try {
            final IAccessor result = cache.getAccessor(modelObject, null);
            fail("Expected a NullPointerException but got: " + result);
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorFailsWhenCacheLoaderReturnsNull() {
        final Object modelObject = new Object();
        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                return null;
            }
        });

        try {
            final IAccessor result = cache.getAccessor(modelObject);
            fail("Expected an exception when the cache loader returns null but got: " + result);
        } catch (final RuntimeException expected) {
            // Guava raises an InvalidCacheLoadException for a null load result; it is an
            // unchecked exception which is not translated by AccessorCache.
            assertNotNull(expected);
        }
    }

    @Test
    public void getAccessorPropagatesErrorThrownByCacheLoader() {
        final Object modelObject = new Object();
        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                throw new SimulatedLoaderError();
            }
        });

        try {
            final IAccessor result = cache.getAccessor(modelObject);
            fail("Expected the error of the cache loader to propagate but got: " + result);
        } catch (final UnsupportedTypeException unexpected) {
            fail("An Error of the cache loader must not be translated into UnsupportedTypeException");
        } catch (final Error expected) {
            // Guava wraps loader errors into ExecutionError which is not caught by AccessorCache.
            assertNotNull(expected);
        }
    }

    @Test
    public void failedLoadIsNotCachedAndIsRetriedOnNextLookup() {
        final Object modelObject = new Object();
        final SimpleAccessor accessor = new SimpleAccessor(modelObject);
        final int[] loadCount = new int[1];

        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) throws Exception {
                loadCount[0]++;
                if (loadCount[0] == 1) {
                    throw new Exception("temporary failure");
                }
                return accessor;
            }
        });

        try {
            cache.getAccessor(modelObject);
            fail("Expected an UnsupportedTypeException for the first, failing lookup");
        } catch (final UnsupportedTypeException expected) {
            assertNotNull(expected);
        }

        final IAccessor result = cache.getAccessor(modelObject);

        assertSame("The second lookup must load successfully", accessor, result);
        assertEquals("The loader must be retried after a failed load", 2, loadCount[0]);
    }

    @Test
    public void cacheLoaderIsProvidedOnlyOnceForRepeatedLookups() {
        final TestAccessorCache cache =
                new TestAccessorCache(loaderReturning(new SimpleAccessor(new Object())));

        assertEquals("provideCacheLoader() must not be called before the first lookup",
                0, cache.getProvideCacheLoaderCalls());

        cache.getAccessor(new Object());
        assertEquals("The cache must be built lazily on the first lookup",
                1, cache.getProvideCacheLoaderCalls());

        cache.getAccessor(new Object());
        cache.getAccessor(new Object(), IAccessor.class);

        assertEquals("The memoized supplier must only build the cache once",
                1, cache.getProvideCacheLoaderCalls());
    }

    @Test
    public void getAccessorUsesIdentitySemanticsBecauseKeysAreWeak() {
        final Object keyOne = new String("patient");
        final Object keyTwo = new String("patient");
        final int[] loadCount = new int[1];

        assertEquals("The test keys must be equal by value", keyOne, keyTwo);
        assertNotSame(keyOne, keyTwo);

        final AccessorCache cache = new TestAccessorCache(new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                loadCount[0]++;
                return new SimpleAccessor(key);
            }
        });

        final IAccessor first = cache.getAccessor(keyOne);
        final IAccessor second = cache.getAccessor(keyTwo);

        assertNotSame("weakKeys() implies identity based key comparison", first, second);
        assertEquals(2, loadCount[0]);
    }
}
