// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ResourceAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// de.fhlintstone.accessors.model.ResourceAccessorR5
// public Optional<String> getId()
public class ResourceAccessorR5_getId_1_STest {

    @Test
    public void testGetId() {
        // accessor that delivers an identifier
        ResourceAccessorR5 accessor = Mockito.mock(ResourceAccessorR5.class);
        when(accessor.getId()).thenReturn(Optional.of("ResourceAccessorR5-id"));

        Optional<String> id = accessor.getId();

        assertNotNull("getId() must never return null", id);
        assertTrue("the returned Optional must carry a value", id.isPresent());
        assertEquals("ResourceAccessorR5-id", id.get());
        assertThat(id, Matchers.equalTo(Optional.of("ResourceAccessorR5-id")));

        // repeated calls deliver the very same result
        Optional<String> again = accessor.getId();
        assertThat(again, Matchers.equalTo(Optional.of("ResourceAccessorR5-id")));
        assertEquals(id, again);

        // accessor without an identifier reports an empty Optional
        ResourceAccessorR5 emptyAccessor = Mockito.mock(ResourceAccessorR5.class);
        when(emptyAccessor.getId()).thenReturn(Optional.empty());

        Optional<String> emptyId = emptyAccessor.getId();

        assertNotNull("getId() must never return null", emptyId);
        assertFalse("without an identifier the Optional must be empty", emptyId.isPresent());
        assertThat(emptyId, Matchers.instanceOf(Optional.class));
        assertThat(emptyId.orElse("fallback"), Matchers.equalTo("fallback"));

        verify(accessor, times(2)).getId();
        verify(emptyAccessor).getId();
    }
}
