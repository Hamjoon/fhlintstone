// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertTrue;

public class ConceptSetFilterComponentAccessorR4_getValue_3_SUTest {

    private static final String CONCEPT_SYSTEM = "http://fhlintstone.de/fhir/CodeSystem/concept-set-filter-test";
    private static final String CONCEPT_CODE = "urn:oid:1.2.276.0.76.11.422";
    private static final String CONCEPT_DISPLAY = "Test Concept";

    @Test
    public void testGetValue() {
        // given a concept set filter component carrying a concept (coding)
        final Coding concept = new Coding(CONCEPT_SYSTEM, CONCEPT_CODE, CONCEPT_DISPLAY);
        final ValueSet.ConceptSetFilterComponent component = new ValueSet.ConceptSetFilterComponent();
        component.setConcept(concept);

        // when the accessor is created for that component
        final ConceptSetFilterComponentAccessorR4 sut = new ConceptSetFilterComponentAccessorR4(component);

        // then the accessor hands out the value of the filtered concept
        final Optional<String> value = sut.getValue();

        assertThat("getValue() must never return null", value, is(notNullValue()));
        assertTrue("the concept of the filter component must be exposed", value.isPresent());
        assertThat("the exposed value is the code of the concept", value.get(), is(CONCEPT_CODE));

        // and the result is stable for repeated calls
        assertThat(sut.getValue(), is(value));
    }
}
