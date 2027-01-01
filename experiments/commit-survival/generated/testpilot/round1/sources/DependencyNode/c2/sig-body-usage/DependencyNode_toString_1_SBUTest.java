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

public class DependencyNode_toString_1_SBUTest {

    @Test
    public void testToString() {
        final String resourceURI = "http://fhlintstone.de/fhir/Patient/example";
        // any FHIR resource type will do - the exact value is only rendered via its toString()
        final FhirResourceType frameworkType = FhirResourceType.values()[0];

        // node carrying a framework type -> "resourceURI" and "frameworkType" are rendered
        final DependencyNode node = new DependencyNode(resourceURI, frameworkType);

        assertThat(node.toString(), Matchers.is(
                "DependencyNode [resourceURI=" + resourceURI + ", frameworkType" + frameworkType + "]"));

        // node without a framework type -> only the "resourceURI" is rendered
        final DependencyNode nodeWithoutFrameworkType = new DependencyNode(resourceURI, null);

        assertThat(nodeWithoutFrameworkType.toString(), Matchers.is(
                "DependencyNode [resourceURI=" + resourceURI + "]"));
    }
}
