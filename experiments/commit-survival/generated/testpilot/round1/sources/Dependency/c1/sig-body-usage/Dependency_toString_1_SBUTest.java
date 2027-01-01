// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.Dependency
// public String toString()
// @Override
//     public String toString() {
//         return "Dependency [dependent=" + this.dependent.getResourceURI() + ", dependency="
//                 + this.dependency.getResourceURI() + ", origin=" + this.origin + "]";
//     }
public class Dependency_toString_1_SBUTest {

    @Test
    public void testToString() {
        // collaborators: only getResourceURI() is relevant for the rendered string
        final Resource dependent = Mockito.mock(Resource.class);
        Mockito.when(dependent.getResourceURI()).thenReturn("Patient/example-dependent");

        final Resource dependency = Mockito.mock(Resource.class);
        Mockito.when(dependency.getResourceURI()).thenReturn("Encounter/example-dependency");

        final Dependency sut = new Dependency();
        sut.setDependent(dependent);
        sut.setDependency(dependency);
        sut.setOrigin("encounter");

        assertThat(sut.toString(), Matchers.is(
                "Dependency [dependent=Patient/example-dependent, "
                        + "dependency=Encounter/example-dependency, "
                        + "origin=encounter]"));

        // sanity check: the rendering is derived from the current state of the instance
        Mockito.verify(dependent).getResourceURI();
        Mockito.verify(dependency).getResourceURI();
    }
}
