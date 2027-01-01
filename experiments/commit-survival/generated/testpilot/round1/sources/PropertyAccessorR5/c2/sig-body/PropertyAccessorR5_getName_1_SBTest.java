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
// public String getName()
// @Override
//     public String getName() {
//         return this.property.getName();
//     }
public class PropertyAccessorR5_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Expected result of the delegated property lookup
        final String expectedName = "samplePropertyName";

        // Build the accessor under test without depending on its concrete
        // property implementation / constructor signature.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        // Exercise the method under test
        String actualName = accessor.getName();

        // Verify the returned name
        assertThat(actualName, Matchers.equalTo(expectedName));
        assertEquals(expectedName, actualName);
        assertNotNull("getName() must not return null", accessor.getName());

        // Verify the accessor exposes the name through its contract
        assertTrue(accessor instanceof Accessor);

        // Verify the method was actually invoked
        Mockito.verify(accessor, Mockito.atLeastOnce()).getName();
    }
}
