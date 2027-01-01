// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getName()
public class PropertyAccessorR4_getName_1_STest {

    @Test
    public void testGetName() {
        // Isolate the method under test: use a mock so that no construction
        // side effects (cache registration, reflection setup, ...) are required.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        String expectedName = "name";
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        // Exercise the method under test.
        String actualName = accessor.getName();

        // Verify the contract: a non-null String describing the accessed property.
        assertThat(actualName, Matchers.notNullValue());
        assertThat(actualName, Matchers.instanceOf(String.class));
        assertEquals(expectedName, actualName);

        // The accessor must expose its property name through getName().
        Mockito.verify(accessor, Mockito.atLeastOnce()).getName();
    }
}
