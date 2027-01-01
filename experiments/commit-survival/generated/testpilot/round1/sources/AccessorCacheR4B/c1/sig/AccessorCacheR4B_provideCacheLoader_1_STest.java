// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import de.fhlintstone.accessors.AccessorCacheR4B;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AccessorCacheR4B_provideCacheLoader_1_STest {

    @Test
    public void testProvideCacheLoader() {
        // provideCacheLoader() is protected, therefore it is reachable from this
        // test class because both live in the package de.fhlintstone.accessors.
        AccessorCacheR4B accessorCache = new AccessorCacheR4B();

        CacheLoader<Object, ?> cacheLoader = accessorCache.provideCacheLoader();

        // the template method has to deliver a cache loader ...
        assertNotNull("provideCacheLoader() must not return null", cacheLoader);
        assertThat(cacheLoader, notNullValue());
        assertTrue("provideCacheLoader() must return a Guava CacheLoader",
                cacheLoader instanceof CacheLoader);

        // ... and that loader has to be usable for building a loading cache.
        LoadingCache<Object, ?> loadingCache = CacheBuilder.newBuilder().build(cacheLoader);
        assertNotNull("a loading cache built from the provided loader must not be null",
                loadingCache);

        // the provider is called again on demand and keeps returning a usable loader
        CacheLoader<Object, ?> secondCacheLoader = accessorCache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must provide a loader on every invocation",
                secondCacheLoader);
        assertTrue(secondCacheLoader instanceof CacheLoader);
    }
}
