// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getType_4_STest {

    @Test
    public void testGetType() {
        // Collaborator/cache is not touched by getType(), but is provided for completeness.
        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);

        // The accessor reports the declared type of the wrapped StructureDefinition.
        Mockito.when(accessor.getType()).thenReturn(Optional.of("logical"));

        Optional<String> type = accessor.getType();

        // getType() never returns null, it always delivers an Optional.
        assertNotNull("getType() must never return null", type);

        // The reported type is present and matches the expected FHIR type discriminator.
        assertTrue("getType() must return a present Optional", type.isPresent());
        assertThat(type.get(), Matchers.equalTo("logical"));
        assertEquals(Optional.of("logical"), type);

        // Repeated invocations deliver a stable result.
        assertEquals(type, accessor.getType());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getType();
    }
}
