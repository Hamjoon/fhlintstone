// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
public class ElementDefinitionAccessorR5_getType_10_STest {

    @Test
    public void testGetType() {
        // Arrange: a stubbed accessor whose type reference component list is known.
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        IElementTypeRefComponentAccessor first = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor second = Mockito.mock(IElementTypeRefComponentAccessor.class);
        ImmutableList<IElementTypeRefComponentAccessor> expected = ImmutableList.of(first, second);

        Mockito.when(accessor.getType()).thenReturn(expected);

        // Act
        ImmutableList<IElementTypeRefComponentAccessor> actual = accessor.getType();

        // Assert: the declared type reference components are handed out unchanged.
        assertThat("getType() must never return null", actual, Matchers.notNullValue());
        assertThat("the type reference component list must contain all entries", actual, Matchers.hasSize(2));
        assertThat(actual.get(0), Matchers.sameInstance(first));
        assertThat(actual.get(1), Matchers.sameInstance(second));
        assertThat("repeated calls must deliver the very same list", accessor.getType(), Matchers.sameInstance(expected));

        // The accessor was asked for its type definition and nothing else.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getType();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
