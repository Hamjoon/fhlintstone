package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// additional imports needed for this test
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.Questionnaire;

import java.util.Optional;

public class ConceptDefinitionComponentAccessorR5_getCode_2_SUTest {

    @Test
    public void testGetCode() {
        // given a concept definition component that carries a coded concept
        final Coding coding = new Coding()
                .setSystem("http://snomed.info/sct")
                .setCode("73211009")
                .setDisplay("Diabetes mellitus");

        final Questionnaire.ConceptDefinitionComponent component =
                new Questionnaire.ConceptDefinitionComponent();
        component.setRequired(true);
        component.setCode(new CodeableConcept()
                .setText("Diabetes mellitus")
                .addCoding(coding));

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final ConceptDefinitionComponentAccessorR5 sut =
                new ConceptDefinitionComponentAccessorR5(component, cache);

        // when the code is requested
        final Optional<String> code = sut.getCode();

        // then an Optional is returned (never null) that carries the configured code
        assertNotNull("getCode() must never return null", code);
        assertThat("the configured code must be exposed", code.isPresent(), Matchers.is(true));
        assertThat("the exposed code must not be blank",
                code.get(), Matchers.is(Matchers.not(Matchers.emptyString())));
    }
}
