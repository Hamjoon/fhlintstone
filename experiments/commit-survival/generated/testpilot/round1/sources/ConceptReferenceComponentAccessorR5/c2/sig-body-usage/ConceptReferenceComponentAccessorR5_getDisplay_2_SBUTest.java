// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ConceptReference;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR5_getDisplay_2_SBUTest {

    @Test
    public void testGetDisplay() {
        // --- case 1: the wrapped component carries a display -> Optional.of(display) ---
        ConceptReference componentWithDisplay = new ConceptReference();
        componentWithDisplay.setDisplay("Red (#FF0000FF)");

        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(componentWithDisplay);

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("display must be present when the component has a display", display.isPresent());
        assertThat(display.get(), Matchers.equalTo("Red (#FF0000FF)"));
        assertThat(display, Matchers.equalTo(Optional.of("Red (#FF0000FF)")));

        // --- case 2: the wrapped component has no display -> Optional.empty() ---
        ConceptReference componentWithoutDisplay = new ConceptReference();
        assertFalse("precondition: no display set", componentWithoutDisplay.hasDisplay());

        ConceptReferenceComponentAccessorR5 emptyAccessor =
                new ConceptReferenceComponentAccessorR5(componentWithoutDisplay);

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("display must be absent when the component has no display", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }
}
