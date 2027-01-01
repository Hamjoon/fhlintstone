package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r4b.model.CodeSystem;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
// @Override
//     public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
//         return this.concept.getProperty().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptPropertyComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptDefinitionComponentAccessorR4B_getProperty_3_SBTest {

    @Test
    public void testGetProperty() {
        // given a concept definition holding two property components
        // (created/retrieved through the generated model api, so no generated
        //  inner class of the r4b model has to be named explicitly here)
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept();

        codeSystem.getConcept().get(0).addProperty();
        codeSystem.getConcept().get(0).addProperty();

        Object firstComponent = codeSystem.getConcept().get(0).getProperty().get(0);
        Object secondComponent = codeSystem.getConcept().get(0).getProperty().get(1);

        // the accessors the cache hands out for the single property components
        IConceptPropertyComponentAccessor firstAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.same(firstComponent), Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(secondComponent), Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(secondAccessor);

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(codeSystem.getConcept().get(0), cache);

        // when
        ImmutableList<IConceptPropertyComponentAccessor> propertyAccessors = accessor.getProperty();

        // then every property component is resolved through the cache, in original order
        assertNotNull(propertyAccessors);
        assertThat(propertyAccessors, Matchers.hasSize(2));
        assertThat(propertyAccessors, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(Mockito.same(firstComponent), Mockito.eq(IConceptPropertyComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(secondComponent), Mockito.eq(IConceptPropertyComponentAccessor.class));
    }
}
