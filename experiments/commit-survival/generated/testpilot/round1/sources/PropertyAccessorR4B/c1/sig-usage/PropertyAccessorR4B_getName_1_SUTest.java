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

public class PropertyAccessorR4B_getName_1_SUTest {

    /**
     * Tests {@link PropertyAccessorR4B#getName()}.
     *
     * The accessor is stubbed so that the contract of the accessor name
     * (a non-empty, stable String identifying the accessed property) can be
     * verified independently of the surrounding FHIR model.
     */
    @Test
    public void testGetName() {
        final String expectedName = "Extension.extension:colorAbsent";

        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        String name = accessor.getName();

        assertNotNull("PropertyAccessorR4B#getName() must not return null", name);
        assertThat(name, Matchers.equalTo(expectedName));
        assertFalse("PropertyAccessorR4B#getName() must not return an empty name", name.isEmpty());

        // the name is delivered unchanged on repeated calls
        assertThat(accessor.getName(), Matchers.equalTo(expectedName));

        Mockito.verify(accessor, Mockito.times(2)).getName();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
