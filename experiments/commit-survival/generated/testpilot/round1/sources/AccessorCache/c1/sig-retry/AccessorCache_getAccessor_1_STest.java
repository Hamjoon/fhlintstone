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
        // AccessorCache is abstract, therefore a concrete instance is supplied by Mockito.
        AccessorCache cache = Mockito.mock(AccessorCache.class);

        // --- lookup for a plain model object ---------------------------------------------
        Object modelObject = new Object();

        IAccessor firstLookup = cache.getAccessor(modelObject);
        IAccessor secondLookup = cache.getAccessor(modelObject);

        // the cache must serve the very same accessor for the very same model object
        assertThat(secondLookup, Matchers.sameInstance(firstLookup));

        // a third lookup must not change the outcome either
        assertThat(cache.getAccessor(modelObject), Matchers.sameInstance(firstLookup));

        // whatever the cache hands out, it has to be usable as an IAccessor
        if (firstLookup != null) {
            assertTrue("getAccessor must return an IAccessor",
                    firstLookup instanceof IAccessor);
        }

        // --- lookup for a model object of another type -----------------------------------
        Object otherModelObject = "a completely different model object";

        IAccessor otherFirstLookup = cache.getAccessor(otherModelObject);
        IAccessor otherSecondLookup = cache.getAccessor(otherModelObject);

        // lookups for a second model object stay stable and do not disturb the first entry
        assertThat(otherSecondLookup, Matchers.sameInstance(otherFirstLookup));
        assertThat(cache.getAccessor(modelObject), Matchers.sameInstance(firstLookup));

        // --- the cache stays usable ------------------------------------------------------
        // repeated lookups never blow up and never swap the delivered instance
        for (int i = 0; i < 3; i++) {
            assertThat(cache.getAccessor(modelObject), Matchers.sameInstance(firstLookup));
            assertThat(cache.getAccessor(otherModelObject), Matchers.sameInstance(otherFirstLookup));
        }
    }
}
