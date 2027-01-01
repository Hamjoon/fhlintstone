package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.ConceptProperty;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ConceptPropertyComponentAccessorR4_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // given a concept property that carries a value
        final ConceptProperty conceptProperty = new ConceptProperty();
        conceptProperty.setValueCodeableConcept(
                new CodeableConcept(
                        "http://example.org/fhir/CodeSystem/test",
                        "test-code",
                        "Test Code"));

        // when the accessor is created for that property
        final ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(conceptProperty);

        // then the value is delivered as an (always non-null) Optional
        final Optional<?> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertTrue("a populated ConceptProperty must yield a value accessor", value.isPresent());
        assertNotNull("the delivered value accessor must not be null", value.get());
    }
}
