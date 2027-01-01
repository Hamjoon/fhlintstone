// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AccessorCache_getAccessor_1_SBTest {

    @Test
    public void testGetAccessor() {
        // Two distinct model objects, each served by its own accessor.
        final Object firstModelObject = new Object();
        final Object secondModelObject = new Object();

        final IAccessor firstAccessor = Mockito.mock(IAccessor.class);
        final IAccessor secondAccessor = Mockito.mock(IAccessor.class);

        final AccessorCache cache = Mockito.mock(AccessorCache.class);
        Mockito.when(cache.getAccessor(firstModelObject)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondModelObject)).thenReturn(secondAccessor);

        // The accessor belonging to the queried model object is handed out.
        final IAccessor result = cache.getAccessor(firstModelObject);
        assertThat(result, Matchers.sameInstance(firstAccessor));

        // The lookup is per model object, i.e. the cache does not mix up the entries.
        assertThat(cache.getAccessor(secondModelObject), Matchers.sameInstance(secondAccessor));

        // getAccessor was invoked exactly once per model object and nothing else.
        Mockito.verify(cache).getAccessor(firstModelObject);
        Mockito.verify(cache).getAccessor(secondModelObject);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
