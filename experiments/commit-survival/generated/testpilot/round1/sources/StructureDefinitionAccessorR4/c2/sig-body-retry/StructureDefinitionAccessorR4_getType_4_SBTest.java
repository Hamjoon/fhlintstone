package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getType()
// @Override
//     public Optional<String> getType() {
//         if (this.structureDefinition.hasType()) {
//             return Optional.of(this.structureDefinition.getType());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR4_getType_4_SBTest {

    @Test
    public void testGetType() {
        StructureDefinition structureDefinition = new StructureDefinition();
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(accessorCache, structureDefinition);

        // Case 1: no "type" element present -> Optional.empty()
        assertFalse(structureDefinition.hasType());
        Optional<String> resultWithoutType = accessor.getType();
        assertNotNull(resultWithoutType);
        assertThat(resultWithoutType, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(resultWithoutType.isPresent());

        // Case 2: "type" element present -> Optional containing the type value
        structureDefinition.setType("Patient");
        assertTrue(structureDefinition.hasType());
        Optional<String> resultWithType = accessor.getType();
        assertNotNull(resultWithType);
        assertThat(resultWithType, Matchers.equalTo(Optional.<String>of("Patient")));
        assertTrue(resultWithType.isPresent());
        assertEquals("Patient", resultWithType.get());
    }
}
