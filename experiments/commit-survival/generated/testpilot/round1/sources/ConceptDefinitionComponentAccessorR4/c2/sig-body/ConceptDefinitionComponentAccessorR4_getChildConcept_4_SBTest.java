// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR4_getChildConcept_4_SBTest {

    @Test
    public void testGetChildConcept() {
        // given a concept that owns two child concept definition components
        Concept concept = Mockito.mock(Concept.class);
        Concept firstChild = Mockito.mock(Concept.class);
        Concept secondChild = Mockito.mock(Concept.class);
        Mockito.doReturn(Arrays.asList(firstChild, secondChild)).when(concept).getConcept();

        // given a cache that resolves every child component to its own accessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IConceptDefinitionComponentAccessor firstChildAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChildAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(firstChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(firstChildAccessor);
        Mockito.when(cache.getAccessor(secondChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(secondChildAccessor);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(concept, cache);

        // when the child concepts are requested
        List<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        // then every child component has been mapped to its accessor, keeping the original order
        assertThat(childConcepts, Matchers.contains(firstChildAccessor, secondChildAccessor));
        assertEquals(2, childConcepts.size());
        Mockito.verify(cache).getAccessor(firstChild, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondChild, IConceptDefinitionComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // and a concept without any child component results in an empty list
        Concept childlessConcept = Mockito.mock(Concept.class);
        Mockito.doReturn(Collections.emptyList()).when(childlessConcept).getConcept();
        ConceptDefinitionComponentAccessorR4 childlessAccessor =
                new ConceptDefinitionComponentAccessorR4(childlessConcept, cache);

        List<IConceptDefinitionComponentAccessor> emptyChildConcepts = childlessAccessor.getChildConcept();
        assertTrue(emptyChildConcepts.isEmpty());
        Mockito.verifyNoMoreInteractions(cache);
    }
}
