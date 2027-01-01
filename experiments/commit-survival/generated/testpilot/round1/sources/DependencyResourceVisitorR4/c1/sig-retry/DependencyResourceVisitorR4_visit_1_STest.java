package de.fhlintstone.accessors.dependencies;

import java.util.Collection;

import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Reference;
import org.junit.Test;

import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link DependencyResourceVisitorR4#visit} for the R4 model.
 *
 * <p>A dependency visitor walks the given resource and hands every reference it
 * finds to the {@link IDependencyCollector} (each collected dependency carries
 * an {@link IDependency.Origin}). Therefore visiting a resource that contains a
 * reference must lead to at least one interaction with the collector.</p>
 */
public class DependencyResourceVisitorR4_visit_1_STest {

    @Test
    public void testVisit() throws Exception {
        // given
        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        Patient patient = new Patient();
        patient.setId("Patient/example");
        patient.addLink().setOther(new Reference("Patient/other"));

        // when
        visitor.visit(patient, collector);

        // then: the visitor must have reported the discovered dependency
        Collection<Invocation> invocations = Mockito.mockingDetails(collector).getInvocations();
        assertNotNull("the collector must have been used", invocations);
        assertFalse("visit() should have collected the reference contained in the patient",
                invocations.isEmpty());
    }
}
