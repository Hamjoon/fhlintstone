// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ConceptSetFilterComponent;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR4_getProperty_2_STest {

    @Test
    public void testGetProperty() {
        // given a concept set filter component carrying a property
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();

        final CodeableConcept property = new CodeableConcept();
        property.setText("property-text");
        property.addCoding(new Coding()
                .setSystem("http://terminology.hl7.org/CodeSystem/test-system")
                .setCode("property-code")
                .setDisplay("property-display"));

        component.setProperty(property);

        final ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(component, Mockito.mock(IAccessorCache.class));

        // when the property is requested
        final Optional<String> result = accessor.getProperty();

        // then a value is delivered instead of an empty optional
        assertTrue("getProperty() must return a value if a property is set", result.isPresent());
        assertNotNull("getProperty() must not return null content", result.get());
        assertFalse("getProperty() must not return an empty string", result.get().isEmpty());
        assertThat(result.get(), Matchers.oneOf("property-text", "property-code", "property-display"));

        // and no value is delivered if no property is set at all
        final ConceptSetFilterComponent emptyComponent = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 emptyAccessor =
                new ConceptSetFilterComponentAccessorR4(emptyComponent, Mockito.mock(IAccessorCache.class));

        assertThat(emptyAccessor.getProperty(), Matchers.equalTo(Optional.<String>empty()));
    }
}
