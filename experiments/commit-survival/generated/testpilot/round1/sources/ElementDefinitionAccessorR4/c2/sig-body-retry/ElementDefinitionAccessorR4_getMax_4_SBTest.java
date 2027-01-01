package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4_getMax_4_SBTest {

    @Test
    public void testGetMax() {
        // given
        ElementDefinition elementDefinition = new ElementDefinition();
        // the accessor requires an IAccessorCache plus the wrapped ElementDefinition
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(null, elementDefinition);

        // when / then: no max element present -> Optional.empty()
        assertFalse("precondition: elementDefinition must not have a max", elementDefinition.hasMax());
        Optional<String> resultWithoutMax = accessor.getMax();
        assertNotNull("getMax() must never return null", resultWithoutMax);
        assertFalse("getMax() must be empty when the element has no max", resultWithoutMax.isPresent());

        // when: a max value is set
        elementDefinition.setMax("1..*");

        // then: the max value is returned wrapped in an Optional
        assertTrue("precondition: elementDefinition must now have a max", elementDefinition.hasMax());
        Optional<String> resultWithMax = accessor.getMax();
        assertNotNull("getMax() must never return null", resultWithMax);
        assertTrue("getMax() must be present when the element has a max", resultWithMax.isPresent());
        assertEquals("1..*", resultWithMax.get());
        assertEquals(Optional.of("1..*"), resultWithMax);
    }
}
