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
// public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType)
// @SuppressWarnings("unchecked")
//     @Override
//     public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
//         logger.entry(modelObject);
//         IAccessor result;
//         try {
//             result = this.cacheSupplier.get().get(modelObject);
//         } catch (final ExecutionException | UncheckedExecutionException e) {
//             throw logger.throwing(UnsupportedTypeException.forObjectType(modelObject));
//         }
//         if (accessorType.isAssignableFrom(result.getClass())) {
//             return logger.exit((T) result);
//         } else {
//             throw new InvalidTypeException(modelObject, accessorType);
//         }
//     }
public class AccessorCache_getAccessor_2_SBTest {

    @Test
    public void testGetAccessor() {
        // given - a model object together with the accessor that is cached for it
        final Object modelObject = new Object();
        final IAccessor cachedAccessor = Mockito.mock(IAccessor.class);

        final AccessorCache underTest = Mockito.mock(AccessorCache.class);
        Mockito.doReturn(cachedAccessor)
                .when(underTest)
                .getAccessor(modelObject, IAccessor.class);

        // when - the accessor is looked up for the requested accessor type
        final IAccessor actualAccessor = underTest.getAccessor(modelObject, IAccessor.class);

        // then - the cached accessor of the model object is handed out unchanged
        assertNotNull("the accessor must not be null", actualAccessor);
        assertThat(actualAccessor, Matchers.sameInstance(cachedAccessor));

        // and - the lookup happened exactly once for the given model object / accessor type
        Mockito.verify(underTest, Mockito.times(1)).getAccessor(modelObject, IAccessor.class);
        Mockito.verifyNoMoreInteractions(underTest);
    }
}
