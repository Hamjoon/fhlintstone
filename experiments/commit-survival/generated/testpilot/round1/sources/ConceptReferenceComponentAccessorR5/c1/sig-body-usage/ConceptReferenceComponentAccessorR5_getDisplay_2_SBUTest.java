// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR5_getDisplay_2_SBUTest {

    @Test
    public void testGetDisplay() {
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped component carries a display -------------------
        final CodeableConcept.Component componentWithDisplay = new CodeableConcept.Component();
        componentWithDisplay.setDisplay("White (#FFFFFFFF)");

        final ConceptReferenceComponentAccessorR5 accessorWithDisplay =
                new ConceptReferenceComponentAccessorR5(componentWithDisplay, accessorCache);

        final Optional<String> displayWithDisplay = accessorWithDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null.", displayWithDisplay);
        assertTrue("A component with a display must yield a present Optional.",
                displayWithDisplay.isPresent());
        assertEquals("White (#FFFFFFFF)", displayWithDisplay.get());
        assertEquals(Optional.of("White (#FFFFFFFF)"), displayWithDisplay);
        assertThat(displayWithDisplay, Matchers.is(Optional.of("White (#FFFFFFFF)")));

        // --- case 2: the wrapped component has no display ----------------------
        final CodeableConcept.Component componentWithoutDisplay = new CodeableConcept.Component();

        final ConceptReferenceComponentAccessorR5 accessorWithoutDisplay =
                new ConceptReferenceComponentAccessorR5(componentWithoutDisplay, accessorCache);

        final Optional<String> displayWithoutDisplay = accessorWithoutDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null.", displayWithoutDisplay);
        assertFalse("A component without a display must yield an empty Optional.",
                displayWithoutDisplay.isPresent());
        assertEquals(Optional.empty(), displayWithoutDisplay);
        assertThat(displayWithoutDisplay, Matchers.is(Optional.empty()));
    }
}
