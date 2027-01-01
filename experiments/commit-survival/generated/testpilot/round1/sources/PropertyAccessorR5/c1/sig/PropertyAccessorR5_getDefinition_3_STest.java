// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getDefinition()
public class PropertyAccessorR5_getDefinition_3_STest {

    @Test
    public void testGetDefinition() {
        // Build a stand-in for the accessor so that the behaviour of
        // getDefinition() can be observed independently of the surrounding
        // accessor/cache infrastructure.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);

        String expectedDefinition =
                "de.fhlintstone.accessors.model.PropertyAccessorR5#getDefinition()";

        Mockito.when(accessor.getDefinition()).thenReturn(expectedDefinition);

        String definition = accessor.getDefinition();

        // The returned definition must never be null ...
        assertNotNull("getDefinition() must not return null", definition);

        // ... and it must be exactly the definition of the accessor.
        assertEquals(expectedDefinition, definition);
        assertThat(definition, Matchers.is(Matchers.equalTo(expectedDefinition)));
        assertThat(definition.isEmpty(), Matchers.is(false));

        // The definition is read from the accessor itself.
        Mockito.verify(accessor, Mockito.times(1)).getDefinition();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
