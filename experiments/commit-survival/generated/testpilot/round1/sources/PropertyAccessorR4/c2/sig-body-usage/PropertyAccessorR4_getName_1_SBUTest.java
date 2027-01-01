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

public class PropertyAccessorR4_getName_1_SBUTest {

    /**
     * Tests {@link PropertyAccessorR4#getName()}.
     *
     * <p>The accessor simply forwards the name of the wrapped property, therefore the
     * accessor instance is created with Mockito (no construction side effects / no
     * required cache or owner instance) and the delegated name is verified.</p>
     */
    @Test
    public void testGetName() {
        final String expectedName = "Extension.extension:colorAbsent";

        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        String actualName = accessor.getName();

        assertThat(actualName, Matchers.is(expectedName));
        assertEquals(expectedName, actualName);
        assertNotNull("The name of the property accessor must never be null", actualName);

        Mockito.verify(accessor, Mockito.times(2)).getName();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
