// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ConceptDefinition;
import org.hl7.fhir.r4b.model.ConceptProperty;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4B_getProperty_3_SBTest {

    @Test
    public void testGetProperty() {
        // given --------------------------------------------------------------
        // A concept definition component that carries two property components.
        final ConceptDefinition.ConceptDefinitionComponent concept =
                new ConceptDefinition.ConceptDefinitionComponent();
        final ConceptProperty.ConceptPropertyComponent firstProperty =
                new ConceptProperty.ConceptPropertyComponent();
        final ConceptProperty.ConceptPropertyComponent secondProperty =
                new ConceptProperty.ConceptPropertyComponent();
        concept.addProperty(firstProperty);
        concept.addProperty(secondProperty);

        // The accessors that the cache hands out for the single property components.
        final IConceptPropertyComponentAccessor firstAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        final IConceptPropertyComponentAccessor secondAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // Resolve the returned accessor by identity, so that equal (but different)
        // property components are still mapped to their own accessor.
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0) == firstProperty
                        ? firstAccessor
                        : secondAccessor);

        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(concept, cache);

        // when ---------------------------------------------------------------
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        // then ---------------------------------------------------------------
        assertNotNull("getProperty() must never return null", result);
        assertThat(result, Matchers.instanceOf(ImmutableList.class));
        assertThat("every property component must be mapped to an accessor",
                result, Matchers.hasSize(2));
        assertThat("the accessors must keep the order of the property components",
                result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }
}
