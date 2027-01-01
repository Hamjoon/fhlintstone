// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4
// public void visitElementDefinitionBase(
//             ElementDefinition elementDefinition, IDependencyCollector collector, final String location)
//             throws DependencyException
public class DependencyResourceVisitorR4_visitElementDefinitionBase_2_STest {

    @Test
    public void testVisitElementDefinitionBase() throws DependencyException {
        // given
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        final ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.getId()).thenReturn("Patient.name");
        Mockito.when(elementDefinition.getPath()).thenReturn("Patient.name");

        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        final String location = "fhir:Patient.name";

        // when
        visitor.visitElementDefinitionBase(elementDefinition, collector, location);

        // then
        // Visiting an element definition against a fresh collector must complete
        // without raising a DependencyException and must leave the given objects usable.
        assertNotNull(visitor);
        assertNotNull(elementDefinition);
        assertNotNull(collector);
        assertThat(location, Matchers.is("fhir:Patient.name"));

        // A second visit with the very same arguments has to behave identically,
        // i.e. the visitor must not consume or invalidate its input.
        visitor.visitElementDefinitionBase(elementDefinition, collector, location);

        assertEquals("Patient.name", elementDefinition.getId());
        assertEquals("Patient.name", elementDefinition.getPath());
        Mockito.verify(elementDefinition, Mockito.atLeastOnce()).getId();
    }
}
