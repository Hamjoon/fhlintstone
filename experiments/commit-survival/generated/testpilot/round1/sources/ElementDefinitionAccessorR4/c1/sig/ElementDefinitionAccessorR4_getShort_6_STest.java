package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4_getShort_6_STest {

    @Test
    public void testGetShort() {
        // given
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.id");
        elementDefinition.setShort("Simple Value One");

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(elementDefinition);

        // when
        Optional<String> shortValue = accessor.getShort();

        // then
        assertNotNull("getShort() must never return null", shortValue);
        assertTrue("getShort() must return a value when the short element is set", shortValue.isPresent());
        assertEquals("Simple Value One", shortValue.get());
    }
}
