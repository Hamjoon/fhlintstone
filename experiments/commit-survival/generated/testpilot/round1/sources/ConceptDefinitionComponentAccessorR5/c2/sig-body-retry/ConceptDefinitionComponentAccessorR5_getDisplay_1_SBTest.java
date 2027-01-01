// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SBTest {

    @Test
    public void testGetDisplay() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the concept carries a display -> Optional.of(display) ---
        ValueSet.ConceptDefinitionComponent conceptWithDisplay = new ValueSet.ConceptDefinitionComponent();
        conceptWithDisplay.setDisplay("Sample concept display");

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(conceptWithDisplay, cache);

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null.", display);
        assertTrue("A display must be returned when the concept has one.", display.isPresent());
        assertThat(display.get(), Matchers.is("Sample concept display"));

        // --- case 2: the concept has no display -> Optional.empty() ---
        ValueSet.ConceptDefinitionComponent conceptWithoutDisplay = new ValueSet.ConceptDefinitionComponent();

        ConceptDefinitionComponentAccessorR5 emptyAccessor =
                new ConceptDefinitionComponentAccessorR5(conceptWithoutDisplay, cache);

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null.", emptyDisplay);
        assertFalse("No display must be returned when the concept has none.", emptyDisplay.isPresent());
        assertEquals(Optional.empty(), emptyDisplay);
    }
}
