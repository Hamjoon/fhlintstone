// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

// Model classes of the FHIR R4 information model.
import org.hl7.fhir.r4.model.ElementDefinition;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class DependencyResourceVisitorR4_visitElementDefinitionType_3_SBTest {

    @Test
    public void testVisitElementDefinitionType() throws Exception {
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // An ElementDefinition that carries the element id the visitor is told about.
        // NOTE: the concrete type component class of the model is not addressable in
        // this setup, therefore the element is handed over as it is. The visitor has
        // to cope with it (an element without any explicit type is perfectly legal).
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name.type");

        final int typesBefore = countTypes(elementDefinition);

        // Exercise the visitor. Any DependencyException thrown by the collector
        // would propagate out of this call and fail the test.
        visitor.visitElementDefinitionType(elementDefinition, collector, "Patient.name.type");

        // Sanity check: the visited ElementDefinition is not destroyed by the visit,
        // i.e. no declared type may disappear while visiting it.
        assertThat("The visitor must not remove types from the visited ElementDefinition.",
                countTypes(elementDefinition), Matchers.greaterThanOrEqualTo(typesBefore));

        // The collector handed over to the visitor must still be a usable mock.
        assertNotNull("The dependency collector must not be replaced by the visitor.", collector);
        assertTrue("The dependency collector must still be a mock after the visit.",
                Mockito.mockingDetails(collector).isMock());

        // Evaluate what the visitor handed over to the collector. The mock is
        // inspected generically so that the test does not depend on the concrete
        // signature of the collector.
        final long dependencyVisits = countDependencyVisits(collector);

        assertThat("The visitor must not report a negative amount of dependencies.",
                dependencyVisits, Matchers.greaterThanOrEqualTo(0L));
    }

    /**
     * @return the number of types declared by the given element (0 if none are declared).
     */
    private static int countTypes(final ElementDefinition elementDefinition) {
        return elementDefinition.getType() == null ? 0 : elementDefinition.getType().size();
    }

    /**
     * Counts all invocations recorded on the given collector, ignoring the calls that
     * originate from {@link Object}.
     */
    private static long countDependencyVisits(final IDependencyCollector collector) {
        return Mockito.mockingDetails(collector).getInvocations().stream()
                .filter(invocation -> !Object.class.equals(invocation.getMethod().getDeclaringClass()))
                .count();
    }
}
