package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped StructureDefinition carries a name ---
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("PatientSnapshot");

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        Optional<String> name = accessor.getName();

        assertTrue("getName() should return a present Optional when the name is set", name.isPresent());
        assertEquals("PatientSnapshot", name.get());
        assertThat(name, Matchers.equalTo(Optional.of("PatientSnapshot")));

        // --- case 2: the wrapped StructureDefinition has no name ---
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();

        StructureDefinitionAccessorR4 unnamedAccessor =
                new StructureDefinitionAccessorR4(cache, unnamedStructureDefinition);

        Optional<String> emptyName = unnamedAccessor.getName();

        assertFalse("getName() should return an empty Optional when no name is set", emptyName.isPresent());
        assertThat(emptyName, Matchers.equalTo(Optional.<String>empty()));
    }
}
