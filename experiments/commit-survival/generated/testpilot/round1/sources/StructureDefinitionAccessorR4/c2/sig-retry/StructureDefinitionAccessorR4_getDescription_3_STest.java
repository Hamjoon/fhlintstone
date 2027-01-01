// Use this package and copy the imports your test needs.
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
// public Optional<String> getDescription()
public class StructureDefinitionAccessorR4_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        final String expectedDescription = "This is a test description.";

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDescription(expectedDescription);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, structureDefinition);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("A defined description must be present", description.isPresent());
        assertEquals(expectedDescription, description.get());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));

        // Without a description the accessor must report an empty Optional instead of null.
        StructureDefinition withoutDescription = new StructureDefinition();
        StructureDefinitionAccessorR4 emptyAccessor = new StructureDefinitionAccessorR4(cache, withoutDescription);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertFalse("No description set -> empty Optional", emptyDescription.isPresent());
    }
}
