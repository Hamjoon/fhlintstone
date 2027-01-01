// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ValueSet;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getInclude() {
//         return this.composeComponent.getInclude().stream()
//                 .map(include -> getCache().getAccessor(include, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR4_getInclude_1_SBTest {

    @Test
    public void testGetInclude() {
        // given
        ValueSet.ConceptSetComponent composeComponent = new ValueSet.ConceptSetComponent();
        composeComponent.addInclude().setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");
        composeComponent.addInclude().setSystem("http://hl7.org/fhir/CodeSystem/resource-types");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        ValueSetComposeComponentAccessorR4 cut =
                new ValueSetComposeComponentAccessorR4(composeComponent, cache);

        // when
        ImmutableList<IConceptSetComponentAccessor> result = cut.getInclude();

        // then
        assertNotNull(result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result.get(0), Matchers.sameInstance(firstAccessor));
        assertThat(result.get(1), Matchers.sameInstance(secondAccessor));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }
}
