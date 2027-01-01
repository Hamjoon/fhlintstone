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
// @Override
//     public String getName() {
//         return this.property.getName();
//     }
public class PropertyAccessorR4_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Given: a property whose name is known
        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getName()).thenReturn("samplePropertyName");

        // When: the accessor is created with that property
        PropertyAccessorR4 accessor = new PropertyAccessorR4(property);

        // Then: getName() delegates to the wrapped property
        assertNotNull(accessor);
        assertEquals("samplePropertyName", accessor.getName());
        assertThat(accessor.getName(), Matchers.is("samplePropertyName"));

        // And: the result reflects changes of the underlying property
        Mockito.when(property.getName()).thenReturn("anotherPropertyName");
        assertEquals("anotherPropertyName", accessor.getName());

        Mockito.verify(property, Mockito.atLeastOnce()).getName();
    }
}
