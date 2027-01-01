// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the structure definition carries a description ---
        String expectedDescription = "Logical definition of a care plan structure.";
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDescription(expectedDescription);

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(structureDefinition, accessorCache);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("A present description must be wrapped in an Optional", description.isPresent());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));
        assertEquals(expectedDescription, description.get());

        // --- case 2: the structure definition has no description ---
        StructureDefinition structureDefinitionWithoutDescription = new StructureDefinition();
        assertFalse(structureDefinitionWithoutDescription.hasDescription());

        StructureDefinitionAccessorR4 accessorWithoutDescription =
                new StructureDefinitionAccessorR4(structureDefinitionWithoutDescription, accessorCache);

        Optional<String> emptyDescription = accessorWithoutDescription.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertFalse("A missing description must result in an empty Optional", emptyDescription.isPresent());
        assertThat(emptyDescription, Matchers.equalTo(Optional.<String>empty()));
    }
}
