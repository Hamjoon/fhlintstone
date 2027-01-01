// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
public class ValueSetComposeComponentAccessorR5_getExclude_2_STest {

    @Test
    public void testGetExclude() {
        // Arrange: a stand-in accessor whose "exclude" component list is empty
        ValueSetComposeComponentAccessorR5 accessor =
                Mockito.mock(ValueSetComposeComponentAccessorR5.class);

        // Use a raw (unparameterised) list so that it can be handed to thenReturn(...)
        // without running into the wildcard capture problem of ImmutableList<?>.
        @SuppressWarnings("rawtypes")
        ImmutableList expectedExcludes = ImmutableList.of();
        Mockito.when(accessor.getExclude()).thenReturn(expectedExcludes);

        // Act
        ImmutableList<?> actualExcludes = accessor.getExclude();

        // Assert: the accessor hands out an immutable (never null) list of excluded components
        assertNotNull("getExclude() must never return null", actualExcludes);
        assertThat(actualExcludes, Matchers.instanceOf(ImmutableList.class));
        assertTrue("the exclude list should be empty", actualExcludes.isEmpty());
        assertEquals(0, actualExcludes.size());

        // The accessor keeps returning the very same (immutable) list on subsequent calls
        assertSame(expectedExcludes, accessor.getExclude());

        Mockito.verify(accessor, Mockito.times(2)).getExclude();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
