// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r5.model.ValueSet;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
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
        // given a compose component holding two include entries
        ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        composeComponent.addInclude().setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");
        composeComponent.addInclude().setSystem("http://example.org/fhir/CodeSystem/included");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, composeComponent);

        List<?> includes = composeComponent.getInclude();
        IConceptSetComponentAccessor first = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor second = Mockito.mock(IConceptSetComponentAccessor.class);

        // every include entry is resolved through the accessor cache
        Mockito.doReturn(first).when(cache)
                .getAccessor(Mockito.same((Object) includes.get(0)), Mockito.eq(IConceptSetComponentAccessor.class));
        Mockito.doReturn(second).when(cache)
                .getAccessor(Mockito.same((Object) includes.get(1)), Mockito.eq(IConceptSetComponentAccessor.class));

        // when
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // then the cached accessors are returned in the original order
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(first, second));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }
}
