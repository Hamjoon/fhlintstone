// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementDefinitionAccessorR5#getId()}.
 */
public class ElementDefinitionAccessorR5_getId_1_SBUTest {

    @Test
    public void testGetId() {
        // given
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final ElementDefinition definitionWithId = Mockito.mock(ElementDefinition.class);
        Mockito.when(definitionWithId.hasId()).thenReturn(Boolean.TRUE);
        Mockito.when(definitionWithId.getId()).thenReturn("StructureDefinition.url");

        final ElementDefinition definitionWithoutId = Mockito.mock(ElementDefinition.class);
        Mockito.when(definitionWithoutId.hasId()).thenReturn(Boolean.FALSE);

        // the accessor expects the cache first and the wrapped element second
        final ElementDefinitionAccessorR5 accessorWithId =
                new ElementDefinitionAccessorR5(cache, definitionWithId);
        final ElementDefinitionAccessorR5 accessorWithoutId =
                new ElementDefinitionAccessorR5(cache, definitionWithoutId);

        // when / then - an existing id is wrapped into an Optional
        final Optional<String> id = accessorWithId.getId();
        assertThat(id, Matchers.notNullValue());
        assertThat(id.isPresent(), Matchers.is(Boolean.TRUE));
        assertThat(id.get(), Matchers.equalTo("StructureDefinition.url"));
        assertThat(id, Matchers.equalTo(Optional.of("StructureDefinition.url")));

        // when / then - a missing id results in an empty Optional
        final Optional<String> noId = accessorWithoutId.getId();
        assertThat(noId, Matchers.notNullValue());
        assertThat(noId.isPresent(), Matchers.is(Boolean.FALSE));
        assertThat(noId, Matchers.equalTo(Optional.<String>empty()));
        assertEquals(Optional.empty(), noId);

        // the raw id must not be requested while the element reports no id
        Mockito.verify(definitionWithoutId, Mockito.never()).getId();
        Mockito.verify(definitionWithId, Mockito.times(1)).getId();
    }
}
