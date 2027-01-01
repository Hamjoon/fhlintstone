// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class StructureDefinitionAccessorR4B_getName_1_SBUTest {

    @Test
    public void testGetName() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Case 1: the wrapped StructureDefinition contains a name -> Optional with that name
        StructureDefinition named = new StructureDefinition();
        named.setName("MyObservation");

        StructureDefinitionAccessorR4B accessorNamed = new StructureDefinitionAccessorR4B(cache, named);

        Optional<String> resultNamed = accessorNamed.getName();
        assertThat(resultNamed, Matchers.not(Matchers.<Optional<String>>nullValue()));
        assertTrue("Expected a present Optional when the StructureDefinition has a name", resultNamed.isPresent());
        assertEquals("MyObservation", resultNamed.get());

        // Case 2: the wrapped StructureDefinition does not contain a name -> empty Optional
        StructureDefinition unnamed = new StructureDefinition();
        assertFalse("Precondition: the StructureDefinition must not have a name", unnamed.hasName());

        StructureDefinitionAccessorR4B accessorUnnamed = new StructureDefinitionAccessorR4B(cache, unnamed);

        Optional<String> resultUnnamed = accessorUnnamed.getName();
        assertThat(resultUnnamed, Matchers.not(Matchers.<Optional<String>>nullValue()));
        assertFalse("Expected an empty Optional when the StructureDefinition has no name", resultUnnamed.isPresent());
    }
}
