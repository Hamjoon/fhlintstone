package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Optional;

public class StructureDefinitionAccessorR4B_getBaseDefinition_5_SBTest {

    @Test
    public void testGetBaseDefinition() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Case 1: a base definition is present -> Optional containing its value.
        StructureDefinition withBase = new StructureDefinition();
        withBase.setBaseDefinition("StructureDefinition/my-base");

        StructureDefinitionAccessorR4B accessorWithBase =
                new StructureDefinitionAccessorR4B(cache, withBase);

        Optional<String> present = accessorWithBase.getBaseDefinition();
        assertNotNull(present);
        assertTrue(present.isPresent());
        assertEquals("StructureDefinition/my-base", present.get());

        // Case 2: no base definition is present -> Optional.empty().
        StructureDefinition withoutBase = new StructureDefinition();

        StructureDefinitionAccessorR4B accessorWithoutBase =
                new StructureDefinitionAccessorR4B(cache, withoutBase);

        Optional<String> empty = accessorWithoutBase.getBaseDefinition();
        assertNotNull(empty);
        assertFalse(empty.isPresent());
    }
}
