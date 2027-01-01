package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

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
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testGetConcept() {
        // given
        IConceptSetComponent component = Mockito.mock(IConceptSetComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IConceptReferenceComponent firstConcept = Mockito.mock(IConceptReferenceComponent.class);
        IConceptReferenceComponent secondConcept = Mockito.mock(IConceptReferenceComponent.class);

        IConceptReferenceComponentAccessor firstConceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondConceptAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);

        Mockito.when(component.getConcept())
                .thenReturn((List) Arrays.asList(firstConcept, secondConcept));
        Mockito.when(cache.getAccessor(firstConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(firstConceptAccessor);
        Mockito.when(cache.getAccessor(secondConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(secondConceptAccessor);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(component, cache);

        // when
        List<IConceptReferenceComponentAccessor> conceptAccessors = accessor.getConcept();

        // then
        assertNotNull("getConcept() must never return null", conceptAccessors);
        assertEquals(2, conceptAccessors.size());
        assertThat(conceptAccessors,
                Matchers.contains(firstConceptAccessor, secondConceptAccessor));

        Mockito.verify(component).getConcept();
        Mockito.verify(cache).getAccessor(firstConcept, IConceptReferenceComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondConcept, IConceptReferenceComponentAccessor.class);
    }
}
