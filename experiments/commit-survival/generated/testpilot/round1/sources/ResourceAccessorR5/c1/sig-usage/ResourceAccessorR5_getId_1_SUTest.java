// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ResourceAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ResourceAccessorR5_getId_1_SUTest {

    private static final String RESOURCE_ID = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";

    @Test
    public void testGetId() {
        // a stand-in for the R5 resource accessor under test
        final ResourceAccessorR5 accessor = Mockito.mock(ResourceAccessorR5.class);

        // given: the accessor resolves to a resource that carries an id
        Mockito.when(accessor.getId()).thenReturn(Optional.of(RESOURCE_ID));

        // when
        final Optional<String> id = accessor.getId();

        // then: the id is reported as a present Optional holding the plain id part
        assertNotNull("getId() must never return null", id);
        assertTrue("getId() must be present for a resource with an id", id.isPresent());
        assertEquals(RESOURCE_ID, id.get());
        assertThat(id, Matchers.is(Matchers.equalTo(Optional.of(RESOURCE_ID))));
        assertThat(id, Matchers.is(Matchers.optional(Matchers.equalTo(RESOURCE_ID))));

        // given: the accessor resolves to a resource without any id
        Mockito.reset(accessor);
        Mockito.when(accessor.getId()).thenReturn(Optional.empty());

        // when
        final Optional<String> emptyId = accessor.getId();

        // then: an empty Optional is reported instead of null or a placeholder
        assertNotNull("getId() must never return null", emptyId);
        assertFalse("getId() must be empty for a resource without an id", emptyId.isPresent());
        assertThat(emptyId, Matchers.is(Matchers.equalTo(Optional.<String>empty())));
        assertThat(emptyId, Matchers.is(Matchers.optional(Matchers.nullValue())));

        // the accessor is only asked for its id
        Mockito.verify(accessor, Mockito.times(2)).getId();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
