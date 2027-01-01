// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Questionnaire;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptDefinitionComponentAccessorR4_getCode_2_SUTest {

    @Test
    public void testGetCode() {
        // given a component that carries a coded value
        final Coding coding = new Coding(
                "http://terminology.hl7.org/CodeSystem/questionnaire-item",
                "male-only",
                "Male only");

        final Questionnaire.QuestionnaireItemComponent component =
                new Questionnaire.QuestionnaireItemComponent();
        component.setCode(coding);

        // when the accessor is created for that component
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(component);

        // then the code of the assigned coding is exposed as an Optional
        final Optional<String> code = accessor.getCode();

        assertThat("getCode() must never return null", code, Matchers.notNullValue());
        assertThat("getCode() must return the code of the assigned coding",
                code, Matchers.is(Optional.of("male-only")));
        assertEquals("male-only", code.orElse(null));
        assertTrue("the returned code must not be blank",
                code.map(String::isBlank).orElse(Boolean.TRUE) == Boolean.FALSE);
    }
}
