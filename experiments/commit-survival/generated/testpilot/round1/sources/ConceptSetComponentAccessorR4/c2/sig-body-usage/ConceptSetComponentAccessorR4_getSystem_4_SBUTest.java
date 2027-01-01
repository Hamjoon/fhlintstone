package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ConceptSetComponent;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConceptSetComponentAccessorR4_getSystem_4_SBUTest {

    @Test
    public void testGetSystem() {
        // case 1: the wrapped component carries a system -> Optional.of(system)
        String expectedSystem = "http://terminology.hl7.org/CodeSystem/data-absent-reason";

        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(expectedSystem);

        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(component);

        Optional<String> result = accessor.getSystem();
        assertNotNull("getSystem() must never return null", result);
        assertTrue("getSystem() must be present when the component has a system", result.isPresent());
        assertEquals(expectedSystem, result.get());

        // the value must be taken over unchanged from the wrapped component
        assertEquals(component.getSystem(), accessor.getSystem().orElse(null));

        // case 2: the wrapped component has no system -> Optional.empty()
        ConceptSetComponent emptyComponent = new ConceptSetComponent();
        ConceptSetComponentAccessorR4 emptyAccessor = new ConceptSetComponentAccessorR4(emptyComponent);

        Optional<String> emptyResult = emptyAccessor.getSystem();
        assertNotNull("getSystem() must never return null", emptyResult);
        assertFalse("getSystem() must be empty when the component has no system", emptyResult.isPresent());
    }
}
