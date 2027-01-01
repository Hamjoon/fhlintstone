// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DependencyNode_toString_1_SBUTest {

    @Test
    public void testToString() {
        final String resourceURI = "http://hl7.org/fhir/StructureDefinition/Patient";

        final DependencyNode dependencyNode = new DependencyNode(resourceURI);

        final String result = dependencyNode.toString();

        // the representation always starts with the class name and the resource URI
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.startsWith("DependencyNode [resourceURI=" + resourceURI));
        assertThat(result, Matchers.containsString(resourceURI));
        assertThat(result, Matchers.endsWith("]"));

        // the plain form without a framework type is exactly the short representation
        assertThat(result, Matchers.anyOf(
                Matchers.is("DependencyNode [resourceURI=" + resourceURI + "]"),
                Matchers.startsWith("DependencyNode [resourceURI=" + resourceURI + ", frameworkType")));
    }
}
