// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR5_getTypeCode_2_SBTest {

    @Test
    public void testGetTypeCode() {
        // given: the wrapped property reports a fixed type code
        final String expectedTypeCode = "R5";

        Accessor property = Mockito.mock(Accessor.class);
        Mockito.when(property.getTypeCode()).thenReturn(expectedTypeCode);

        // when: the accessor is created and asked for its type code
        PropertyAccessorR5 accessor = new PropertyAccessorR5(property);
        String actualTypeCode = accessor.getTypeCode();

        // then: the type code is delegated to the wrapped property
        assertNotNull("getTypeCode() must not return null", actualTypeCode);
        assertThat(actualTypeCode, Matchers.is(expectedTypeCode));
        assertEquals(expectedTypeCode, actualTypeCode);

        // and: the underlying property was queried exactly once
        Mockito.verify(property, Mockito.times(1)).getTypeCode();
        Mockito.verifyNoMoreInteractions(property);
    }
}
