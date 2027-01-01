package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ConceptDefinitionComponent;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SBUTest {

    @Test
    public void testGetDisplay() {
        // --- case 1: the wrapped component carries a display -------------------
        ConceptDefinitionComponent conceptWithDisplay = Mockito.mock(ConceptDefinitionComponent.class);
        Mockito.when(conceptWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(conceptWithDisplay.getDisplay()).thenReturn("White (#FFFFFFFF)");

        ConceptDefinitionComponentAccessorR5 accessorWithDisplay =
                new ConceptDefinitionComponentAccessorR5(conceptWithDisplay, Mockito.mock(IAccessorCache.class));

        Optional<String> display = accessorWithDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("a present display must be wrapped in an Optional", display.isPresent());
        assertEquals("White (#FFFFFFFF)", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("White (#FFFFFFFF)")));

        // --- case 2: the wrapped component has no display ----------------------
        ConceptDefinitionComponent conceptWithoutDisplay = Mockito.mock(ConceptDefinitionComponent.class);
        Mockito.when(conceptWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptDefinitionComponentAccessorR5 accessorWithoutDisplay =
                new ConceptDefinitionComponentAccessorR5(conceptWithoutDisplay, Mockito.mock(IAccessorCache.class));

        Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("an absent display must result in an empty Optional", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.is(Optional.empty()));

        // the accessor must simply delegate to the wrapped component
        Mockito.verify(conceptWithDisplay).hasDisplay();
        Mockito.verify(conceptWithDisplay).getDisplay();
        Mockito.verify(conceptWithoutDisplay).hasDisplay();
        Mockito.verify(conceptWithoutDisplay, Mockito.never()).getDisplay();
    }
}
