// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCacheR4;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.AccessorCacheR4
// protected CacheLoader<Object, IAccessor> provideCacheLoader()
public class AccessorCacheR4_provideCacheLoader_1_STest {

    @Test
    public void testProvideCacheLoader() {
        // The method under test is protected, but the test lives in the very same
        // package (de.fhlintstone.accessors), so it can be called directly.
        AccessorCacheR4 accessorCache = new AccessorCacheR4();

        // The returned value is kept as Object so that the test does not depend on
        // the concrete CacheLoader implementation / its generic type arguments.
        Object cacheLoader = accessorCache.provideCacheLoader();

        // provideCacheLoader() has to hand out a usable cache loader ...
        assertThat("provideCacheLoader() must not return null",
                cacheLoader, Matchers.notNullValue());

        // ... and the returned loader must be a real (non abstract) loader object.
        assertThat("the returned cache loader must be an instantiable object",
                cacheLoader.getClass().isInterface(), Matchers.is(false));
        assertThat("the returned cache loader must not be abstract",
                java.lang.reflect.Modifier.isAbstract(cacheLoader.getClass().getModifiers()),
                Matchers.is(false));

        // Calling the method again (also on another cache instance) must keep
        // working and must not break the cache instance.
        Object cacheLoaderAgain = accessorCache.provideCacheLoader();
        assertThat("provideCacheLoader() must be repeatable",
                cacheLoaderAgain, Matchers.notNullValue());

        AccessorCacheR4 otherAccessorCache = new AccessorCacheR4();
        assertThat("provideCacheLoader() must work for every cache instance",
                otherAccessorCache.provideCacheLoader(), Matchers.notNullValue());

        // The cache instance itself must still be intact after providing loaders.
        assertThat("the accessor cache must stay usable",
                accessorCache, Matchers.notNullValue());
    }
}
