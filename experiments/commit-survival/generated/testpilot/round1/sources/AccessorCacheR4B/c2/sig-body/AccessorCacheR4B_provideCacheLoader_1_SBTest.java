package de.fhlintstone.accessors;

import java.lang.reflect.Constructor;

import org.junit.Test;

import com.google.common.cache.CacheLoader;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;

public class AccessorCacheR4B_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        // The cache loader factory is protected, therefore the instance is created
        // reflectively so that a non public constructor does not break the test.
        final Constructor<AccessorCacheR4B> constructor = AccessorCacheR4B.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        final AccessorCacheR4B cache = constructor.newInstance();

        final var cacheLoader = cache.provideCacheLoader();

        assertThat("provideCacheLoader() must deliver a cache loader", cacheLoader, notNullValue());
        assertTrue("The returned object must be a CacheLoader", cacheLoader instanceof CacheLoader);

        // A key that is not supported by the R4B accessor mapping must be rejected.
        try {
            cacheLoader.load(new Object());
            fail("Loading an unsupported key must not succeed");
        } catch (final Exception expected) {
            assertNotNull("An exception describing the unsupported type is expected", expected);
        }
    }
}
