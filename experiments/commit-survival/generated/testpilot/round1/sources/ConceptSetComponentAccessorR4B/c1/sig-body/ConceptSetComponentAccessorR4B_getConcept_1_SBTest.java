// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.hl7.fhir.r4.model.ConceptReference;
import org.hl7.fhir.r4.model.ConceptSet;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
// @Override
//     public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
//         return this.component.getConcept().stream()
//                 .map(concept -> getCache().getAccessor(concept, IConceptReferenceComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR4B_getConcept_1_SBTest {

    @Test
    public void testGetConcept() {
        // given: a concept set component holding two concept references
        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();

        ConceptReference firstConcept = new ConceptReference();
        firstConcept.setDisplay("First concept");
        ConceptReference secondConcept = new ConceptReference();
        secondConcept.setDisplay("Second concept");

        component.addConcept(firstConcept);
        component.addConcept(secondConcept);

        // given: the cache hands out one accessor per concept reference
        IConceptReferenceComponentAccessor firstAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(component, cache);

        // when
        ImmutableList<IConceptReferenceComponentAccessor> concept = accessor.getConcept();

        // then: every concept of the component is mapped to its cached accessor, in order
        assertNotNull("getConcept() must not return null", concept);
        assertEquals(2, concept.size());
        assertThat(concept, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, concept.get(0));
        assertSame(secondAccessor, concept.get(1));

        // then: the cache was asked exactly once per concept reference
        Mockito.verify(cache).getAccessor(firstConcept, IConceptReferenceComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondConcept, IConceptReferenceComponentAccessor.class);
    }
}
