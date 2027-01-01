// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.ElementDefinition;

import java.util.Optional;

public class ElementDefinitionAccessorR4B_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // given an ElementDefinition that carries an id
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.id");

        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(accessorCache, elementDefinition);

        // when the id is requested
        final Optional<String> id = accessor.getId();

        // then the id is returned as a present Optional
        assertThat(id, Matchers.notNullValue());
        assertThat(id.isPresent(), Matchers.is(true));
        assertThat(id.get(), Matchers.is("ElementDefinition.id"));

        // and an ElementDefinition without an id results in an empty Optional
        final ElementDefinition elementDefinitionWithoutId = new ElementDefinition();
        final ElementDefinitionAccessorR4B accessorWithoutId =
                new ElementDefinitionAccessorR4B(accessorCache, elementDefinitionWithoutId);

        final Optional<String> emptyId = accessorWithoutId.getId();

        assertThat(emptyId, Matchers.notNullValue());
        assertThat(emptyId, Matchers.is(Optional.empty()));
        assertThat(emptyId.isPresent(), Matchers.is(false));
    }
}
