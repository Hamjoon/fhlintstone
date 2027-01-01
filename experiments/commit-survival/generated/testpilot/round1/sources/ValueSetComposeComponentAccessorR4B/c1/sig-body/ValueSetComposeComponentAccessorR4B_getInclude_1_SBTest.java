package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4b.model.ValueSet;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getInclude() {
//         return this.composeComponent.getInclude().stream()
//                 .map(include -> getCache().getAccessor(include, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR4B_getInclude_1_SBTest {

    @Test
    public void testGetInclude() {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        ValueSet.ValueSetConceptSetComponent firstInclude = new ValueSet.ValueSetConceptSetComponent();
        firstInclude.setSystem("urn:oid:1.2.3.4");
        ValueSet.ValueSetConceptSetComponent secondInclude = new ValueSet.ValueSetConceptSetComponent();
        secondInclude.setSystem("urn:oid:5.6.7.8");
        composeComponent.addInclude(firstInclude);
        composeComponent.addInclude(secondInclude);

        IConceptSetComponentAccessor firstAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = Mockito.mock(IConceptSetComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.same(firstInclude), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(secondInclude), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(secondAccessor);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, composeComponent);

        // when
        List<IConceptSetComponentAccessor> result = accessor.getInclude();

        // then
        assertNotNull(result);
        assertThat(result, notNullValue());
        assertThat(result, hasSize(2));
        assertThat(result, contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));

        Mockito.verify(cache).getAccessor(firstInclude, IConceptSetComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondInclude, IConceptSetComponentAccessor.class);
    }
}
