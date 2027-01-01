// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.IBaseResource;
import org.hl7.fhir.r4.model.Patient;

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

    /**
     * Tests {@link DependencyResourceVisitorR4B#visit(IBaseResource, IDependencyCollector)}.
     *
     * <p>The visitor only inspects {@code StructureDefinition}, {@code ValueSet} and
     * {@code CodeSystem} resources. Every other {@link IBaseResource} implementation falls into
     * the {@code default} branch of the switch statement, which merely logs a warning and leaves
     * the dependency collector untouched. Therefore a {@link Patient} - a resource type that is
     * not supported by this visitor - must be passed through without collecting any dependency
     * and without raising a {@link DependencyException}.
     */
    @Test
    public void testVisit() throws DependencyException {
        // given
        final DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // a resource implementation that is NOT a StructureDefinition, ValueSet or CodeSystem
        final IBaseResource unsupportedResource = new Patient();
        unsupportedResource.getIdElement().initWithResourceId("test-patient");
        assertThat(unsupportedResource, Matchers.instanceOf(Patient.class));

        // when
        visitor.visit(unsupportedResource, collector);

        // then
        // the unknown resource implementation is only reported via the logger,
        // hence nothing at all must be handed to the dependency collector
        Mockito.verifyNoMoreInteractions(collector);
        Mockito.verifyZeroInteractions(collector);
    }
}
