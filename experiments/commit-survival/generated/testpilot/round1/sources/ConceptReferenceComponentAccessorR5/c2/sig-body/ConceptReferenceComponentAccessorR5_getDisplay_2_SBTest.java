package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import org.hl7.fhir.r5.model.ConceptReference;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptReferenceComponentAccessorR5_getDisplay_2_SBTest {

    @Test
    public void testGetDisplay() {
        // given: a component that carries a display
        final ConceptReference componentWithDisplay = Mockito.mock(ConceptReference.class);
        Mockito.when(componentWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(componentWithDisplay.getDisplay()).thenReturn("Example display");

        final ConceptReferenceComponentAccessorR5 accessorWithDisplay =
                new ConceptReferenceComponentAccessorR5(componentWithDisplay);

        // when
        final Optional<String> display = accessorWithDisplay.getDisplay();

        // then
        assertTrue(display.isPresent());
        assertEquals("Example display", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("Example display")));

        // given: a component that does not carry a display
        final ConceptReference componentWithoutDisplay = Mockito.mock(ConceptReference.class);
        Mockito.when(componentWithoutDisplay.hasDisplay()).thenReturn(false);

        final ConceptReferenceComponentAccessorR5 accessorWithoutDisplay =
                new ConceptReferenceComponentAccessorR5(componentWithoutDisplay);

        // when
        final Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        // then
        assertFalse(emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }
}
