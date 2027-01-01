// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r4b.model.ConceptDefinition;
import org.hl7.fhir.r4b.model.ConceptDefinition.PropertyComponent;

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
        ConceptDefinition concept = new ConceptDefinition();
        PropertyComponent firstComponent = new PropertyComponent();
        PropertyComponent secondComponent = new PropertyComponent();
        concept.addProperty(firstComponent);
        concept.addProperty(secondComponent);

        // the accessors the cache hands out for the single property components
        IConceptPropertyComponentAccessor firstAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor = Mockito.mock(IConceptPropertyComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstComponent, IConceptPropertyComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondComponent, IConceptPropertyComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(concept, cache);

        // when
        ImmutableList<IConceptPropertyComponentAccessor> propertyAccessors = accessor.getProperty();

        // then every property component is resolved through the cache, in original order
        assertNotNull(propertyAccessors);
        assertThat(propertyAccessors, Matchers.hasSize(2));
        assertThat(propertyAccessors, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstComponent, IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondComponent, IConceptPropertyComponentAccessor.class);
    }
}
