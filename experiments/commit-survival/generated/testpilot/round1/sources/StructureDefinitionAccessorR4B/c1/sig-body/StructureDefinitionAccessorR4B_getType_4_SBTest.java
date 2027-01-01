package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getType()
public class StructureDefinitionAccessorR4B_getType_4_SBTest {

    @Test
    public void testGetType() {
        // --- case 1: the wrapped StructureDefinition carries a type ---------------
        org.hl7.fhir.r4.model.StructureDefinition structureDefinition =
                new org.hl7.fhir.r4.model.StructureDefinition();
        structureDefinition.setType("Patient");
        assertTrue(structureDefinition.hasType());

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(structureDefinition);

        Optional<String> type = accessor.getType();

        assertTrue("getType() must return a present Optional when a type exists",
                type.isPresent());
        assertEquals("Patient", type.get());
        assertThat(type, Matchers.equalTo(Optional.of("Patient")));

        // --- case 2: the wrapped StructureDefinition has no type ------------------
        org.hl7.fhir.r4.model.StructureDefinition withoutType =
                new org.hl7.fhir.r4.model.StructureDefinition();
        assertFalse(withoutType.hasType());

        StructureDefinitionAccessorR4B emptyAccessor =
                new StructureDefinitionAccessorR4B(withoutType);

        Optional<String> emptyType = emptyAccessor.getType();

        assertFalse("getType() must return an empty Optional when no type exists",
                emptyType.isPresent());
        assertThat(emptyType, Matchers.equalTo(Optional.<String>empty()));
        assertEquals(Optional.empty(), emptyType);
    }
}
