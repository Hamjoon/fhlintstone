// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementDefinitionAccessorR4_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // Given: an ElementDefinition that carries an id
        final var elementDefinitionWithId = new org.hl7.fhir.r4.model.ElementDefinition();
        elementDefinitionWithId.setId("ElementDefinition.id-1");
        elementDefinitionWithId.setPath("Patient.name");

        final var accessorWithId = new ElementDefinitionAccessorR4(null, elementDefinitionWithId);

        // When / Then: the id is exposed as a present Optional
        assertTrue("ElementDefinition with id must report hasId()", elementDefinitionWithId.hasId());
        assertThat(accessorWithId.getId(), Matchers.equalTo(Optional.of("ElementDefinition.id-1")));
        assertEquals(
                "getId() must return exactly the id of the wrapped ElementDefinition",
                elementDefinitionWithId.getId(),
                accessorWithId.getId().orElse(null));

        // And: an ElementDefinition without any id
        final var elementDefinitionWithoutId = new org.hl7.fhir.r4.model.ElementDefinition();
        elementDefinitionWithoutId.setPath("Patient.gender");

        final var accessorWithoutId = new ElementDefinitionAccessorR4(null, elementDefinitionWithoutId);

        // When / Then: an empty Optional is returned instead of null
        assertFalse("ElementDefinition without id must not report hasId()", elementDefinitionWithoutId.hasId());
        assertThat(accessorWithoutId.getId(), Matchers.equalTo(Optional.empty()));
        assertTrue(accessorWithoutId.getId().isEmpty());
    }
}
