// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.structureDefinition.hasName()) {
//             return Optional.of(this.structureDefinition.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR4_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Case 1: the wrapped StructureDefinition carries a name -> Optional must contain it
        StructureDefinition namedDefinition = new StructureDefinition();
        namedDefinition.setName("MyStructuredDefinition");

        IAccessorCache cacheForNamed = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR4 namedAccessor =
                new StructureDefinitionAccessorR4(cacheForNamed, namedDefinition);

        Optional<String> namedResult = namedAccessor.getName();

        assertThat(namedResult, Matchers.not(Matchers.nullValue()));
        assertTrue("getName() should return a present Optional when a name exists", namedResult.isPresent());
        assertEquals("MyStructuredDefinition", namedResult.get());

        // Case 2: the wrapped StructureDefinition has no name -> Optional must be empty
        StructureDefinition unnamedDefinition = new StructureDefinition();

        IAccessorCache cacheForUnnamed = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR4 unnamedAccessor =
                new StructureDefinitionAccessorR4(cacheForUnnamed, unnamedDefinition);

        Optional<String> unnamedResult = unnamedAccessor.getName();

        assertThat(unnamedResult, Matchers.not(Matchers.nullValue()));
        assertFalse("getName() should return an empty Optional when no name exists", unnamedResult.isPresent());
        assertEquals(Optional.empty(), unnamedResult);
        assertThat(unnamedResult, Matchers.is(Optional.empty()));
    }
}
