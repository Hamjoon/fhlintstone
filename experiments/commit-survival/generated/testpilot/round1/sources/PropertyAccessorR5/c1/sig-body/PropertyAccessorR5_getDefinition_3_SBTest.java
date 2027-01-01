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
// public String getDefinition()
// @Override
//     public String getDefinition() {
//         return this.property.getDefinition();
//     }
public class PropertyAccessorR5_getDefinition_3_SBTest {

    @Test
    public void testGetDefinition() {
        final String expectedDefinition =
                "de.fhlintstone.accessors.model.PropertyAccessorR5#getDefinition()";

        // The accessor delegates to the wrapped property, so the property is the
        // only collaborator that has to be simulated.
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getDefinition()).thenReturn(expectedDefinition);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(property);

        // The definition of the accessor must be exactly the definition of the
        // wrapped property (no wrapping, trimming or other modification).
        String actualDefinition = accessor.getDefinition();

        assertThat(actualDefinition, Matchers.is(expectedDefinition));
        assertThat(actualDefinition, Matchers.equalTo(property.getDefinition()));

        // Every call has to be delegated to the wrapped property again.
        assertThat(accessor.getDefinition(), Matchers.is(expectedDefinition));
        Mockito.verify(property, Mockito.times(2)).getDefinition();
        Mockito.verifyNoMoreInteractions(property);
    }
}
