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
// public boolean hasValues()
// @Override
//     public boolean hasValues() {
//         return this.property.hasValues();
//     }
public class PropertyAccessorR4_hasValues_7_SBTest {

    @Test
    public void testHasValues() {
        // A property that reports values -> the accessor must report values as well.
        Property presentProperty = Mockito.mock(Property.class);
        Mockito.when(presentProperty.hasValues()).thenReturn(true);

        PropertyAccessorR4 presentAccessor = new PropertyAccessorR4(presentProperty);
        assertTrue("hasValues() should delegate 'true' from the wrapped property",
                presentAccessor.hasValues());

        // A property without values -> the accessor must report no values.
        Property emptyProperty = Mockito.mock(Property.class);
        Mockito.when(emptyProperty.hasValues()).thenReturn(false);

        PropertyAccessorR4 emptyAccessor = new PropertyAccessorR4(emptyProperty);
        assertFalse("hasValues() should delegate 'false' from the wrapped property",
                emptyAccessor.hasValues());

        // The result always mirrors the wrapped property exactly.
        Mockito.verify(presentProperty, Mockito.atLeastOnce()).hasValues();
        Mockito.verify(emptyProperty, Mockito.atLeastOnce()).hasValues();
    }
}
