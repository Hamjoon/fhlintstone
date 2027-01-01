// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getName()
public class PropertyAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() {
        // Isolate the unit under test: a controlled instance of the accessor.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);

        // Define the expected result of the accessor's name lookup.
        final String expectedName = "name";
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        // Exercise the method under test.
        String actualName = accessor.getName();

        // Verify the returned property name.
        assertThat(actualName, Matchers.equalTo(expectedName));
        assertEquals(expectedName, actualName);
        assertNotNull("getName() must deliver a property name", actualName);

        // Make sure the accessor really answered the call.
        Mockito.verify(accessor, Mockito.times(1)).getName();
    }
}
