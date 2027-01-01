// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// usage #1
//         final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
//         if (sampleResource.isPresent()) {
//             final var patient = context.newJsonParser().parseResource(SpecializedPatient.class, sampleResource.get());
// 
//             logger.info(
//                     "Resource is a SpecializedPatient with ID {} named {}",
//                     patient.getId(),
//                     patient.getNameFirstRep().getText());
//             logger.info(
//                     "The assigned phonetic letters are {}",
//                     patient.getPhonetic().stream().map(l -> l.getValue()).toList());
//             logger.info("The color preference data is:");
//             final var color = patient.getColor();
//             if (color.hasBasicColor()) {
//                 logger.info(
//                         "  Basic color: {} ({})",
//                         color.getBasicColor().getCode(),
//                         color.getBasicColor().getDisplay());
//             }
//             if (color.hasFullColor()) {
// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<String> getValue()
public class ConceptSetFilterComponentAccessorR4B_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // given - a concept set filter component carrying a value
        final var component = new ValueSet.ConceptSetFilterComponent();
        component.setCode("concept");
        component.setOp("=");
        component.setValue("urn:oid:1.2.276.0.76.11.719");

        final var accessor = new ConceptSetFilterComponentAccessorR4B(component);

        // when
        final Optional<String> value = accessor.getValue();

        // then - the value of the wrapped component is exposed as an Optional
        assertNotNull("getValue() must never return null", value);
        assertTrue("the value must be present", value.isPresent());
        assertEquals("urn:oid:1.2.276.0.76.11.719", value.get());
        assertThat(value, Matchers.equalTo(Optional.of("urn:oid:1.2.276.0.76.11.719")));

        // and - a component without a value results in an empty Optional
        final var emptyComponent = new ValueSet.ConceptSetFilterComponent();
        emptyComponent.setCode("concept");
        emptyComponent.setOp("=");

        final var emptyAccessor = new ConceptSetFilterComponentAccessorR4B(emptyComponent);

        final Optional<String> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertFalse("a missing value must be reported as empty", emptyValue.isPresent());
        assertThat(emptyValue, Matchers.equalTo(Optional.<String>empty()));
    }
}
