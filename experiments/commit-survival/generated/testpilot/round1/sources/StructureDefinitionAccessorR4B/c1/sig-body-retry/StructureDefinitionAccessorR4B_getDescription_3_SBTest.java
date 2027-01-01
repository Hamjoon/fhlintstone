package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.mock;

public class StructureDefinitionAccessorR4B_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        // Case 1: the wrapped StructureDefinition carries a description
        StructureDefinition described = new StructureDefinition();
        described.setDescription("A short human readable description.");

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(described, mock(IAccessorCache.class));

        Optional<String> description = accessor.getDescription();

        assertThat(description, is(notNullValue()));
        assertTrue("description should be present", description.isPresent());
        assertEquals("A short human readable description.", description.get());

        // Case 2: the wrapped StructureDefinition has no description at all
        StructureDefinition undescribed = new StructureDefinition();

        StructureDefinitionAccessorR4B emptyAccessor =
                new StructureDefinitionAccessorR4B(undescribed, mock(IAccessorCache.class));

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertThat(emptyDescription, is(notNullValue()));
        assertFalse("description should be absent", emptyDescription.isPresent());
        assertEquals(Optional.empty(), emptyDescription);
    }
}
