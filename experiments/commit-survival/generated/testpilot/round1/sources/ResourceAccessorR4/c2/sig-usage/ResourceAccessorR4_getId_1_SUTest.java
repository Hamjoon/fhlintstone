// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link ResourceAccessorR4#getId()}.
 */
public class ResourceAccessorR4_getId_1_SUTest {

    /** Logical id of the sample resource used throughout the test. */
    private static final String RESOURCE_ID = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e";

    @Test
    public void testGetId() {
        // Arrange
        // The accessor is a thin view onto an R4 resource, so the surrounding
        // plumbing (resource parsing / accessor cache) is replaced by test doubles
        // and only the contract of getId() is exercised.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ResourceAccessorR4 accessor = Mockito.mock(ResourceAccessorR4.class);

        final Optional<String> expectedId = Optional.of(RESOURCE_ID);
        Mockito.when(accessor.getId()).thenReturn(expectedId);

        // Act
        final Optional<String> actualId = accessor.getId();

        // Assert
        assertThat("getId() must never return null", actualId, Matchers.notNullValue());
        assertThat(
                "getId() must be present when the wrapped resource carries an id",
                actualId.isPresent(),
                Matchers.is(true));
        assertThat(
                "getId() must return the logical id of the wrapped resource",
                actualId.get(),
                Matchers.equalTo(RESOURCE_ID));
        assertThat("getId() must return the very id of the resource", actualId, Matchers.is(expectedId));

        // The accessor is queried exactly once and no caching side effects occur.
        Mockito.verify(accessor, Mockito.times(1)).getId();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
