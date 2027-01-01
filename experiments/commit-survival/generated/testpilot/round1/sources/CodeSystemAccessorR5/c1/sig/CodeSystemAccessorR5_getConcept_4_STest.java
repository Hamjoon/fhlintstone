// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Collections;

import org.hl7.fhir.r5.model.CodeSystem;

import org.junit.Test;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR5_getConcept_4_STest {

    @Test
    public void testGetConcept() {
        // --- given: a code system resource holding two concepts -------------------
        CodeSystem.ConceptDefinitionComponent firstConcept =
                new CodeSystem.ConceptDefinitionComponent();
        firstConcept.setCode("concept-a");
        firstConcept.setDisplay("Concept A");

        CodeSystem.ConceptDefinitionComponent secondConcept =
                new CodeSystem.ConceptDefinitionComponent();
        secondConcept.setCode("concept-b");
        secondConcept.setDisplay("Concept B");

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(firstConcept);
        codeSystem.addConcept(secondConcept);

        // --- when / then: every concept is exposed as an accessor -----------------
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(codeSystem);

        assertNotNull("getConcept() must never return null", accessor.getConcept());
        assertThat("all concepts of the code system must be exposed",
                accessor.getConcept(), Matchers.hasSize(2));
        assertThat("no wrapped concept may be null",
                accessor.getConcept(), Matchers.everyItem(Matchers.notNullValue()));

        // --- and: a code system without concepts yields an empty list -------------
        CodeSystem emptyCodeSystem = new CodeSystem();
        Mockito.verifyNoInteractions(Mockito.mock(CodeSystem.class)); // keep mock framework warm

        CodeSystemAccessorR5 emptyAccessor = new CodeSystemAccessorR5(emptyCodeSystem);

        assertNotNull("getConcept() must never return null for a concept-less code system",
                emptyAccessor.getConcept());
        assertThat("a code system without concepts must map to an empty list",
                emptyAccessor.getConcept(), Matchers.empty());
        assertEquals(Collections.emptyList().size(), emptyAccessor.getConcept().size());
    }
}
