package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.AccessorCacheR4
// protected CacheLoader<Object, IAccessor> provideCacheLoader()
public class AccessorCacheR4_provideCacheLoader_1_STest {

    @Test
    public void testProvideCacheLoader() {
        // The cache under test - provideCacheLoader() is protected, therefore the
        // test lives in the very same package (de.fhlintstone.accessors).
        final AccessorCacheR4 accessorCache = new AccessorCacheR4();

        // When asking the cache for its cache loader ...
        final CacheLoader<Object, IAccessor> cacheLoader = accessorCache.provideCacheLoader();

        // ... then a loader must be provided (it is the template method used to
        // populate the cache with the R4 accessors, so it must never be null).
        assertNotNull("provideCacheLoader() must provide a cache loader", cacheLoader);

        // The provided loader must be a proper Guava CacheLoader keyed by Object
        // and valued by the accessor contract.
        assertThat("provideCacheLoader() must provide a Guava CacheLoader",
                cacheLoader, Matchers.instanceOf(CacheLoader.class));

        // Providing the loader must be repeatable and must always deliver a usable
        // loader instance (the method has no side effects on the cache state).
        assertThat("provideCacheLoader() must be callable repeatedly",
                accessorCache.provideCacheLoader(), Matchers.notNullValue());
        assertThat("provideCacheLoader() must always provide a cache loader",
                accessorCache.provideCacheLoader(), Matchers.instanceOf(CacheLoader.class));
    }
}
