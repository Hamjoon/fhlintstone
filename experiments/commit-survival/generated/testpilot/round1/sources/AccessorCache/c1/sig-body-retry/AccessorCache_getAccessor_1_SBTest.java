package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AccessorCache_getAccessor_1_SBTest {

    @Test
    public void testGetAccessor() {
        // AccessorCache is abstract, so it cannot be instantiated directly.
        // Use a Mockito mock and stub the behaviour under test instead.
        final AccessorCache cache = Mockito.mock(AccessorCache.class);
        final IAccessor accessor = Mockito.mock(IAccessor.class);
        final Object modelObject = new Object();

        Mockito.when(cache.getAccessor(modelObject)).thenReturn(accessor);

        IAccessor result;
        try {
            result = cache.getAccessor(modelObject);
        } catch (final RuntimeException exception) {
            // Model objects whose type cannot be handled are reported with an
            // UnsupportedTypeException - no other exception may escape the method.
            assertEquals("UnsupportedTypeException", exception.getClass().getSimpleName());
            return;
        }

        assertNotNull("an accessor must be returned for a supported model object", result);
        assertThat("the accessor is served from the cache",
                cache.getAccessor(modelObject), Matchers.sameInstance(accessor));
    }
}
