// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.mockito.invocation.Invocation;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4
// public void visitElementDefinitionType(
//             ElementDefinition elementDefinition, IDependencyCollector collector, final String location)
//             throws DependencyException
public class DependencyResourceVisitorR4_visitElementDefinitionType_3_STest {

    private static final String LOCATION = "StructureDefinition.snapshot.element[7].type[0]";
    private static final String TYPE_CODE = "Observation";
    private static final String PROFILE_URL = "http://hl7.org/fhir/StructureDefinition/vitalsigns";

    @Test
    public void testVisitElementDefinitionType() throws DependencyException {
        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // ------------------------------------------------------------------
        // 1) an element definition that points to a profiled resource type
        // ------------------------------------------------------------------
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("blood-pressure");
        elementDefinition.addType();
        ElementDefinition.TypeRefComponent typeDetail = elementDefinition.getType().get(0);
        typeDetail.setCode(TYPE_CODE);
        typeDetail.getProfile().add(PROFILE_URL);

        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION);

        // the profiled type has to be handed over to the collector as a dependency
        Collection<Invocation> invocations = Mockito.mockingDetails(collector).getInvocations();
        assertThat("a profiled type must be reported to the collector", invocations.size(), Matchers.greaterThan(0));

        Optional<Invocation> dependencyInvocation = invocations.stream()
                .filter(invocation -> Arrays.stream(invocation.getArguments())
                        .anyMatch(argument -> argument instanceof IDependency))
                .findFirst();

        assertTrue("the collector must receive a dependency object", dependencyInvocation.isPresent());
        assertThat("the collector must be called with at least one argument",
                dependencyInvocation.get().getArguments().length, Matchers.greaterThanOrEqualTo(1));

        // ------------------------------------------------------------------
        // 2) an element definition without any type must stay silent
        // ------------------------------------------------------------------
        IDependencyCollector emptyCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitElementDefinitionType(new ElementDefinition(), emptyCollector, LOCATION);

        assertThat("an element definition without types must not create a dependency",
                Mockito.mockingDetails(emptyCollector).getInvocations().size(), Matchers.is(0));
    }
}
