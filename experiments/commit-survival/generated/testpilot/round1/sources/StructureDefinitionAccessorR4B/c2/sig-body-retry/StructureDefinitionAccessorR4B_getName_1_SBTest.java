// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.structureDefinition.hasName()) {
//             return Optional.of(this.structureDefinition.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR4B_getName_1_SBTest {

    @Test
    public void testGetName() {
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Case 1: the wrapped StructureDefinition carries a name -> Optional containing that name
        final StructureDefinition namedDefinition = new StructureDefinition();
        namedDefinition.setName("Patient with custom elements");

        final StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(accessorCache, namedDefinition);

        final Optional<String> expectedName = Optional.of("Patient with custom elements");
        assertThat(accessor.getName(), Matchers.equalTo(expectedName));
        assertTrue(accessor.getName().isPresent());
        assertEquals("Patient with custom elements", accessor.getName().get());

        // Case 2: the wrapped StructureDefinition has no name -> Optional.empty()
        final StructureDefinition unnamedDefinition = new StructureDefinition();

        final StructureDefinitionAccessorR4B accessorWithoutName =
                new StructureDefinitionAccessorR4B(accessorCache, unnamedDefinition);

        final Optional<String> expectedEmpty = Optional.empty();
        assertThat(accessorWithoutName.getName(), Matchers.equalTo(expectedEmpty));
        assertFalse(accessorWithoutName.getName().isPresent());
    }
}
