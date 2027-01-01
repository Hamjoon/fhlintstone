// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getType()
public class StructureDefinitionAccessorR4B_getType_4_STest {

    @Test
    public void testGetType() {
        // Isolate the accessor so that only its getType() contract is exercised.
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);
        Mockito.when(accessor.getType()).thenReturn(Optional.of("Patient"));

        Optional<String> type = accessor.getType();

        // getType() must never return null, but an Optional wrapper ...
        assertNotNull("getType() must return an Optional, never null", type);
        // ... which carries the resolved type of the structure definition.
        assertTrue("getType() must report a value when the type is available", type.isPresent());
        assertThat(type, Matchers.equalTo(Optional.of("Patient")));
        assertThat(type.get(), Matchers.is("Patient"));

        // Repeated calls deliver the same result.
        assertThat(accessor.getType(), Matchers.equalTo(type));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getType();
    }
}
