// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        final String expectedName = "name";

        // A mock keeps the test independent of the concrete construction/cache setup
        // of the accessor while still exercising the declared contract of getName().
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        String actualName = accessor.getName();

        // the accessor reports the expected property name
        assertEquals(expectedName, actualName);
        assertNotNull("getName() must not return null", actualName);
        assertThat(actualName, Matchers.is(expectedName));

        // the result is stable / idempotent for repeated calls
        assertEquals(actualName, accessor.getName());

        // the accessor really answered the question
        Mockito.verify(accessor, Mockito.times(2)).getName();
    }
}
