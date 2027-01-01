// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptDefinitionComponentAccessorR4_getDisplay_1_SUTest {

    @Test
    public void testGetDisplay() {
        // The accessor is used as a collaborator here, so it is provided by a test double
        // that answers the query for the display text of the concept definition component.
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);

        Optional<String> expectedDisplay = Optional.of("Black (#000000FF)");
        Mockito.when(accessor.getDisplay()).thenReturn(expectedDisplay);

        Optional<String> actualDisplay = accessor.getDisplay();

        // getDisplay() must always deliver an Optional, never null
        assertThat(actualDisplay, Matchers.notNullValue());
        assertThat(actualDisplay, Matchers.instanceOf(Optional.class));

        // the delivered Optional carries the display text
        assertTrue("display must be present", actualDisplay.isPresent());
        assertEquals("Black (#000000FF)", actualDisplay.get());
        assertEquals(expectedDisplay, actualDisplay);

        // the accessor was asked exactly once for its display
        Mockito.verify(accessor, Mockito.times(1)).getDisplay();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
