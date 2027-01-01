package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ConceptPropertyComponent;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptPropertyComponentAccessorR4B_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        // Arrange: a concept property component without any code
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR4B accessor = new ConceptPropertyComponentAccessorR4B(property);

        // Act & Assert: no code is set -> the accessor must return an empty Optional
        Optional<String> expectedEmpty = Optional.empty();
        assertThat(accessor.getCode(), Matchers.is(expectedEmpty));

        // Arrange: set a code on the underlying property
        property.setCode("test-code");

        // Act & Assert: the code is present -> the accessor must return it wrapped in an Optional
        Optional<String> expectedPresent = Optional.of("test-code");
        assertThat(accessor.getCode(), Matchers.is(expectedPresent));
    }
}
