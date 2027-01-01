// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getId()
public class ElementDefinitionAccessorR4_getId_1_SUTest {

    @Test
    public void testGetId() {
        // given an element definition that carries an id
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.id");

        final ElementDefinitionAccessorR4 sut = new ElementDefinitionAccessorR4(elementDefinition);

        // when/then the accessor exposes the id as a present Optional
        assertThat(sut.getId(), Matchers.equalTo(Optional.of("ElementDefinition.id")));

        // given an element definition without an id
        final ElementDefinition emptyElementDefinition = new ElementDefinition();

        final ElementDefinitionAccessorR4 emptySut = new ElementDefinitionAccessorR4(emptyElementDefinition);

        // when/then the accessor signals the missing id with an empty Optional
        assertThat(emptySut.getId(), Matchers.equalTo(Optional.<String>empty()));

        // removing the id afterwards is reflected by the accessor as well
        elementDefinition.setId(null);
        assertThat(sut.getId(), Matchers.equalTo(Optional.<String>empty()));
    }
}
