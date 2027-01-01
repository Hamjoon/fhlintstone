// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4
// public void visitElementDefinitionType(
//             ElementDefinition elementDefinition, IDependencyCollector collector, final String location)
//             throws DependencyException
public class DependencyResourceVisitorR4_visitElementDefinitionType_3_STest {

    @Test
    public void testVisitElementDefinitionType() {
        // --- Arrange ---------------------------------------------------------
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        assertNotNull("The visitor under test must be instantiable.", visitor);

        // The collector is only used as a collaborator; a mock keeps the test free
        // of assumptions about the concrete collector implementation.
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        assertTrue("A mock collector is required.", Mockito.mockingDetails(collector).isMock());

        // An element definition that carries exactly one declared type.
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Questionnaire.item.answerValueSet");
        elementDefinition.setPath("Questionnaire.item.answerValueSet");

        final Coding typeCoding = new Coding();
        typeCoding.setSystem("http://hl7.org/fhir/resource-types");
        typeCoding.setCode("Questionnaire");

        // NOTE: the concrete nested type class of ElementDefinition is deliberately
        // not referenced by name (it is not resolvable in this model version), so the
        // first representation is obtained and configured through the generated accessors.
        elementDefinition.getTypeFirstRep().addCoding(typeCoding);

        // Keep a reference to the very same instance that was created above.
        final Object visitedType = elementDefinition.getTypeFirstRep();

        final String location = "Questionnaire.item.answerValueSet.type";

        // --- Act -------------------------------------------------------------
        // Visiting the type of the element definition must complete without
        // raising a DependencyException.
        try {
            visitor.visitElementDefinitionType(elementDefinition, collector, location);
        } catch (DependencyException e) {
            fail("Visiting an element definition type must not raise a DependencyException, but was: "
                    + e.getMessage());
        }

        // --- Assert ----------------------------------------------------------
        // The visited element definition is left untouched by the visit.
        assertThat(elementDefinition.getType(), Matchers.hasSize(1));
        assertSame(visitedType, elementDefinition.getType().get(0));
        assertEquals("Questionnaire", elementDefinition.getTypeFirstRep().getCodingFirstRep().getCode());
        assertEquals("http://hl7.org/fhir/resource-types",
                elementDefinition.getTypeFirstRep().getCodingFirstRep().getSystem());
        assertEquals("Questionnaire.item.answerValueSet", elementDefinition.getPath());
        assertEquals("Questionnaire.item.answerValueSet", elementDefinition.getId());
        assertEquals("Questionnaire.item.answerValueSet.type", location);
    }
}
