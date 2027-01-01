// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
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
        // given a concept set filter component carrying the filtered concept
        // NOTE: in FHIR R4 a ValueSet.ConceptSetFilterComponent has no "concept" element
        //       (that was introduced with R5). The filtered concept is carried by the
        //       plain string element "value" (together with "property" and "op"),
        //       therefore setValue(..) has to be used instead of setConcept(..).
        final ValueSet.ConceptSetFilterComponent component = new ValueSet.ConceptSetFilterComponent();
        component.setValue(CONCEPT_CODE);

        // when the accessor is created for that component
        // NOTE: the accessor requires an IAccessorCache in addition to the component;
        //       reading the plain value does not need a populated cache.
        final ConceptSetFilterComponentAccessorR4 sut =
                new ConceptSetFilterComponentAccessorR4(null, component);

        // then the accessor hands out the value of the filtered concept
        final Optional<String> value = sut.getValue();

        assertThat("getValue() must never return null", value, is(notNullValue()));
        assertTrue("the value of the filter component must be exposed", value.isPresent());
        assertThat("the exposed value is the value of the filter component", value.get(), is(CONCEPT_CODE));

        // and the result is stable for repeated calls
        assertThat(sut.getValue(), is(value));
    }
}
