// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ConceptSetComponent;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
// @Override
//     public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
//         return this.component.getValueSet().stream()
//                 .map(filter -> getCache().getAccessor(filter, ICanonicalTypeAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR4_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // given: a component that carries two canonical value set references
        ConceptSetComponent component = new ConceptSetComponent();
        component.addValueSet(new CanonicalType("http://example.com/fhir/ValueSet/lab-codes"));
        component.addValueSet(new CanonicalType("http://example.com/fhir/ValueSet/additional-codes"));

        // the cache hands out a (mocked) accessor for every requested type
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any()))
                .thenAnswer(invocation -> Mockito.mock((Class<?>) invocation.getArgument(1)));

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(component, cache);

        // when
        List<?> valueSet = accessor.getValueSet();

        // then: every canonical type of the component is mapped to an accessor
        assertThat(valueSet, notNullValue());
        assertEquals(2, valueSet.size());
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.any());
    }
}
