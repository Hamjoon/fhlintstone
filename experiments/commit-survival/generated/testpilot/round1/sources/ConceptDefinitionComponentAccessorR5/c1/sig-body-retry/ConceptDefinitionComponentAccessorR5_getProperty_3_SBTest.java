// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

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
        // given ------------------------------------------------------------------
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        CodeSystem.ConceptPropertyComponent firstProperty = new CodeSystem.ConceptPropertyComponent();
        CodeSystem.ConceptPropertyComponent secondProperty = new CodeSystem.ConceptPropertyComponent();
        concept.addProperty(firstProperty);
        concept.addProperty(secondProperty);

        IConceptPropertyComponentAccessor firstPropertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondPropertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstProperty, IConceptPropertyComponentAccessor.class))
                .thenReturn(firstPropertyAccessor);
        Mockito.when(cache.getAccessor(secondProperty, IConceptPropertyComponentAccessor.class))
                .thenReturn(secondPropertyAccessor);

        // the accessor takes the cache first and the wrapped concept second
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        // when -------------------------------------------------------------------
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        // then -------------------------------------------------------------------
        assertNotNull("getProperty() must never return null", properties);
        assertThat(properties, Matchers.hasSize(2));
        assertThat(properties.get(0), Matchers.sameInstance(firstPropertyAccessor));
        assertThat(properties.get(1), Matchers.sameInstance(secondPropertyAccessor));

        // every property component is resolved through the accessor cache, in order
        Mockito.verify(cache).getAccessor(firstProperty, IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondProperty, IConceptPropertyComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // a concept without properties results in an empty, non-null list
        ConceptDefinitionComponentAccessorR5 emptyAccessor =
                new ConceptDefinitionComponentAccessorR5(cache, new CodeSystem.ConceptDefinitionComponent());
        ImmutableList<IConceptPropertyComponentAccessor> emptyProperties = emptyAccessor.getProperty();

        assertNotNull(emptyProperties);
        assertTrue(emptyProperties.isEmpty());
    }
}
