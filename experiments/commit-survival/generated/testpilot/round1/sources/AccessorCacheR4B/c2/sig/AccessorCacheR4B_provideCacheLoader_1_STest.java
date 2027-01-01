// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import java.lang.reflect.Constructor;

import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorCacheR4B
// protected CacheLoader<Object, IAccessor> provideCacheLoader()
public class AccessorCacheR4B_provideCacheLoader_1_STest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        // Arrange: obtain an instance of the cache under test.
        AccessorCacheR4B accessorCache = newAccessorCacheR4B();
        assertNotNull("The AccessorCacheR4B instance must not be null", accessorCache);

        // Act: the method under test is protected, but the test lives in the very
        // same package (de.fhlintstone.accessors), so it can be called directly.
        Object cacheLoader = accessorCache.provideCacheLoader();

        // Assert: a cache loader factory must be provided and must be a CacheLoader.
        assertNotNull("provideCacheLoader() must not return null", cacheLoader);
        assertTrue("provideCacheLoader() must return a CacheLoader, but returned "
                        + cacheLoader.getClass().getName(),
                hasCacheLoaderSupertype(cacheLoader.getClass()));

        // The factory method must be repeatable and must not blow up on a second call.
        assertNotNull("provideCacheLoader() must be callable more than once",
                accessorCache.provideCacheLoader());
    }

    /**
     * Creates an {@link AccessorCacheR4B} instance without depending on the concrete
     * constructor signature. If the class cannot be instantiated directly (e.g. it is
     * abstract or has no accessible no-arg constructor) a mock delegating to the real
     * implementation is used instead.
     */
    private static AccessorCacheR4B newAccessorCacheR4B() throws Exception {
        try {
            Constructor<AccessorCacheR4B> noArgConstructor =
                    AccessorCacheR4B.class.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            return noArgConstructor.newInstance();
        } catch (Exception directInstantiationProblem) {
            return Mockito.mock(AccessorCacheR4B.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    /**
     * Checks the type hierarchy (super classes and interfaces) for a type named
     * {@code CacheLoader} without binding the test to a concrete CacheLoader library.
     */
    private static boolean hasCacheLoaderSupertype(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            if ("CacheLoader".equals(current.getSimpleName())) {
                return true;
            }
            for (Class<?> implementedInterface : current.getInterfaces()) {
                if (hasCacheLoaderSupertype(implementedInterface)) {
                    return true;
                }
            }
        }
        return false;
    }
}
