// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.ConceptDefinitionPropertyComponent;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR4B_getProperty_3_STest {

    @Test
    public void testGetProperty() {
        // given - a concept definition component that carries exactly one property
        final ConceptDefinitionPropertyComponent propertyComponent = new ConceptDefinitionPropertyComponent();

        final CodeableConcept code = new CodeableConcept();
        code.addCoding(new Coding("http://terminology.hl7.org/CodeSystem/example", "example-code", "Example Code"));
        propertyComponent.setCode(code);

        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.addProperty(propertyComponent);

        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // when
        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(component, accessorCache);

        // then
        assertNotNull("getProperty() must never return null", accessor.getProperty());
        assertThat("getProperty() must expose exactly one property accessor",
                accessor.getProperty(), Matchers.hasSize(1));
        assertThat("the exposed property accessor must not be null",
                accessor.getProperty().get(0), Matchers.notNullValue());
    }
}
