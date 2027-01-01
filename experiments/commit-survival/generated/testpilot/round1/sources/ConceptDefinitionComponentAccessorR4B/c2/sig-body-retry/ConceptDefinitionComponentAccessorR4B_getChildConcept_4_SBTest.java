// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem;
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
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setCode("parent-concept");

        CodeSystem.ConceptDefinitionComponent firstChild = new CodeSystem.ConceptDefinitionComponent();
        firstChild.setCode("first-child");
        CodeSystem.ConceptDefinitionComponent secondChild = new CodeSystem.ConceptDefinitionComponent();
        secondChild.setCode("second-child");

        concept.getConcept().add(firstChild);
        concept.getConcept().add(secondChild);

        IConceptDefinitionComponentAccessor firstChildAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChildAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.when(cache.getAccessor(firstChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(firstChildAccessor);
        Mockito.when(cache.getAccessor(secondChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(secondChildAccessor);

        // the accessor expects the cache as first and the concept as second constructor argument
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // when
        ImmutableList<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        // then
        assertNotNull("getChildConcept() must never return null", childConcepts);
        assertEquals("Both nested concepts have to be returned", 2, childConcepts.size());
        assertSame("First nested concept has to be resolved by the cache",
                firstChildAccessor, childConcepts.get(0));
        assertSame("Second nested concept has to be resolved by the cache",
                secondChildAccessor, childConcepts.get(1));
        assertThat(childConcepts, Matchers.contains(firstChildAccessor, secondChildAccessor));

        Mockito.verify(cache).getAccessor(firstChild, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondChild, IConceptDefinitionComponentAccessor.class);
    }
}
