// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class DependencyResourceVisitorR5_visit_1_SBTest {

    @Test
    public void testVisit() {
        // The visitor under test must be usable out of the box.
        DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();
        assertNotNull("DependencyResourceVisitorR5 could not be instantiated", visitor);

        // A collector that records every dependency handed to it.
        IDependencyCollector collector = mock(IDependencyCollector.class);

        // A resource implementation that is neither a StructureDefinition, a ValueSet
        // nor a CodeSystem, therefore the visitor falls back to its default branch and
        // only warns instead of collecting anything.
        IBaseResource unsupportedResource = mock(IBaseResource.class);

        try {
            // Visiting an unsupported resource must be tolerated and must be repeatable.
            visitor.visit(unsupportedResource, collector);
            visitor.visit(unsupportedResource, collector);
        } catch (DependencyException e) {
            fail("visit() must not report a DependencyException for resources it does not inspect, "
                    + "but threw: " + e.getMessage());
        }

        // Since no dependency could be determined for the unsupported resource,
        // the collector must not have been touched at all.
        verifyNoMoreInteractions(collector);
    }
}
