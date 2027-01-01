// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.dependencies.Origin;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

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
        final IDependencyNode dependent = Mockito.mock(IDependencyNode.class);
        Mockito.when(dependent.getResourceURI()).thenReturn("Patient/example-dependent");

        final IDependencyNode dependency = Mockito.mock(IDependencyNode.class);
        Mockito.when(dependency.getResourceURI()).thenReturn("Encounter/example-dependency");

        // the origin is part of the constructor signature - take the first available value
        // and render it exactly the way the enum itself renders it
        final Origin origin = Origin.values()[0];

        final Dependency sut = new Dependency(dependent, dependency, origin, Optional.empty());

        assertThat(sut.toString(), Matchers.is(
                "Dependency [dependent=Patient/example-dependent, "
                        + "dependency=Encounter/example-dependency, "
                        + "origin=" + origin + "]"));

        // sanity check: the rendering is derived from the current state of the instance
        Mockito.verify(dependent).getResourceURI();
        Mockito.verify(dependency).getResourceURI();
    }
}
