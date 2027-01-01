// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Arrays;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR4B_getExclude_2_SBTest {

    @Test
    public void testGetExclude() {
        // given: a compose component with two exclude entries
        ValueSet.ValueSetComposeComponent composeComponent =
                Mockito.mock(ValueSet.ValueSetComposeComponent.class);
        ValueSet.ValueSetComposeComponent.ConceptReference firstExclude =
                new ValueSet.ValueSetComposeComponent.ConceptReference();
        ValueSet.ValueSetComposeComponent.ConceptReference secondExclude =
                new ValueSet.ValueSetComposeComponent.ConceptReference();
        Mockito.when(composeComponent.getExclude())
                .thenReturn(Arrays.asList(firstExclude, secondExclude));

        // given: the accessors the cache hands out for those entries
        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstExclude, IConceptSetComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondExclude, IConceptSetComponentAccessor.class))
                .thenReturn(secondAccessor);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, composeComponent);

        // when
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        // then: every exclude entry is mapped through the cache, in the original order
        assertNotNull(result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        Mockito.verify(composeComponent).getExclude();
        Mockito.verify(cache).getAccessor(firstExclude, IConceptSetComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondExclude, IConceptSetComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
