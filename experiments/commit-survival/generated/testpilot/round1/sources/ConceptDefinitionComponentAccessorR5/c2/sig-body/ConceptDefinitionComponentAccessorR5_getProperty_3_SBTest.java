// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.model.ConceptDefinition;
import de.fhlintstone.model.ConceptPropertyComponent;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
// @Override
//     public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
//         return this.concept.getProperty().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptPropertyComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptDefinitionComponentAccessorR5_getProperty_3_SBTest {

    @Test
    public void testGetProperty() {
        // --- given -------------------------------------------------------------------
        ConceptDefinition concept = Mockito.mock(ConceptDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptPropertyComponent firstComponent = Mockito.mock(ConceptPropertyComponent.class);
        ConceptPropertyComponent secondComponent = Mockito.mock(ConceptPropertyComponent.class);

        IConceptPropertyComponentAccessor firstPropertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondPropertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        Mockito.when(concept.getProperty())
                .thenReturn(Arrays.asList(firstComponent, secondComponent));
        Mockito.when(cache.getAccessor(Mockito.same(firstComponent),
                        Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(firstPropertyAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(secondComponent),
                        Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(secondPropertyAccessor);

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(concept, cache);

        // --- when --------------------------------------------------------------------
        ImmutableList<IConceptPropertyComponentAccessor> propertyAccessors = accessor.getProperty();

        // --- then --------------------------------------------------------------------
        assertNotNull("getProperty() must never return null", propertyAccessors);
        assertThat(propertyAccessors, Matchers.hasSize(2));
        assertThat(propertyAccessors,
                Matchers.contains(firstPropertyAccessor, secondPropertyAccessor));
        assertSame("first component must be resolved through the cache",
                firstPropertyAccessor, propertyAccessors.get(0));
        assertSame("second component must be resolved through the cache",
                secondPropertyAccessor, propertyAccessors.get(1));

        Mockito.verify(concept).getProperty();
        Mockito.verify(cache).getAccessor(firstComponent, IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondComponent, IConceptPropertyComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // --- and a concept without any property components yields an empty list ------
        ConceptDefinition emptyConcept = Mockito.mock(ConceptDefinition.class);
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(emptyConcept.getProperty()).thenReturn(Collections.emptyList());

        ConceptDefinitionComponentAccessorR5 emptyAccessor =
                new ConceptDefinitionComponentAccessorR5(emptyConcept, emptyCache);

        ImmutableList<IConceptPropertyComponentAccessor> emptyResult = emptyAccessor.getProperty();

        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.empty());
        Mockito.verifyNoInteractions(emptyCache);
    }
}
