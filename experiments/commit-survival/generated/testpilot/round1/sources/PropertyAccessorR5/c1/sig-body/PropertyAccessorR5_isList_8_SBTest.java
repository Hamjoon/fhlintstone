package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link PropertyAccessorR5#isList()}, which simply delegates the
 * "list" information to the wrapped {@link Property}.
 */
public class PropertyAccessorR5_isList_8_SBTest {

    @Mock
    private Property property;

    @InjectMocks
    private PropertyAccessorR5 accessor;

    @Test
    public void testIsList() {
        MockitoAnnotations.initMocks(this);

        // the wrapped property reports a list -> the accessor must report a list
        Mockito.when(property.isList()).thenReturn(true);
        assertTrue("isList() must delegate to the wrapped property", accessor.isList());

        // the wrapped property reports no list -> the accessor must report no list
        Mockito.when(property.isList()).thenReturn(false);
        assertFalse("isList() must delegate to the wrapped property", accessor.isList());

        Mockito.verify(property, Mockito.times(2)).isList();
    }
}
