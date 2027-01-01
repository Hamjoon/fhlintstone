// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AccessorCache#getAccessor(Object, Class)}.
 */
public class AccessorCache_getAccessor_2_STest {

    /**
     * Minimal accessor contract used by this test - every accessor of the
     * production code is bound to {@link IAccessor}.
     */
    public interface ModelAccessor extends IAccessor {
    }

    @Test
    public void testGetAccessor() {
        // given
        AccessorCache cache = new AccessorCache();
        Object modelObject = new Object();

        // when the accessor is requested the first time ...
        ModelAccessor accessor = cache.getAccessor(modelObject, ModelAccessor.class);

        // ... then it must be delivered ...
        assertThat(accessor, Matchers.notNullValue());

        // ... and a second request for the very same model object and accessor
        // type has to be served from the cache, i.e. the very same instance.
        ModelAccessor cachedAccessor = cache.getAccessor(modelObject, ModelAccessor.class);
        assertSame("getAccessor must cache its result per model object and accessor type",
                accessor, cachedAccessor);

        // requesting the accessor again does not create yet another instance
        assertSame(accessor, cache.getAccessor(modelObject, ModelAccessor.class));
    }
}
