// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Optional;

// de.fhlintstone.fhir.dependencies.DependencyNode
// public String toString()
// @Override
//     public String toString() {
//         if (this.frameworkType.isPresent()) {
//             return "DependencyNode [resourceURI=" + this.resourceURI + ", frameworkType" + this.frameworkType.get()
//                     + "]";
//         } else {
//             return "DependencyNode [resourceURI=" + this.resourceURI + "]";
//         }
//     }
public class DependencyNode_toString_1_SBTest {

    @Test
    public void testToString() {
        final URI resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final FhirResourceType frameworkType = FhirResourceType.values()[0];

        // Case 1: a framework type is present -> resourceURI and frameworkType are printed
        final DependencyNode nodeWithFrameworkType = new DependencyNode(
                resourceURI,
                Optional.empty(),
                Optional.of(frameworkType),
                Optional.empty());

        assertThat(
                nodeWithFrameworkType.toString(),
                Matchers.is("DependencyNode [resourceURI=" + resourceURI
                        + ", frameworkType" + frameworkType + "]")
        );

        // Case 2: no framework type is present -> only the resourceURI is printed
        final DependencyNode nodeWithoutFrameworkType = new DependencyNode(
                resourceURI,
                Optional.empty(),
                Optional.<FhirResourceType>empty(),
                Optional.empty());

        assertThat(
                nodeWithoutFrameworkType.toString(),
                Matchers.is("DependencyNode [resourceURI=" + resourceURI + "]")
        );

        // The result must always start with the class name and contain the resource URI
        assertThat(nodeWithFrameworkType.toString(), Matchers.startsWith("DependencyNode [resourceURI="));
        assertThat(nodeWithoutFrameworkType.toString(), Matchers.containsString(resourceURI.toString()));
    }
}
