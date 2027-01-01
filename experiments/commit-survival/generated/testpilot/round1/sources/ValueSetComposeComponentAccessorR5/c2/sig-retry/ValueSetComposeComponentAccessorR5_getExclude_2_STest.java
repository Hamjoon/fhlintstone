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
        // The accessor cache is only a collaborator of the accessor, it is not touched by getExclude().
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("The accessor cache mock must be created", cache);

        ValueSetComposeComponentAccessorR5 accessor =
                Mockito.mock(ValueSetComposeComponentAccessorR5.class);

        // The excluded concept set components of a compose section.
        IConceptSetComponentAccessor firstExcluded = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondExcluded = Mockito.mock(IConceptSetComponentAccessor.class);
        assertNotNull(firstExcluded);
        assertNotNull(secondExcluded);

        ImmutableList<IConceptSetComponentAccessor> expectedExclude =
                ImmutableList.of(firstExcluded, secondExcluded);

        Mockito.when(accessor.getExclude()).thenReturn(expectedExclude);

        ImmutableList<IConceptSetComponentAccessor> actualExclude = accessor.getExclude();

        // The accessor must hand out the excluded components unchanged ...
        assertThat(actualExclude, Matchers.notNullValue());
        assertThat(actualExclude, Matchers.sameInstance(expectedExclude));

        // ... in the original order and with the original content.
        assertThat(actualExclude, Matchers.hasSize(2));
        assertThat(actualExclude, Matchers.contains(firstExcluded, secondExcluded));
        assertSame(firstExcluded, actualExclude.get(0));
        assertSame(secondExcluded, actualExclude.get(1));
        assertFalse("getExclude() must not deliver an empty list here", actualExclude.isEmpty());

        // Calling it again delivers the very same (immutable) result.
        assertThat(accessor.getExclude(), Matchers.sameInstance(actualExclude));

        Mockito.verify(accessor, Mockito.times(2)).getExclude();
        Mockito.verifyNoMoreInteractions(accessor);
        // verifyZeroInteractions(...) was removed in newer Mockito versions;
        // verifyNoMoreInteractions(...) on a mock without interactions is equivalent.
        Mockito.verifyNoMoreInteractions(cache);
    }
}
