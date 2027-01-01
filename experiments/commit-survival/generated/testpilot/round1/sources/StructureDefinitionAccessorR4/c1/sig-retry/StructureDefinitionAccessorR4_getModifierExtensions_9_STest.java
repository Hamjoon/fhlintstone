package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
public class StructureDefinitionAccessorR4_getModifierExtensions_9_STest {

    @Test
    public void testGetModifierExtensions() {
        // given - a structure definition that carries no extensions at all
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("test-structure");

        // the accessor cache is only used for resolving referenced resources,
        // therefore a plain mock is sufficient here
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // the accessor takes the cache first and the wrapped resource second
        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(accessorCache, structureDefinition);

        // when
        int modifierExtensionCount = accessor.getModifierExtensions().size();

        // then - the result must never be null and, without any extension declared
        // on the structure definition, no modifier extensions can be reported
        assertNotNull(accessor.getModifierExtensions());
        assertEquals(0, modifierExtensionCount);
        assertTrue(accessor.getModifierExtensions().isEmpty());
    }
}
