package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeableConcept;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_SBUTest {

    @Test
    public void testGetDisplay() {
        // A concept that carries a display text -> getDisplay() must return it.
        CodeableConcept conceptWithDisplay = new CodeableConcept();
        conceptWithDisplay.setDisplay("White (#FFFFFFFF)");

        ConceptDefinitionComponentAccessorR4B accessorWithDisplay =
                new ConceptDefinitionComponentAccessorR4B(conceptWithDisplay);

        Optional<String> display = accessorWithDisplay.getDisplay();
        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must be present when the concept has a display", display.isPresent());
        assertEquals("White (#FFFFFFFF)", display.get());

        // A concept without any display text -> getDisplay() must return an empty Optional.
        CodeableConcept conceptWithoutDisplay = new CodeableConcept();

        ConceptDefinitionComponentAccessorR4B accessorWithoutDisplay =
                new ConceptDefinitionComponentAccessorR4B(conceptWithoutDisplay);

        Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();
        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("getDisplay() must be empty when the concept has no display", emptyDisplay.isPresent());
    }
}
