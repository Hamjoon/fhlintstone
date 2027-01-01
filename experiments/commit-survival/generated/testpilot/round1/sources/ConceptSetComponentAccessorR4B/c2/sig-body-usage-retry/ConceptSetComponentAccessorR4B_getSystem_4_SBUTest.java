// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;

public class ConceptSetComponentAccessorR4B_getSystem_4_SBUTest {

    @Test
    public void testGetSystem() {
        final String expectedSystem = "http://terminology.hl7.org/CodeSystem/data-absent-reason";

        // component carries a system -> the accessor must expose it
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem(expectedSystem);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(component);

        Optional<String> actualSystem = accessor.getSystem();
        assertNotNull("getSystem() must never return null", actualSystem);
        assertTrue("getSystem() must be present when the component has a system", actualSystem.isPresent());
        assertEquals(expectedSystem, actualSystem.get());

        // component without a system -> the accessor must report an empty optional
        ValueSet.ConceptSetComponent emptyComponent = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR4B emptyAccessor = new ConceptSetComponentAccessorR4B(emptyComponent);

        Optional<String> emptyResult = emptyAccessor.getSystem();
        assertNotNull("getSystem() must never return null", emptyResult);
        assertFalse("getSystem() must be empty when the component has no system", emptyResult.isPresent());
    }
}
