package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4B_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        // given: a structure definition that carries a description
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDescription("Detailed description of the structure definition.");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(structureDefinition, accessorCache);

        // when: the description is requested
        Optional<String> description = accessor.getDescription();

        // then: the configured description is returned
        assertTrue("The description should be present.", description.isPresent());
        assertThat(description.get(),
                Matchers.equalTo("Detailed description of the structure definition."));

        // and: a structure definition without a description yields an empty result
        StructureDefinition structureDefinitionWithoutDescription = new StructureDefinition();

        StructureDefinitionAccessorR4B accessorWithoutDescription =
                new StructureDefinitionAccessorR4B(structureDefinitionWithoutDescription, accessorCache);

        Optional<String> emptyDescription = accessorWithoutDescription.getDescription();

        assertFalse("The description should be absent.", emptyDescription.isPresent());
        assertThat(emptyDescription, Matchers.equalTo(Optional.<String>empty()));
    }
}
