// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
// @Override
//     public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException {
//         logger.entry(resource);
//         switch (resource) {
//             case final StructureDefinition structureDefinition -> visitStructureDefinition(
//                     structureDefinition, collector);
//             case final ValueSet valueSet -> visitValueSet(valueSet, collector);
//             case final CodeSystem codeSystem -> visitCodeSystem(codeSystem, collector);
//             default -> logger.warn(
//                     "Unknown resource implementation {} is not checked for dependencies",
//                     resource.getClass().getCanonicalName());
//         }
//         logger.exit();
//     }
public class DependencyResourceVisitorR4B_visit_1_SBTest {

    @Test
    public void testVisit() throws DependencyException {
        // Arrange
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // A resource that is neither a StructureDefinition, a ValueSet nor a CodeSystem
        // ends up in the default branch of the switch and therefore has to be ignored.
        IBaseResource unknownResource = Mockito.mock(IBaseResource.class);

        // Act - visiting an unsupported resource implementation must not fail
        visitor.visit(unknownResource, collector);

        // Assert - the visitor completed without collecting any dependency
        Mockito.verifyNoMoreInteractions(collector);
        assertThat("Unknown resources are not checked for dependencies",
                Mockito.mockingDetails(collector).getInvocations(),
                Matchers.empty());
    }
}
