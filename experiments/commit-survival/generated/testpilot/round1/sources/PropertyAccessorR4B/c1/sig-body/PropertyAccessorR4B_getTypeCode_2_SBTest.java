package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

public class PropertyAccessorR4B_getTypeCode_2_SBTest {

    @Test
    public void testGetTypeCode() {
        // given - a property whose type code is known
        final String expectedTypeCode = "http://terminology.example.org/CodeSystem/type";

        Property property = Mockito.mock(Property.class);
        Mockito.when(property.getTypeCode()).thenReturn(expectedTypeCode);

        PropertyAccessorR4B accessor = new PropertyAccessorR4B(property);

        // when
        String actualTypeCode = accessor.getTypeCode();

        // then - the accessor simply delegates to the wrapped property
        assertNotNull(actualTypeCode);
        assertEquals(expectedTypeCode, actualTypeCode);
        Mockito.verify(property).getTypeCode();
    }
}
