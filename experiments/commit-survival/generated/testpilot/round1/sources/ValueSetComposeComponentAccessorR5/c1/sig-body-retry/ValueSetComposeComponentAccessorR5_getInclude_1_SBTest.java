// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Arrays;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getInclude() {
//         return this.composeComponent.getInclude().stream()
//                 .map(include -> getCache().getAccessor(include, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR5_getInclude_1_SBTest {

    @Test
    public void testGetInclude() {
        // given - the wrapped R5 compose component delivers two include components
        // (in R5 the include/exclude entries of a compose component are ValueSet.ConceptSetComponent)
        ValueSet.ConceptSetComponent firstInclude = new ValueSet.ConceptSetComponent();
        firstInclude.setSystem("http://terminology.hl7.org/CodeSystem/administrative-gender");

        ValueSet.ConceptSetComponent secondInclude = new ValueSet.ConceptSetComponent();
        secondInclude.setSystem("http://hl7.org/fhir/code-system/observation-status");

        // the accessor wraps a ValueSet.ComposeComponent, which owns the include list
        ValueSet.ComposeComponent composeComponent = Mockito.mock(ValueSet.ComposeComponent.class);
        Mockito.when(composeComponent.getInclude()).thenReturn(Arrays.asList(firstInclude, secondInclude));

        // given - the accessor cache hands out one accessor per include component
        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, composeComponent);

        // when
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // then - every include is mapped onto an accessor, in the original order
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));

        Mockito.verify(composeComponent).getInclude();
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }
}
