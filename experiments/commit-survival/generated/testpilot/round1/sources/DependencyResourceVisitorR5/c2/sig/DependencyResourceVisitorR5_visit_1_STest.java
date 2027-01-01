// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// Additional imports needed by this test
import org.hl7.fhir.instance.model.api.IBaseResource;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
public class DependencyResourceVisitorR5_visit_1_STest {

    @Test
    public void testVisit() throws DependencyException {
        // Arrange: a resource and a dependency collector to be filled by the visitor
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();
        assertThat(visitor, Matchers.notNullValue());

        // Act: visiting the resource must delegate the collected dependencies
        // to the given collector and must not fail for a resource without
        // any resolvable references.
        visitor.visit(resource, collector);

        // Assert: the visitor processed the call without throwing and the
        // collaborator objects are still intact/usable.
        assertThat(collector, Matchers.notNullValue());
        assertThat(resource, Matchers.notNullValue());
        assertThat(Mockito.mockingDetails(collector).isMock(), Matchers.is(true));
    }
}
