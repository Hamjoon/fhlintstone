// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getDescription()
public class StructureDefinitionAccessorR5_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // given a mocked R5 StructureDefinition carrying a description
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        final String expectedDescription = "Logical definition of a medication request.";
        Mockito.when(structureDefinition.getDescription()).thenReturn(expectedDescription);

        // given an accessor cache required by the accessor's constructor
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // when the accessor is created for that resource
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(accessorCache, structureDefinition);

        // then the description is exposed as a present Optional
        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("description must be present", description.isPresent());
        assertEquals(expectedDescription, description.get());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));

        // the accessor delegates to the wrapped resource
        Mockito.verify(structureDefinition).getDescription();
    }
}
