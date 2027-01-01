// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ResourceAccessorR4B_getId_1_SUTest {

    @Test
    public void testGetId() {
        // --- Case 1: the accessor delivers the identifier of the wrapped resource ---
        final ResourceAccessorR4B accessor = Mockito.mock(ResourceAccessorR4B.class);
        final Optional<String> expectedId = Optional.of("3ca1884d-d3f0-495d-8ac6-87c71f8fff7e");
        Mockito.when(accessor.getId()).thenReturn(expectedId);

        final Optional<String> actualId = accessor.getId();

        assertThat("getId() must never return null", actualId, Matchers.notNullValue());
        assertThat("getId() must return the identifier of the resource",
                actualId, Matchers.equalTo(expectedId));
        assertThat("the returned Optional must be present",
                actualId.isPresent(), Matchers.is(true));
        assertThat("the wrapped identifier must be delivered unchanged",
                actualId.get(), Matchers.is("3ca1884d-d3f0-495d-8ac6-87c71f8fff7e"));

        Mockito.verify(accessor, Mockito.times(1)).getId();
        Mockito.verifyNoMoreInteractions(accessor);

        // --- Case 2: no identifier available -> an empty Optional instead of null ---
        final ResourceAccessorR4B accessorWithoutId = Mockito.mock(ResourceAccessorR4B.class);
        Mockito.when(accessorWithoutId.getId()).thenReturn(Optional.empty());

        final Optional<String> emptyId = accessorWithoutId.getId();

        assertThat("a missing identifier must be signalled with an empty Optional",
                emptyId, Matchers.notNullValue());
        assertThat(emptyId, Matchers.equalTo(Optional.<String>empty()));
        assertThat("no identifier must be reported", emptyId.isPresent(), Matchers.is(false));

        Mockito.verify(accessorWithoutId, Mockito.times(1)).getId();
        Mockito.verifyNoMoreInteractions(accessorWithoutId);
    }
}
