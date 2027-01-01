package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptPropertyComponentAccessorR5_getCode_1_SBUTest {

    @Test
    public void testGetCode() {
        // given a concept property component that carries a code
        final CodeSystem.ConceptPropertyComponent property = new CodeSystem.ConceptPropertyComponent();
        property.setCode("http://example.org/fhir/CodeSystem/test#test-code");

        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(null, property);

        // when
        final Optional<String> code = accessor.getCode();

        // then the configured code is returned
        assertThat("The accessor must return the code of the wrapped property.",
                code, Matchers.equalTo(Optional.of("http://example.org/fhir/CodeSystem/test#test-code")));
        assertTrue("The returned optional must be present.", code.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test#test-code", code.get());

        // given a concept property component without any code
        final ConceptPropertyComponentAccessorR5 accessorWithoutCode =
                new ConceptPropertyComponentAccessorR5(null, new CodeSystem.ConceptPropertyComponent());

        // when
        final Optional<String> codeWithoutCode = accessorWithoutCode.getCode();

        // then an empty optional is returned
        assertThat("An empty property must result in an empty optional.",
                codeWithoutCode, Matchers.equalTo(Optional.<String>empty()));
        assertFalse("The returned optional must not be present.", codeWithoutCode.isPresent());
    }
}
