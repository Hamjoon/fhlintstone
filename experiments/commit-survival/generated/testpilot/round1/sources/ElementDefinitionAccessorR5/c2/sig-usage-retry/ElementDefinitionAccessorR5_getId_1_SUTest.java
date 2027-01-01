package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR5_getId_1_SUTest {

    @Test
    public void testGetId() {
        // given an element definition that carries an identifier
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition-path-1");

        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        final ElementDefinitionAccessorR5 sut =
                new ElementDefinitionAccessorR5(accessorCache, elementDefinition);

        // when / then the accessor exposes the identifier as an Optional
        final Optional<String> id = sut.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("the identifier must be present", id.isPresent());
        assertEquals("ElementDefinition-path-1", id.get());
        assertThat(id, Matchers.is(Optional.of("ElementDefinition-path-1")));

        // a definition without an identifier results in an empty Optional
        final ElementDefinitionAccessorR5 emptySut =
                new ElementDefinitionAccessorR5(accessorCache, new ElementDefinition());

        final Optional<String> emptyId = emptySut.getId();

        assertNotNull("getId() must never return null", emptyId);
        assertFalse("a missing identifier must be reported as empty", emptyId.isPresent());
        assertThat(emptyId, Matchers.is(Optional.<String>empty()));
    }
}
