// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.elementDefinition.hasId()) {
//             return Optional.of(this.elementDefinition.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getId_1_SBTest {

    @Test
    public void testGetId() {
        // case 1: the wrapped element definition carries an id -> Optional.of(id)
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition-0");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(accessorCache, elementDefinition);

        assertTrue("getId() must return a present Optional", accessor.getId().isPresent());
        assertEquals("ElementDefinition-0", accessor.getId().get());
        assertThat(accessor.getId(), Matchers.equalTo(Optional.of("ElementDefinition-0")));

        // case 2: the wrapped element definition has no id -> Optional.empty()
        ElementDefinition elementDefinitionWithoutId = new ElementDefinition();
        assertFalse(elementDefinitionWithoutId.hasId());

        IAccessorCache accessorCacheWithoutId = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR5 accessorWithoutId =
                new ElementDefinitionAccessorR5(accessorCacheWithoutId, elementDefinitionWithoutId);

        assertNotNull(accessorWithoutId.getId());
        assertFalse("getId() must be empty when the element definition has no id",
                accessorWithoutId.getId().isPresent());
        assertThat(accessorWithoutId.getId(), Matchers.equalTo(Optional.empty()));
    }
}
