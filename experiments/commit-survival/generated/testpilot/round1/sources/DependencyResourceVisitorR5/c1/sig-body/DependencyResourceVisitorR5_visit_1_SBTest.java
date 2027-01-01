// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r5.model.IBaseResource;
import org.hl7.fhir.r5.model.Patient;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
public class DependencyResourceVisitorR5_visit_1_SBTest {

    @Test
    public void testVisit() throws DependencyException {
        // given
        DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();
        assertNotNull("the visitor under test must be instantiated", visitor);

        // a resource whose implementation is neither a StructureDefinition,
        // a ValueSet nor a CodeSystem falls into the default branch of visit(...)
        IBaseResource resource = new Patient();

        IDependencyCollector collector = mock(IDependencyCollector.class);

        // when
        visitor.visit(resource, collector);

        // then
        // unknown resource implementations are only logged - no dependency is
        // collected and no DependencyException is thrown
        verifyNoInteractions(collector);
    }
}
