// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
public class DependencyResourceVisitorR5_visit_1_STest {

    @Test
    public void testVisit() {
        // Arrange: a visitor under test plus mocked collaborator objects.
        final DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();
        assertThat(visitor, Matchers.notNullValue());

        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.fhirType()).thenReturn("Patient");

        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        assertThat(collector, Matchers.notNullValue());

        // Act: visiting a plain (reference free) resource must be handled
        // without signalling a dependency problem.
        try {
            visitor.visit(resource, collector);
        } catch (DependencyException e) {
            fail("visit() must not report a DependencyException for a resource "
                    + "that carries no references, but threw: " + e);
        }

        // Assert: the visited resource and the collector are still intact,
        // i.e. the visitor did not consume or replace them.
        assertThat(resource, Matchers.notNullValue());
        assertThat(collector, Matchers.notNullValue());
        assertEquals("Patient", resource.fhirType());

        // Nothing else may be demanded of the collaborators: the visit call
        // simply completed.
        Mockito.verifyNoMoreInteractions(collector);
    }
}
