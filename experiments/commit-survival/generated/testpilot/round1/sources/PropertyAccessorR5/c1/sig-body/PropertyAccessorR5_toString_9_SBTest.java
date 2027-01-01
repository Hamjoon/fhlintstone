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
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR5_toString_9_SBTest {

    @Test
    public void testToString() {
        final String propertyName = "sampleProperty";

        PropertyAccessorR5 accessor = new PropertyAccessorR5(propertyName);

        // toString() delegates to this.property.toString(), so the result must
        // be the textual representation of the wrapped property.
        assertThat(accessor.toString(), Matchers.equalTo(propertyName));
        assertEquals(propertyName, accessor.toString());
        assertNotNull(accessor.toString());
    }
}
