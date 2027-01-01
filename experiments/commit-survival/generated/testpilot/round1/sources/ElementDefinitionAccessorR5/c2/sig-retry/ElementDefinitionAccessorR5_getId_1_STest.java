// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getId()
public class ElementDefinitionAccessorR5_getId_1_STest {

    @Test
    public void testGetId() {
        // Arrange: a stand-in for the accessor whose id is set.
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);
        Mockito.when(accessor.getId()).thenReturn(Optional.of("ElementDefinition.id"));

        // Act
        Optional<String> id = accessor.getId();

        // Assert: the accessor never returns null, but an Optional carrying the id.
        assertNotNull("getId() must never return null", id);
        assertTrue("The id should be present", id.isPresent());
        assertEquals("ElementDefinition.id", id.get());
        assertThat(id, Matchers.equalTo(Optional.of("ElementDefinition.id")));

        // Act + Assert: an element without an id is reported as an empty Optional.
        Mockito.when(accessor.getId()).thenReturn(Optional.<String>empty());

        Optional<String> noId = accessor.getId();

        assertNotNull("getId() must never return null", noId);
        assertFalse("The id should not be present", noId.isPresent());
        assertThat(noId, Matchers.equalTo(Optional.<String>empty()));

        Mockito.verify(accessor, Mockito.times(2)).getId();
    }
}
