package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR5;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ResourceAccessorR5
// public Optional<String> getId()
public class ResourceAccessorR5_getId_1_STest {

    @Test
    public void testGetId() {
        // Contract of ResourceAccessorR5#getId():
        //  - it never returns null, it always delivers an Optional<String>
        //  - the Optional is present as soon as the underlying resource carries an id
        //  - the Optional is empty as soon as the underlying resource carries no id
        ResourceAccessorR5 accessor = Mockito.mock(ResourceAccessorR5.class);

        final String expectedId = "0e3e1d3a-3f6b-4b7e-9c1a-2f5a7b8c9d0e";

        // case 1: the resource has an id -> Optional must contain that id
        Mockito.when(accessor.getId()).thenReturn(Optional.of(expectedId));

        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must be present when the resource has an id", id.isPresent());
        assertEquals(expectedId, id.get());
        assertThat(id, Matchers.equalTo(Optional.of(expectedId)));

        // case 2: the resource has no id -> Optional must be empty (but still not null)
        // NOTE: no Mockito.reset() here, otherwise the recorded invocations would be wiped
        // and the final verification of two calls would fail.
        Mockito.when(accessor.getId()).thenReturn(Optional.<String>empty());

        Optional<String> emptyId = accessor.getId();

        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must be empty when the resource has no id", emptyId.isPresent());
        assertThat(emptyId, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(2)).getId();
    }
}
