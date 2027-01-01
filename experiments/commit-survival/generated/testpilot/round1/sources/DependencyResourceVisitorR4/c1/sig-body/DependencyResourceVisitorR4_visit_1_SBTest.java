// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests {@link DependencyResourceVisitorR4#visit(IBaseResource, IDependencyCollector)}.
 */
public class DependencyResourceVisitorR4_visit_1_SBTest {

    @Test
    public void testVisit() throws Exception {
        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // A resource implementation which is neither a StructureDefinition, a ValueSet nor a
        // CodeSystem falls into the default branch of the switch statement. Such a resource is
        // only reported as "unknown" (warning) and must never be checked for dependencies,
        // therefore the collector must stay completely untouched.
        IBaseResource unsupportedResource = Mockito.mock(IBaseResource.class);
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // visiting must not blow up for an unsupported resource implementation
        visitor.visit(unsupportedResource, collector);

        assertEquals("Unknown resource implementations must not be checked for dependencies",
                0, Mockito.mockingDetails(collector).getInvocations().size());
    }
}
