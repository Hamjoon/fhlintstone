// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.instance.model.api.IIdType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
public class DependencyResourceVisitorR4B_visit_1_STest {

    @Test
    public void testVisit() {
        try {
            // Given: a resource that does not contain any reference to another resource
            IIdType idType = Mockito.mock(IIdType.class);
            Mockito.when(idType.getValue()).thenReturn("Patient/4711");
            Mockito.when(idType.getIdPart()).thenReturn("4711");

            IBaseResource resource = Mockito.mock(IBaseResource.class);
            Mockito.when(resource.fhirType()).thenReturn("Patient");
            Mockito.when(resource.getId()).thenReturn("Patient/4711");
            Mockito.when(resource.getIdElement()).thenReturn(idType);

            IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

            // When: the resource is handed to the visitor
            DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
            visitor.visit(resource, collector);

            // Then: the visitor has processed its inputs (either the resource itself or the
            // collector it hands the gathered dependencies to) without signalling an error
            int interactions = Mockito.mockingDetails(resource).getInvocations().size()
                    + Mockito.mockingDetails(collector).getInvocations().size();
            assertThat(interactions, Matchers.greaterThan(0));
        } catch (DependencyException e) {
            fail("Visiting a resource without any reference must not fail, but was: " + e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception while visiting the resource: " + e);
        }
    }
}
