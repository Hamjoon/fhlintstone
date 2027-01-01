// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StructureDefinitionAccessorR4B_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // given a StructureDefinition that carries a name
        StructureDefinition namedStructureDefinition = new StructureDefinition();
        namedStructureDefinition.setName("VitalSigns");

        // given a StructureDefinition without any name element
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();
        assertFalse(unnamedStructureDefinition.hasName());

        StructureDefinitionAccessorR4B namedAccessor = new StructureDefinitionAccessorR4B(namedStructureDefinition);
        StructureDefinitionAccessorR4B unnamedAccessor = new StructureDefinitionAccessorR4B(unnamedStructureDefinition);

        // when / then the name is wrapped into an Optional
        assertThat(namedAccessor.getName(), Matchers.equalTo(Optional.of("VitalSigns")));
        assertTrue(namedAccessor.getName().isPresent());
        assertEquals("VitalSigns", namedAccessor.getName().get());

        // when / then a missing name results in an empty Optional
        assertThat(unnamedAccessor.getName(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse(unnamedAccessor.getName().isPresent());
    }
}
