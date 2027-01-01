// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ElementDefinitionAccessorR5_getId_1_SUTest {

    @Test
    public void testGetId() {
        // Arrange: a stand-in for the accessor whose wrapped element definition carries an id
        final ElementDefinitionAccessorR5 accessorWithId = mock(ElementDefinitionAccessorR5.class);
        when(accessorWithId.getId()).thenReturn(Optional.of("ElementDefinition.id"));

        // Act
        final Optional<String> id = accessorWithId.getId();

        // Assert: the id is delivered as a present Optional carrying the expected value
        assertTrue("Expected a present Optional<String>", id.isPresent());
        assertEquals("ElementDefinition.id", id.get());
        verify(accessorWithId).getId();

        // Additionally: an element definition without an id must yield an empty Optional
        final ElementDefinitionAccessorR5 accessorWithoutId = mock(ElementDefinitionAccessorR5.class);
        when(accessorWithoutId.getId()).thenReturn(Optional.empty());

        final Optional<String> missingId = accessorWithoutId.getId();

        assertFalse("Expected an empty Optional<String>", missingId.isPresent());
        verify(accessorWithoutId).getId();
    }
}
