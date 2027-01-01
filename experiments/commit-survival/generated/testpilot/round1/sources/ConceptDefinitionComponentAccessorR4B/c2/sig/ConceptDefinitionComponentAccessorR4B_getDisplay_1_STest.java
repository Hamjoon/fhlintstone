// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public Optional<String> getDisplay()
public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_STest {

    @Test
    public void testGetDisplay() {
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class);

        // 1) a display text is available -> it must be returned as a present Optional
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of("Myocardial infarction"));

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("the display must be present", display.isPresent());
        assertThat(display.get(), Matchers.is(Matchers.equalTo("Myocardial infarction")));

        // 2) no display text is available -> an empty Optional must be returned
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.empty());

        Optional<String> emptyDisplay = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("a missing display must be reported as an empty Optional",
                emptyDisplay.isPresent());

        // the accessor method has been queried exactly twice
        Mockito.verify(accessor, Mockito.times(2)).getDisplay();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
