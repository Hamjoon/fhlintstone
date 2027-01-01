// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getDescription()
public class StructureDefinitionAccessorR4B_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // given
        String expectedDescription = "Logical definition of a patient related resource.";

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDescription(expectedDescription);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(accessorCache, structureDefinition);

        // when
        Optional<String> description = accessor.getDescription();

        // then
        assertNotNull("getDescription() must never return null", description);
        assertTrue("A set description must be wrapped in an Optional", description.isPresent());
        assertEquals(expectedDescription, description.get());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));
    }
}
