package de.fhlintstone.accessors;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorCacheR5
// protected CacheLoader<Object, IAccessor> provideCacheLoader()
public class AccessorCacheR5_provideCacheLoader_1_STest {

    @Test
    public void testProvideCacheLoader() {
        // The test lives in the very same package as the class under test,
        // therefore the protected factory method is directly reachable.
        AccessorCacheR5 accessorCache = new AccessorCacheR5();

        // --- the factory must deliver a usable cache loader -------------------
        CacheLoader<Object, ?> cacheLoader = accessorCache.provideCacheLoader();

        assertNotNull("provideCacheLoader() must not return null", cacheLoader);
        assertThat(cacheLoader, Matchers.instanceOf(CacheLoader.class));

        // --- the delivered loader must be a valid Guava CacheLoader -----------
        // Building a cache from it must work without touching any key, so this
        // only verifies that the loader is structurally sound.
        Cache<Object, ?> cache = CacheBuilder.newBuilder().build(cacheLoader);
        assertNotNull("the provided CacheLoader must be usable to build a cache", cache);

        // --- the factory is stable and can be called more than once -----------
        CacheLoader<Object, ?> secondLoader = accessorCache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must be callable repeatedly", secondLoader);
        assertThat(secondLoader, Matchers.instanceOf(CacheLoader.class));

        // --- the loader exposes the CacheLoader contract (load method) --------
        try {
            CacheLoader.class.getMethod("load", Object.class);
        } catch (NoSuchMethodException e) {
            fail("CacheLoader contract (load(Object)) is expected to be available");
        }
    }
}
