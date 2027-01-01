// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
public class ValueSetComposeComponentAccessorR4B_getInclude_1_STest {

    @Test
    public void testGetInclude() {
        // Arrange: a stand-in for the compose component accessor.
        ValueSetComposeComponentAccessorR4B accessor =
                Mockito.mock(ValueSetComposeComponentAccessorR4B.class);

        IConceptSetComponentAccessor first = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor second = Mockito.mock(IConceptSetComponentAccessor.class);

        ImmutableList<IConceptSetComponentAccessor> expected = ImmutableList.of(first, second);
        Mockito.when(accessor.getInclude()).thenReturn(expected);

        // Act
        ImmutableList<IConceptSetComponentAccessor> actual = accessor.getInclude();

        // Assert: the include list is handed out unchanged and never as null.
        assertNotNull("getInclude() must never return null", actual);
        assertThat(actual, Matchers.is(expected));
        assertThat(actual, Matchers.hasSize(2));
        assertThat(actual, Matchers.contains(first, second));
        assertEquals(first, actual.get(0));
        assertEquals(second, actual.get(1));

        // An empty include list is a valid result as well.
        Mockito.when(accessor.getInclude()).thenReturn(ImmutableList.of());
        ImmutableList<IConceptSetComponentAccessor> empty = accessor.getInclude();
        assertNotNull(empty);
        assertTrue(empty.isEmpty());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getInclude();
    }
}
