// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.structureDefinition.hasDescription()) {
//             return Optional.of(this.structureDefinition.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        // given a structure definition that carries a description
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDescription("Logical definition of the structure.");

        // the accessor requires an IAccessorCache as first constructor argument;
        // it is not used by getDescription(), therefore a null cache is sufficient here
        final StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(null, structureDefinition);

        // when / then the description is returned as a present optional
        assertTrue("The description should be present.", accessor.getDescription().isPresent());
        assertEquals(Optional.of("Logical definition of the structure."), accessor.getDescription());
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.of("Logical definition of the structure.")));

        // given a structure definition without any description
        final StructureDefinition emptyStructureDefinition = new StructureDefinition();
        final StructureDefinitionAccessorR5 emptyAccessor =
                new StructureDefinitionAccessorR5(null, emptyStructureDefinition);

        // when / then an empty optional is returned
        assertFalse("The description should not be present.", emptyAccessor.getDescription().isPresent());
        assertThat(emptyAccessor.getDescription(), Matchers.equalTo(Optional.<String>empty()));
        assertEquals(Optional.empty(), emptyAccessor.getDescription());
    }
}
