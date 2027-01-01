package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Coding;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ConceptPropertyComponentAccessorR4_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // given a concept property component that carries a value
        final Coding valueCoding = new Coding();
        valueCoding.setSystem("http://example.org/fhir/CodeSystem/test");
        valueCoding.setCode("test-code");
        valueCoding.setDisplay("Test Code");

        final CodeSystem.ConceptPropertyComponent conceptProperty =
                new CodeSystem.ConceptPropertyComponent();
        conceptProperty.setCode("test-code");
        conceptProperty.setValueCoding(valueCoding);

        // when the accessor is created for that property
        final ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(conceptProperty);

        // then the value is delivered as an (always non-null) Optional
        final Optional<?> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertTrue("a populated concept property must yield a value", value.isPresent());
        assertNotNull("the delivered value must not be null", value.get());
    }
}
