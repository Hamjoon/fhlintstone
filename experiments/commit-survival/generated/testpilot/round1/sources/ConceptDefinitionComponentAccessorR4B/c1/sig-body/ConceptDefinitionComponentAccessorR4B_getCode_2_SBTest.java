// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;

import org.hl7.fhir.r4b.model.ConceptDefinitionComponent;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.concept.hasCode()) {
//             return Optional.of(this.concept.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptDefinitionComponentAccessorR4B_getCode_2_SBTest {

    @Test
    public void testGetCode() {
        // --- case 1: the concept carries a code -> the code is returned ---
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setSystem("http://terminology.hl7.org/CodeSystem/test-system");
        concept.setCode("test-code");
        concept.setDisplay("Test Code");

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(concept, Mockito.mock(IAccessorCache.class));

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("a concept with a code must return a present Optional", code.isPresent());
        assertEquals("test-code", code.get());
        assertThat(code, Matchers.equalTo(Optional.of("test-code")));

        // --- case 2: the concept has no code -> an empty Optional is returned ---
        ConceptDefinitionComponent emptyConcept = new ConceptDefinitionComponent();
        emptyConcept.setDisplay("Only Display");

        ConceptDefinitionComponentAccessorR4B emptyAccessor =
                new ConceptDefinitionComponentAccessorR4B(emptyConcept, Mockito.mock(IAccessorCache.class));

        Optional<String> emptyCode = emptyAccessor.getCode();

        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("a concept without a code must return an empty Optional", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.<String>empty()));
    }
}
