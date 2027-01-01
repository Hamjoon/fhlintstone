// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;

import org.hl7.fhir.r5.model.Concept;
import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
// @Override
//     public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
//         return this.concept.getConcept().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptDefinitionComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptDefinitionComponentAccessorR5_getChildConcept_4_SBTest {

    @Test
    public void testGetChildConcept() {
        // given ------------------------------------------------------------------
        Concept concept = new Concept();
        ConceptDefinitionComponent firstChild = new ConceptDefinitionComponent();
        ConceptDefinitionComponent secondChild = new ConceptDefinitionComponent();
        concept.addConcept(firstChild);
        concept.addConcept(secondChild);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(concept, cache);

        // when -------------------------------------------------------------------
        ImmutableList<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        // then -------------------------------------------------------------------
        assertNotNull("getChildConcept() must never return null", childConcepts);
        assertEquals(2, childConcepts.size());
        assertSame(firstAccessor, childConcepts.get(0));
        assertSame(secondAccessor, childConcepts.get(1));
        assertThat(childConcepts, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstChild, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondChild, IConceptDefinitionComponentAccessor.class);

        // a concept without child concepts results in an empty list --------------
        Concept emptyConcept = new Concept();
        ConceptDefinitionComponentAccessorR5 emptyAccessor =
                new ConceptDefinitionComponentAccessorR5(emptyConcept, cache);

        ImmutableList<IConceptDefinitionComponentAccessor> emptyChildConcepts =
                emptyAccessor.getChildConcept();

        assertNotNull(emptyChildConcepts);
        assertTrue(emptyChildConcepts.isEmpty());
    }
}
