// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IConceptSetComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR4_getExclude_2_SBTest {

    @Test
    public void testGetExclude() {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ValueSetComposeComponent composeComponent = Mockito.mock(ValueSetComposeComponent.class);

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, composeComponent);

        Object excludedOne = new Object();
        Object excludedTwo = new Object();

        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        // the underlying model delivers the raw exclude entries
        Mockito.doReturn(Arrays.asList(excludedOne, excludedTwo))
                .when(composeComponent)
                .getExclude();

        // every entry is resolved through the accessor cache
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        // when
        List<IConceptSetComponentAccessor> result = accessor.getExclude();

        // then
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertThat(result.size(), Matchers.is(2));

        Mockito.verify(composeComponent, Mockito.times(1)).getExclude();
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));

        // and an empty exclude list results in an empty (but never null) list
        ValueSetComposeComponent emptyComponent = Mockito.mock(ValueSetComposeComponent.class);
        Mockito.doReturn(Collections.emptyList()).when(emptyComponent).getExclude();

        ValueSetComposeComponentAccessorR4 emptyAccessor =
                new ValueSetComposeComponentAccessorR4(cache, emptyComponent);

        assertThat(emptyAccessor.getExclude(), Matchers.empty());
    }
}
