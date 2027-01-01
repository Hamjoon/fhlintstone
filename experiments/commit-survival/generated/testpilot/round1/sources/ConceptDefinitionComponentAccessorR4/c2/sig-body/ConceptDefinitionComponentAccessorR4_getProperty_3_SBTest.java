// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptDefinition;
import org.hl7.fhir.r4.model.ConceptProperty;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
// @Override
//     public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
//         return this.concept.getProperty().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptPropertyComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptDefinitionComponentAccessorR4_getProperty_3_SBTest {

    @Test
    public void testGetProperty() {
        // given
        ConceptDefinition concept = new ConceptDefinition();

        ConceptProperty firstProperty = concept.addProperty();
        firstProperty.setId("property-1");
        ConceptProperty secondProperty = concept.addProperty();
        secondProperty.setId("property-2");

        List<ConceptProperty> components = concept.getProperty();
        assertThat(components, Matchers.hasSize(2));

        IConceptPropertyComponentAccessor firstAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(components.get(0), IConceptPropertyComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(components.get(1), IConceptPropertyComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(concept, cache);

        // when
        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        // then
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.hasSize(2));
        assertThat(result.get(0), Matchers.sameInstance(firstAccessor));
        assertThat(result.get(1), Matchers.sameInstance(secondAccessor));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache)
                .getAccessor(components.get(0), IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache)
                .getAccessor(components.get(1), IConceptPropertyComponentAccessor.class);
    }
}
