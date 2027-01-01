// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.structureDefinition.hasName()) {
//             return Optional.of(this.structureDefinition.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getName_1_SBTest {

    @Test
    public void testGetName() {
        // --- case 1: the wrapped StructureDefinition carries a name ---
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        org.hl7.fhir.r5.model.StructureDefinition namedStructureDefinition =
                Mockito.mock(org.hl7.fhir.r5.model.StructureDefinition.class);
        Mockito.when(namedStructureDefinition.hasName()).thenReturn(true);
        Mockito.when(namedStructureDefinition.getName()).thenReturn("MyPatientProfile");

        StructureDefinitionAccessorR5 accessorWithName =
                new StructureDefinitionAccessorR5(cache, namedStructureDefinition);

        Optional<String> resultWithName = accessorWithName.getName();
        assertThat(resultWithName.isPresent(), Matchers.is(true));
        assertThat(resultWithName, Matchers.equalTo(Optional.of("MyPatientProfile")));
        assertThat(resultWithName.get(), Matchers.equalTo("MyPatientProfile"));

        // --- case 2: the wrapped StructureDefinition has no name ---
        IAccessorCache cache2 = Mockito.mock(IAccessorCache.class);

        org.hl7.fhir.r5.model.StructureDefinition unnamedStructureDefinition =
                Mockito.mock(org.hl7.fhir.r5.model.StructureDefinition.class);
        Mockito.when(unnamedStructureDefinition.hasName()).thenReturn(false);

        StructureDefinitionAccessorR5 accessorWithoutName =
                new StructureDefinitionAccessorR5(cache2, unnamedStructureDefinition);

        Optional<String> resultWithoutName = accessorWithoutName.getName();
        assertThat(resultWithoutName.isPresent(), Matchers.is(false));
        assertThat(resultWithoutName, Matchers.equalTo(Optional.empty()));
        assertThat(resultWithoutName, Matchers.is(Optional.empty()));
    }
}
