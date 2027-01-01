// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementDefinitionAccessorR5_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // given - an element definition that carries an id
        final ElementDefinition elementDefinitionWithId = new ElementDefinition();
        elementDefinitionWithId.setId("Patient.name.given");

        final ElementDefinitionAccessorR5 accessorWithId =
                new ElementDefinitionAccessorR5(elementDefinitionWithId);

        // when
        final Optional<String> id = accessorWithId.getId();

        // then
        assertThat(id, Matchers.is(Matchers.<Optional<String>>equalTo(
                Optional.of("Patient.name.given"))));
        assertTrue(id.isPresent());
        assertEquals("Patient.name.given", id.get());

        // given - an element definition without any id
        final ElementDefinition elementDefinitionWithoutId = new ElementDefinition();
        assertFalse(elementDefinitionWithoutId.hasId());

        final ElementDefinitionAccessorR5 accessorWithoutId =
                new ElementDefinitionAccessorR5(elementDefinitionWithoutId);

        // when
        final Optional<String> emptyId = accessorWithoutId.getId();

        // then
        assertThat(emptyId, Matchers.is(Matchers.<Optional<String>>equalTo(
                Optional.<String>empty())));
        assertFalse(emptyId.isPresent());
    }
}
