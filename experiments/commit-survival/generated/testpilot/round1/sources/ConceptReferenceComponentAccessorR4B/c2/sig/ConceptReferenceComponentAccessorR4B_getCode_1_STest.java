// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ConceptMap;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptReferenceComponentAccessorR4B_getCode_1_STest {

    @Test
    public void testGetCode() {
        // given: a ConceptReference component carrying a code
        ConceptMap.Groupable.ConceptReference conceptReference = new ConceptMap.Groupable.ConceptReference();
        conceptReference.setCode("http://terminology.example.org/fhir/CodeSystem/test#code-1");

        // when: the accessor is created for that component
        ConceptReferenceComponentAccessorR4B accessor = new ConceptReferenceComponentAccessorR4B(conceptReference);

        // then: the code is exposed as an Optional holding the plain String value
        assertNotNull("getCode() must never return null", accessor.getCode());
        assertThat(accessor.getCode(), equalTo(Optional.of("http://terminology.example.org/fhir/CodeSystem/test#code-1")));
        assertEquals(Optional.of("http://terminology.example.org/fhir/CodeSystem/test#code-1"), accessor.getCode());
        assertEquals("http://terminology.example.org/fhir/CodeSystem/test#code-1",
                accessor.getCode().orElse(null));
    }
}
