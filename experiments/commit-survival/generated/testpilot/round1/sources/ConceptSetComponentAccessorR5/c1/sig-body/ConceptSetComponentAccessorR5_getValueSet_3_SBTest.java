// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;

import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ConceptSet;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
// @Override
//     public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
//         return this.component.getValueSet().stream()
//                 .map(filter -> getCache().getAccessor(filter, ICanonicalTypeAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR5_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // given: a concept set component holding two canonical value set references
        final ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        final CanonicalType firstValueSet = new CanonicalType("http://fhlintstone.de/fhir/ValueSet/first");
        final CanonicalType secondValueSet = new CanonicalType("http://fhlintstone.de/fhir/ValueSet/second");
        component.getValueSet().add(firstValueSet);
        component.getValueSet().add(secondValueSet);

        // given: a cache that hands out the accessors for the canonical elements
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(firstValueSet, ICanonicalTypeAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondValueSet, ICanonicalTypeAccessor.class)).thenReturn(secondAccessor);

        // when: the accessor is created and its value set is requested
        final ConceptSetComponentAccessorR5 accessor =
                new ConceptSetComponentAccessorR5(component, cache);
        final ImmutableList<ICanonicalTypeAccessor> valueSet = accessor.getValueSet();

        // then: every canonical element is mapped to its accessor, in the original order
        assertNotNull("The value set must not be null", valueSet);
        assertThat(valueSet, Matchers.hasSize(2));
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor), valueSet);
        assertSame(firstAccessor, valueSet.get(0));
        assertSame(secondAccessor, valueSet.get(1));

        // and: the cache was asked exactly once for each canonical element
        Mockito.verify(cache).getAccessor(firstValueSet, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(secondValueSet, ICanonicalTypeAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
