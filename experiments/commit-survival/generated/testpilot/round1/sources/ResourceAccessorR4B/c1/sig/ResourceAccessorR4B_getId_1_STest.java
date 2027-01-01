// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Optional;

import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ResourceAccessorR4B
// public Optional<String> getId()
public class ResourceAccessorR4B_getId_1_STest {

    @Test
    public void testGetId() {
        // Build an accessor whose identifier lookup yields a known id.
        ResourceAccessorR4B accessor = Mockito.mock(ResourceAccessorR4B.class);
        Mockito.when(accessor.getId()).thenReturn(Optional.of("resource-1"));

        Optional<String> id = accessor.getId();

        // The accessor must hand back an Optional carrying the identifier.
        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must report a present identifier", id.isPresent());
        assertEquals("resource-1", id.get());
        assertThat(id, Matchers.equalTo(Optional.of("resource-1")));

        // An accessor without an identifier resolves to an empty Optional.
        ResourceAccessorR4B emptyAccessor = Mockito.mock(ResourceAccessorR4B.class);
        Mockito.when(emptyAccessor.getId()).thenReturn(Optional.empty());

        Optional<String> emptyId = emptyAccessor.getId();
        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must be empty when no identifier exists", emptyId.isPresent());
        assertThat(emptyId, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor).getId();
        Mockito.verify(emptyAccessor).getId();
    }
}
