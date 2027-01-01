package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.Concept;
import java.util.Optional;

public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_SBTest {

    @Test
    public void testGetDisplay() {
        // Case 1: the underlying concept has a display -> Optional contains it.
        Concept conceptWithDisplay = Mockito.mock(Concept.class);
        Mockito.when(conceptWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(conceptWithDisplay.getDisplay()).thenReturn("Example Display");

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(conceptWithDisplay);

        Optional<String> result = accessor.getDisplay();
        assertTrue(result.isPresent());
        assertEquals("Example Display", result.get());

        // Case 2: the underlying concept has no display -> empty Optional.
        Concept conceptWithoutDisplay = Mockito.mock(Concept.class);
        Mockito.when(conceptWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptDefinitionComponentAccessorR4B accessorEmpty =
                new ConceptDefinitionComponentAccessorR4B(conceptWithoutDisplay);

        Optional<String> emptyResult = accessorEmpty.getDisplay();
        assertFalse(emptyResult.isPresent());
    }
}
