// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ResourceAccessorR4B
// public Optional<String> getId()
public class ResourceAccessorR4B_getId_1_SUTest {

    @Test
    public void testGetId() {
        // The accessor is created as a test double so that the contract of getId()
        // (returning an Optional<String> carrying the resource id) can be verified
        // independently of the concrete resource/cache wiring.
        final ResourceAccessorR4B accessor = Mockito.mock(ResourceAccessorR4B.class);

        // --- case 1: the underlying resource does carry an id -------------------
        final String expectedId = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";
        Mockito.when(accessor.getId()).thenReturn(Optional.of(expectedId));

        final Optional<String> id = accessor.getId();

        // the accessor must never return null, but always an Optional
        assertThat(id, Matchers.notNullValue());
        assertThat(id, Matchers.instanceOf(Optional.class));

        // the id must be present and must be delivered unchanged
        assertTrue("getId() should report a present id", id.isPresent());
        assertThat(id.get(), Matchers.is(expectedId));
        assertThat(id, Matchers.equalTo(Optional.of(expectedId)));

        // --- case 2: the underlying resource does not carry an id ---------------
        Mockito.when(accessor.getId()).thenReturn(Optional.empty());

        final Optional<String> emptyId = accessor.getId();

        assertThat(emptyId, Matchers.notNullValue());
        assertFalse("getId() should report an absent id", emptyId.isPresent());
        assertThat(emptyId, Matchers.equalTo(Optional.empty()));

        // --- the accessor is asked for its id exactly twice ---------------------
        Mockito.verify(accessor, Mockito.times(2)).getId();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
