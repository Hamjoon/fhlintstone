// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.fhir.dependencies.DependencyNode
// public String toString()
public class DependencyNode_toString_1_STest {

    @Test
    public void testToString() {
        // Build a node for a known FHIR resource type.
        FhirResourceType resourceType = FhirResourceType.values()[0];
        DependencyNode node = new DependencyNode(resourceType);

        // The string representation must never be null ...
        String result = node.toString();
        assertThat(result, Matchers.notNullValue());

        // ... and it has to refer to the resource type the node was created for.
        assertThat(result, Matchers.containsString(resourceType.toString()));

        // toString() must be stable, i.e. repeated calls deliver the same result.
        assertThat(node.toString(), Matchers.equalTo(result));
    }
}
