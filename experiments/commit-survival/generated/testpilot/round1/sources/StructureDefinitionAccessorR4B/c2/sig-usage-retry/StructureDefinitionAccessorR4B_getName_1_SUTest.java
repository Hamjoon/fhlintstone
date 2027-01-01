// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class StructureDefinitionAccessorR4B_getName_1_SUTest {

    @Test
    public void testGetName() {
        // a StructureDefinition that carries a name
        StructureDefinition namedDefinition = new StructureDefinition();
        namedDefinition.setName("ObservationVitalSigns");

        // a StructureDefinition without a name
        StructureDefinition unnamedDefinition = new StructureDefinition();

        // the accessor requires an IAccessorCache in addition to the StructureDefinition
        StructureDefinitionAccessorR4B accessorWithName =
                new StructureDefinitionAccessorR4B(null, namedDefinition);
        StructureDefinitionAccessorR4B accessorWithoutName =
                new StructureDefinitionAccessorR4B(null, unnamedDefinition);

        // getName() must never return null, but always an Optional
        Optional<String> resultWithName = accessorWithName.getName();
        assertThat(resultWithName, is(notNullValue()));
        assertTrue(resultWithName.isPresent());
        assertEquals("ObservationVitalSigns", resultWithName.get());
        assertThat(accessorWithName.getName(), is(Optional.of("ObservationVitalSigns")));

        // repeated calls deliver the same value
        assertEquals(resultWithName, accessorWithName.getName());

        // if no name is set, the Optional stays empty
        Optional<String> resultWithoutName = accessorWithoutName.getName();
        assertThat(resultWithoutName, is(notNullValue()));
        assertFalse(resultWithoutName.isPresent());
        assertThat(accessorWithoutName.getName(), is(Optional.empty()));
    }
}
