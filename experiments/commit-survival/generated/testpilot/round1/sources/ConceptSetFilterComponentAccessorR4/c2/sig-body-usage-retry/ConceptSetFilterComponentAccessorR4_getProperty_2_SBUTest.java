package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.*;

public class ConceptSetFilterComponentAccessorR4_getProperty_2_SBUTest {

    @Test
    public void testGetProperty() {
        // given a filter component without any property set
        ValueSet.ConceptSetFilterComponent filter = new ValueSet.ConceptSetFilterComponent();
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(null, filter);

        // when/then: no property is available -> Optional.empty()
        assertThat(accessor.getProperty(), equalTo(Optional.<String>empty()));

        // given a filter component with a property set
        filter.setProperty("http://example.com/valueset#someProperty");

        // when/then: the property is returned wrapped in an Optional
        assertThat(accessor.getProperty(), equalTo(Optional.of("http://example.com/valueset#someProperty")));
    }
}
