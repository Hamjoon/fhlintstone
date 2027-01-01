package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeableConcept;

public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_SBTest {

    @Test
    public void testGetDisplay() {
        // Case 1: the concept has a display -> Optional containing the display value
        CodeableConcept.Concept conceptWithDisplay = Mockito.mock(CodeableConcept.Concept.class);
        Mockito.when(conceptWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(conceptWithDisplay.getDisplay()).thenReturn("Example Display");

        ConceptDefinitionComponentAccessorR4B accessorWithDisplay =
                new ConceptDefinitionComponentAccessorR4B(conceptWithDisplay);

        Optional<String> display = accessorWithDisplay.getDisplay();

        assertTrue(display.isPresent());
        assertThat(display.get(), Matchers.equalTo("Example Display"));

        // Case 2: the concept has no display -> empty Optional
        CodeableConcept.Concept conceptWithoutDisplay = Mockito.mock(CodeableConcept.Concept.class);
        Mockito.when(conceptWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptDefinitionComponentAccessorR4B accessorWithoutDisplay =
                new ConceptDefinitionComponentAccessorR4B(conceptWithoutDisplay);

        Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        assertFalse(emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.empty()));
    }
}
