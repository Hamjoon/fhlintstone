// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.ConceptPropertyComponent;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getProperty_3_SBUTest {

    @Test
    public void testGetProperty() {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptPropertyComponent firstProperty = new ConceptPropertyComponent();
        ConceptPropertyComponent secondProperty = new ConceptPropertyComponent();
        concept.addProperty(firstProperty);
        concept.addProperty(secondProperty);

        IConceptPropertyComponentAccessor firstAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        Mockito.when(cache.getAccessor(firstProperty, IConceptPropertyComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondProperty, IConceptPropertyComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptDefinitionComponentAccessorR5 sut =
                new ConceptDefinitionComponentAccessorR5(cache, concept);

        // when
        ImmutableList<IConceptPropertyComponentAccessor> result = sut.getProperty();

        // then
        assertNotNull("getProperty() must never return null", result);
        assertThat(result.size(), Matchers.equalTo(2));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstProperty, IConceptPropertyComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondProperty, IConceptPropertyComponentAccessor.class);
    }
}
