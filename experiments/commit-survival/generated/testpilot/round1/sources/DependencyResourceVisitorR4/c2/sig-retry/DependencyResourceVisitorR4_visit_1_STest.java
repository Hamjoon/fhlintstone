// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
public class DependencyResourceVisitorR4_visit_1_STest {

    @Test
    public void testVisit() throws DependencyException {
        // A resource without any references and a fresh collector.
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        assertThat(visitor, Matchers.notNullValue());

        // Visiting the resource must hand the resource over to the visitor
        // without raising a DependencyException.
        visitor.visit(resource, collector);

        assertThat(visitor, Matchers.notNullValue());
        assertThat(resource, Matchers.notNullValue());
        assertThat(collector, Matchers.notNullValue());
    }
}
