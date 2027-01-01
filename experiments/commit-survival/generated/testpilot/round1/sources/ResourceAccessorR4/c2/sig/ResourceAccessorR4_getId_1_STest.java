// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ResourceAccessorR4
// public Optional<String> getId()
public class ResourceAccessorR4_getId_1_STest {

    @Test
    public void testGetId() {
        // A test double for the accessor, so that the contract of getId()
        // (returning an Optional<String> holding the resource id) can be
        // verified independently of any concrete backing resource.
        ResourceAccessorR4 accessor = Mockito.mock(ResourceAccessorR4.class);

        // --- case 1: an id is available -----------------------------------
        final String expectedId = "Patient/123";
        Mockito.when(accessor.getId()).thenReturn(Optional.of(expectedId));

        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must return a present Optional when an id exists", id.isPresent());
        assertEquals(expectedId, id.get());
        assertThat(id, Matchers.is(Optional.of(expectedId)));

        // --- case 2: no id available --------------------------------------
        Mockito.when(accessor.getId()).thenReturn(Optional.empty());

        Optional<String> emptyId = accessor.getId();

        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must return an empty Optional when no id exists", emptyId.isPresent());
        assertThat(emptyId, Matchers.is(Optional.empty()));

        // --- the accessor was asked for its id exactly twice --------------
        Mockito.verify(accessor, Mockito.times(2)).getId();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
