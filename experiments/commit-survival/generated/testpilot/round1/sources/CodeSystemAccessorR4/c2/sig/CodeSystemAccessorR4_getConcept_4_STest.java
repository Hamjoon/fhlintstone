// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4.model.CodeSystem;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR4_getConcept_4_STest {

    @Test
    public void testGetConcept() {
        CodeSystem.ConceptDefinitionComponent active = new CodeSystem.ConceptDefinitionComponent();
        active.setCode("active");
        active.setDisplay("Active");

        CodeSystem.ConceptDefinitionComponent inactive = new CodeSystem.ConceptDefinitionComponent();
        inactive.setCode("inactive");
        inactive.setDisplay("Inactive");

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("value-set-example");
        codeSystem.addConcept(active);
        codeSystem.addConcept(inactive);

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(codeSystem);

        List<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // the accessor always delivers a list - never null
        assertNotNull("getConcept() must not return null", concepts);

        // one accessor per concept of the wrapped code system
        assertThat("one accessor per concept", concepts, Matchers.hasSize(2));
        assertThat("no null accessors", concepts, Matchers.everyItem(Matchers.notNullValue()));

        // the declared return type is an ImmutableList, therefore the result must not be modifiable
        try {
            concepts.addAll(concepts);
            fail("getConcept() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list is immutable
        }

        // repeated calls deliver the same content
        assertThat("getConcept() is stable", accessor.getConcept(), Matchers.hasSize(2));

        // a code system without concepts results in an empty list
        CodeSystemAccessorR4 emptyAccessor = new CodeSystemAccessorR4(new CodeSystem());
        List<IConceptDefinitionComponentAccessor> emptyConcepts = emptyAccessor.getConcept();
        assertNotNull("getConcept() must not return null for a code system without concepts", emptyConcepts);
        assertThat("no concepts available", emptyConcepts, Matchers.empty());
    }
}
