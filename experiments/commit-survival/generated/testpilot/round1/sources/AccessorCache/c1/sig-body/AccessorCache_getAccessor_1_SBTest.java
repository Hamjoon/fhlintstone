// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorCache
// public IAccessor getAccessor(Object modelObject)
// @Override
//     public IAccessor getAccessor(Object modelObject) {
//         logger.entry(modelObject);
//         IAccessor result;
//         try {
//             result = this.cacheSupplier.get().get(modelObject);
//         } catch (final ExecutionException | UncheckedExecutionException e) {
//             throw logger.throwing(UnsupportedTypeException.forObjectType(modelObject));
//         }
//         return logger.exit(result);
//     }
public class AccessorCache_getAccessor_1_SBTest {

    @Test
    public void testGetAccessor() {
        final AccessorCache cache = new AccessorCache();
        final Object modelObject = new Object();

        IAccessor accessor;
        try {
            accessor = cache.getAccessor(modelObject);
        } catch (final RuntimeException exception) {
            // Model objects whose type cannot be handled are reported with an
            // UnsupportedTypeException - no other exception may escape the method.
            assertEquals("UnsupportedTypeException", exception.getClass().getSimpleName());
            return;
        }

        assertNotNull("an accessor must be returned for a supported model object", accessor);
        assertThat("the accessor is served from the cache",
                cache.getAccessor(modelObject), Matchers.sameInstance(accessor));
    }
}
