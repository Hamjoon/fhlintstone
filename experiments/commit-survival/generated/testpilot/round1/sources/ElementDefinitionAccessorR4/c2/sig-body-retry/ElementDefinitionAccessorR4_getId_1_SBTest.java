// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.elementDefinition.hasId()) {
//             return Optional.of(this.elementDefinition.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getId_1_SBTest {

    @Test
    public void testGetId() {
        // --- case 1: the underlying ElementDefinition has an id -------------------
        org.hl7.fhir.r4.model.ElementDefinition elementDefinition =
                Mockito.mock(org.hl7.fhir.r4.model.ElementDefinition.class);
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        Mockito.when(elementDefinition.hasId()).thenReturn(true);
        Mockito.when(elementDefinition.getId()).thenReturn("ElementDefinition.id");

        ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(accessorCache, elementDefinition);

        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must be present when the ElementDefinition has an id", id.isPresent());
        assertThat(id.get(), Matchers.equalTo("ElementDefinition.id"));
        assertThat(id, Matchers.equalTo(Optional.of("ElementDefinition.id")));

        Mockito.verify(elementDefinition).hasId();
        Mockito.verify(elementDefinition).getId();

        // --- case 2: the underlying ElementDefinition has no id -------------------
        org.hl7.fhir.r4.model.ElementDefinition emptyElementDefinition =
                Mockito.mock(org.hl7.fhir.r4.model.ElementDefinition.class);

        Mockito.when(emptyElementDefinition.hasId()).thenReturn(false);

        ElementDefinitionAccessorR4 emptyAccessor =
                new ElementDefinitionAccessorR4(accessorCache, emptyElementDefinition);

        Optional<String> emptyId = emptyAccessor.getId();

        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must be empty when the ElementDefinition has no id", emptyId.isPresent());
        assertThat(emptyId, Matchers.equalTo(Optional.empty()));

        Mockito.verify(emptyElementDefinition).hasId();
        Mockito.verify(emptyElementDefinition, Mockito.never()).getId();
    }
}
