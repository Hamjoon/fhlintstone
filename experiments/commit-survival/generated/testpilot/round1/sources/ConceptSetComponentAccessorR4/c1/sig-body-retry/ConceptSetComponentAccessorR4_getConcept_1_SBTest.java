// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.ConceptSet;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetComponentAccessorR4_getConcept_1_SBTest {

    @Test
    public void testGetConcept() {
        // given
        ConceptSet.Component component = Mockito.mock(ConceptSet.Component.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CodeableConcept firstConcept = new CodeableConcept();
        CodeableConcept secondConcept = new CodeableConcept();

        Mockito.when(component.getConcept()).thenReturn(ImmutableList.of(firstConcept, secondConcept));

        IConceptReferenceComponentAccessor firstAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);

        Mockito.when(cache.getAccessor(firstConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4 underTest =
                new ConceptSetComponentAccessorR4(component, cache);

        // when
        ImmutableList<IConceptReferenceComponentAccessor> concept = underTest.getConcept();

        // then
        assertNotNull("getConcept() must never return null", concept);
        assertEquals("every concept of the component must be mapped", 2, concept.size());
        assertSame("the cached accessor of the first concept must be returned",
                firstAccessor, concept.get(0));
        assertSame("the cached accessor of the second concept must be returned",
                secondAccessor, concept.get(1));
        assertThat(concept, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(component).getConcept();
        Mockito.verify(cache).getAccessor(firstConcept, IConceptReferenceComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondConcept, IConceptReferenceComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // and: an empty concept list results in an empty (but non null) accessor list
        ConceptSet.Component emptyComponent = Mockito.mock(ConceptSet.Component.class);
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(emptyComponent.getConcept()).thenReturn(ImmutableList.of());

        ConceptSetComponentAccessorR4 emptyUnderTest =
                new ConceptSetComponentAccessorR4(emptyComponent, emptyCache);

        ImmutableList<IConceptReferenceComponentAccessor> emptyConcept = emptyUnderTest.getConcept();

        assertNotNull(emptyConcept);
        assertTrue(emptyConcept.isEmpty());
        Mockito.verifyNoMoreInteractions(emptyCache);
    }
}
