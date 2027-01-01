// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.CodeSystem;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR4_getProperty_3_STest {

    @Test
    public void testGetProperty() {
        // given: a CodeSystem concept (ConceptDefinitionComponent) that carries two property components
        CodeSystem.ConceptDefinitionComponent conceptDefinition = new CodeSystem.ConceptDefinitionComponent();
        conceptDefinition.setCode("urn:test:concept:first");

        CodeSystem.ConceptDefinitionComponent.PropertyComponent firstProperty =
                new CodeSystem.ConceptDefinitionComponent.PropertyComponent();
        firstProperty.setUrl("http://example.com/concept-definition/property/first");
        conceptDefinition.addProperty(firstProperty);

        CodeSystem.ConceptDefinitionComponent.PropertyComponent secondProperty =
                new CodeSystem.ConceptDefinitionComponent.PropertyComponent();
        secondProperty.setUrl("http://example.com/concept-definition/property/second");
        conceptDefinition.addProperty(secondProperty);

        assertEquals(2, conceptDefinition.getProperty().size());

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(conceptDefinition, accessorCache);

        // when
        ImmutableList<?> properties = accessor.getProperty();

        // then: every property component of the model is exposed as an accessor
        assertNotNull("getProperty() must never return null", properties);
        assertThat(properties, Matchers.hasSize(2));
        assertThat(accessor.getProperty(), Matchers.hasSize(2));
    }
}
