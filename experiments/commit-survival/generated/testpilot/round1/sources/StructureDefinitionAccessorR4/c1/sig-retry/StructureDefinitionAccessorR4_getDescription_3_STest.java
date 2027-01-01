// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getDescription()
public class StructureDefinitionAccessorR4_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // given: an accessor cache and a StructureDefinition resource that carries a description
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinition resource = new StructureDefinition();
        resource.setDescription("A short description of the structure definition.");

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, resource);

        // when / then: the description is wrapped into an Optional
        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("getDescription() must return a present value", description.isPresent());
        assertThat(description.get(), Matchers.equalTo("A short description of the structure definition."));
        assertThat(description, Matchers.equalTo(Optional.of("A short description of the structure definition.")));

        // and: a resource without a description results in an empty Optional
        StructureDefinition emptyResource = new StructureDefinition();
        StructureDefinitionAccessorR4 emptyAccessor = new StructureDefinitionAccessorR4(cache, emptyResource);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertThat(emptyDescription, Matchers.equalTo(Optional.empty()));
        assertFalse(emptyDescription.isPresent());
    }
}
