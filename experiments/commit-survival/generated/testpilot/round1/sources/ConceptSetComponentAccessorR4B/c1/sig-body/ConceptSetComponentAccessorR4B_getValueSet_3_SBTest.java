// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.hl7.fhir.r4b.model.ConceptSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
// @Override
//     public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
//         return this.component.getValueSet().stream()
//                 .map(filter -> getCache().getAccessor(filter, ICanonicalTypeAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR4B_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // --- given ---------------------------------------------------------
        CodeableConcept firstFilter = new CodeableConcept();
        firstFilter.addCoding()
                .setSystem("http://snomed.info/sct")
                .setCode("373095005");

        CodeableConcept secondFilter = new CodeableConcept();
        secondFilter.addCoding()
                .setSystem("http://www.whocc.no/atc")
                .setCode("N05A");

        ConceptSet.ConceptSetComponent component =
                Mockito.mock(ConceptSet.ConceptSetComponent.class);
        Mockito.when(component.getValueSet())
                .thenReturn(ImmutableList.of(firstFilter, secondFilter));

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstFilter, ICanonicalTypeAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondFilter, ICanonicalTypeAccessor.class))
                .thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(component, cache);

        // --- when ----------------------------------------------------------
        ImmutableList<ICanonicalTypeAccessor> valueSet = accessor.getValueSet();

        // --- then ----------------------------------------------------------
        assertThat(valueSet, Matchers.notNullValue());
        assertThat(valueSet, Matchers.hasSize(2));
        assertThat(valueSet, Matchers.contains(firstAccessor, secondAccessor));
        assertThat(valueSet.get(0), Matchers.sameInstance(firstAccessor));
        assertThat(valueSet.get(1), Matchers.sameInstance(secondAccessor));

        Mockito.verify(component).getValueSet();
        Mockito.verify(cache).getAccessor(firstFilter, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(secondFilter, ICanonicalTypeAccessor.class);
    }
}
