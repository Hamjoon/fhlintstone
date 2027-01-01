// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.ArrayList;
import java.util.List;

import org.hl7.fhir.r4b.model.ConceptDefinitionComponent;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
// @Override
//     public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
//         return this.concept.getConcept().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptDefinitionComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptDefinitionComponentAccessorR4B_getChildConcept_4_SBTest {

    @Test
    public void testGetChildConcept() {
        // given: the wrapped concept definition component with two child entries
        ConceptDefinitionComponent firstChild = Mockito.mock(ConceptDefinitionComponent.class);
        ConceptDefinitionComponent secondChild = Mockito.mock(ConceptDefinitionComponent.class);

        List<Object> childElements = new ArrayList<>();
        childElements.add(firstChild);
        childElements.add(secondChild);

        ConceptDefinitionComponent concept = Mockito.mock(ConceptDefinitionComponent.class);
        Mockito.when(concept.getConcept()).thenReturn((List) childElements);

        // given: the accessor cache hands out (cached) accessors for every child entry
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(firstChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(concept, cache);

        // when
        List<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        // then: every child is resolved through the cache, in the original order
        assertNotNull("getChildConcept() must not return null", childConcepts);
        assertEquals("both child concepts must be mapped", 2, childConcepts.size());
        assertThat(childConcepts, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, childConcepts.get(0));
        assertSame(secondAccessor, childConcepts.get(1));

        Mockito.verify(cache).getAccessor(firstChild, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondChild, IConceptDefinitionComponentAccessor.class);
    }
}
