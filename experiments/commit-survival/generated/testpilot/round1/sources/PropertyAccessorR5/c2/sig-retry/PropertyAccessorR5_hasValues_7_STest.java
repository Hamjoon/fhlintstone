// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public boolean hasValues()
public class PropertyAccessorR5_hasValues_7_STest {

    @Test
    public void testHasValues() {
        // A freshly created accessor is not bound to any populated target yet,
        // therefore it must not report any values.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Property property = Mockito.mock(Property.class);

        // The constructor requires both the cache and the property the accessor works on.
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, property);

        assertThat("A new PropertyAccessorR5 must not report values.",
                accessor.hasValues(), Matchers.is(false));

        // The query is a pure state check: repeating it must not change the result.
        assertFalse("Repeated calls must keep returning the same result.",
                accessor.hasValues());
    }
}
