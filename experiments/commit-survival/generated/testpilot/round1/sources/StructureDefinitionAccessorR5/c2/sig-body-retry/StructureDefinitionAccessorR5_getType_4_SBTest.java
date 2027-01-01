// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getType()
// @Override
//     public Optional<String> getType() {
//         if (this.structureDefinition.hasType()) {
//             return Optional.of(this.structureDefinition.getType());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getType_4_SBTest {

    private static final String TYPE_VALUE = "http://hl7.org/fhir/StructureDefinition/patient";

    @Test
    public void testGetType() {
        // --- case 1: the wrapped StructureDefinition carries a type -------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        org.hl7.fhir.r5.model.StructureDefinition structureDefinition =
                new org.hl7.fhir.r5.model.StructureDefinition();
        structureDefinition.setType(TYPE_VALUE);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        Optional<String> type = accessor.getType();

        assertNotNull("getType() must never return null", type);
        assertTrue("a set type must be returned as a present Optional", type.isPresent());
        assertEquals(TYPE_VALUE, type.get());
        assertThat(type, Matchers.is(Matchers.equalTo(Optional.of(TYPE_VALUE))));

        // --- case 2: the wrapped StructureDefinition has no type ----------------------
        org.hl7.fhir.r5.model.StructureDefinition typelessDefinition =
                new org.hl7.fhir.r5.model.StructureDefinition();

        StructureDefinitionAccessorR5 typelessAccessor = new StructureDefinitionAccessorR5(
                Mockito.mock(IAccessorCache.class), typelessDefinition);

        Optional<String> emptyType = typelessAccessor.getType();

        assertNotNull("getType() must never return null", emptyType);
        assertFalse("a missing type must lead to an empty Optional", emptyType.isPresent());
        assertThat(emptyType, Matchers.is(Matchers.<Optional<String>>equalTo(Optional.empty())));
    }
}
