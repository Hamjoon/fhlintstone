package de.fhlintstone.accessors.model;

import java.util.Arrays;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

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
        // "ConceptDefinition" is the nested backbone CodeSystem.ConceptDefinitionComponent,
        // whose repeated "property" children are the concept property components.
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();

        Base firstProperty = concept.addProperty();
        firstProperty.setId("property-1");
        Base secondProperty = concept.addProperty();
        secondProperty.setId("property-2");

        assertEquals(2, concept.getProperty().size());
        assertSame(firstProperty, concept.getProperty().get(0));
        assertSame(secondProperty, concept.getProperty().get(1));

        IConceptPropertyComponentAccessor firstAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        IConceptPropertyComponentAccessor secondAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // Resolve by identity so the test does not depend on the model's equals() behaviour.
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenAnswer(invocation -> {
                    Object component = invocation.getArguments()[0];
                    if (component == firstProperty) {
                        return firstAccessor;
                    }
                    if (component == secondProperty) {
                        return secondAccessor;
                    }
                    return null;
                });

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(concept, cache);

        // when
        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        // then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertEquals(Arrays.asList(firstAccessor, secondAccessor), result);

        Mockito.verify(cache)
                .getAccessor(Mockito.same(firstProperty), Mockito.eq(IConceptPropertyComponentAccessor.class));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(secondProperty), Mockito.eq(IConceptPropertyComponentAccessor.class));
    }
}
