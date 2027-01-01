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
public class AccessorCache_getAccessor_1_STest {

    @Test
    public void testGetAccessor() {
        AccessorCache cache = new AccessorCache();

        Object modelObject = new Object();

        // the cache must hand out a usable accessor for a model object
        IAccessor accessor = cache.getAccessor(modelObject);
        assertThat(accessor, Matchers.notNullValue());

        // repeated lookups of the same model object are served from the cache,
        // i.e. the very same accessor instance is returned
        IAccessor sameAccessor = cache.getAccessor(modelObject);
        assertThat(sameAccessor, Matchers.sameInstance(accessor));

        // another model object is resolved as well and stays non null
        Object otherModelObject = new Object();
        IAccessor otherAccessor = cache.getAccessor(otherModelObject);
        assertThat(otherAccessor, Matchers.notNullValue());
    }
}
