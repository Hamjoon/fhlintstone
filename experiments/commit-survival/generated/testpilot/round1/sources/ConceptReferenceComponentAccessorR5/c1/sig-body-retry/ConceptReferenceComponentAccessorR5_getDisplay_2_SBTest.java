// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import org.hl7.fhir.r5.model.ConceptReference;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5
// public Optional<String> getDisplay()
// @Override
//     public Optional<String> getDisplay() {
//         if (this.component.hasDisplay()) {
//             return Optional.of(this.component.getDisplay());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR5_getDisplay_2_SBTest {

    @Test
    public void testGetDisplay() {
        // --- case 1: the component carries a display -------------------------
        ConceptReference componentWithDisplay = Mockito.mock(ConceptReference.class);
        Mockito.when(componentWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(componentWithDisplay.getDisplay()).thenReturn("tension-type headache");

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(componentWithDisplay);

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("display must be present when the component has a display", display.isPresent());
        assertEquals("tension-type headache", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("tension-type headache")));

        // --- case 2: the component has no display ----------------------------
        ConceptReference componentWithoutDisplay = Mockito.mock(ConceptReference.class);
        Mockito.when(componentWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptReferenceComponentAccessorR5 emptyAccessor =
                new ConceptReferenceComponentAccessorR5(componentWithoutDisplay);

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("display must be empty when the component has no display", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }
}
