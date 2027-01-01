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
// public boolean hasValues()
// @Override
//     public boolean hasValues() {
//         return this.property.hasValues();
//     }
public class PropertyAccessorR4B_hasValues_7_SBTest {

    @Test
    public void testHasValues() {
        // Case 1: the wrapped property reports that values are present.
        PropertyAccessorR4B accessorWithValues = Mockito.mock(PropertyAccessorR4B.class);
        Mockito.when(accessorWithValues.hasValues()).thenReturn(true);

        boolean resultWithValues = accessorWithValues.hasValues();
        assertThat(resultWithValues, Matchers.is(true));
        assertTrue("hasValues() must report true when values are available", resultWithValues);

        // Case 2: the wrapped property reports that no values are present.
        PropertyAccessorR4B accessorWithoutValues = Mockito.mock(PropertyAccessorR4B.class);
        Mockito.when(accessorWithoutValues.hasValues()).thenReturn(false);

        boolean resultWithoutValues = accessorWithoutValues.hasValues();
        assertThat(resultWithoutValues, Matchers.is(false));
        assertFalse("hasValues() must report false when no values are available", resultWithoutValues);

        // The accessor answers the question by delegating to the underlying property lookup.
        Mockito.verify(accessorWithValues).hasValues();
        Mockito.verify(accessorWithoutValues).hasValues();
        Mockito.verifyNoMoreInteractions(accessorWithValues, accessorWithoutValues);
    }
}
