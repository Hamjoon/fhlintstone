// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCacheR5;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

// de.fhlintstone.accessors.AccessorCacheR5
// protected CacheLoader<Object, IAccessor> provideCacheLoader()
public class AccessorCacheR5_provideCacheLoader_1_STest {

    @Test
    public void testProvideCacheLoader() {
        // arrange: the class under test lives in the very same package, therefore the
        // protected factory method can be called directly.
        AccessorCacheR5 target = new AccessorCacheR5();

        // act: ask the cache for its loader. The result is kept as Object so that the
        // test does not depend on the concrete cache library used internally.
        Object cacheLoader = target.provideCacheLoader();

        // assert: a loader instance is provided ...
        assertThat("provideCacheLoader() must not return null",
                cacheLoader, Matchers.notNullValue());

        // ... and it really is a cache loader, i.e. it offers the load(..) operation
        // that is used to create the accessors on a cache miss.
        boolean offersLoadOperation = Arrays.stream(cacheLoader.getClass().getMethods())
                .map(Method::getName)
                .anyMatch("load"::equals);
        assertTrue("the returned cache loader must provide a load(..) method",
                offersLoadOperation);

        // the factory method is repeatable and stays usable
        assertThat("provideCacheLoader() must stay callable",
                target.provideCacheLoader(), Matchers.notNullValue());
    }
}
