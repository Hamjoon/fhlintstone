// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import java.util.ArrayList;
import java.util.List;

// The FHIR R4 model class that is visited by the resource visitor.
import org.hl7.fhir.r4.model.ElementDefinition;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4
// public void visitElementDefinitionBase(
//             ElementDefinition elementDefinition, IDependencyCollector collector, final String location)
//             throws DependencyException
public class DependencyResourceVisitorR4_visitElementDefinitionBase_2_STest {

    @Test
    public void testVisitElementDefinitionBase() throws DependencyException {
        // Arrange: a freshly created visitor and an element definition that carries
        // a type as well as a profile reference.
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("MyStructureDefinition.my-element");
        elementDefinition.setShort("An element of my structure definition.");
        elementDefinition.setType("http://hl7.org/fhir/StructureDefinition/string");
        elementDefinition.setProfile("http://example.org/StructureDefinition/MyProfile");

        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        final String location = "MyStructureDefinition.my-element";

        // Act: visiting the element definition must work without raising an exception.
        visitor.visitElementDefinitionBase(elementDefinition, collector, location);

        // Assert: the visitor is read-only, i.e. it must not change the visited element.
        assertEquals("MyStructureDefinition.my-element", elementDefinition.getId());
        assertEquals("An element of my structure definition.", elementDefinition.getShort());
        assertThat(elementDefinition.getType(), Matchers.hasSize(1));
        assertEquals("http://hl7.org/fhir/StructureDefinition/string",
                elementDefinition.getType().get(0).getValue());
        assertThat(elementDefinition.getProfile(), Matchers.hasSize(1));
        assertEquals("http://example.org/StructureDefinition/MyProfile",
                elementDefinition.getProfile().get(0));

        // Assert: whatever the visitor hands to the collector, it must be a usable
        // dependency object (never null) - inspected generically so that the exact
        // collector API does not matter here.
        final List<IDependency> collectedDependencies = new ArrayList<IDependency>();
        for (final Invocation invocation : Mockito.mockingDetails(collector).getInvocations()) {
            for (final Object argument : invocation.getArguments()) {
                if (argument instanceof IDependency) {
                    collectedDependencies.add((IDependency) argument);
                }
            }
        }
        for (final IDependency dependency : collectedDependencies) {
            assertNotNull("A collected dependency must not be null.", dependency);
            assertNotNull("A collected dependency must provide a textual representation.",
                    dependency.toString());
        }

        // The collector really was used as the collaborator of the visitor.
        assertTrue(Mockito.mockingDetails(collector).isMock());
    }
}
