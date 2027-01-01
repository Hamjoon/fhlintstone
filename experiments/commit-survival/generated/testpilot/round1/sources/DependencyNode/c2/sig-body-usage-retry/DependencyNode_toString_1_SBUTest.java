// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.net.URI;
import java.util.Optional;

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
        // the node stores the resource identifier as a java.net.URI
        final URI resourceURI = URI.create("http://fhlintstone.de/fhir/Patient/example");

        // any FHIR resource type will do - the exact value is only rendered via its toString()
        final FhirResourceType frameworkType = FhirResourceType.values()[0];

        // node carrying a framework type -> "resourceURI" and "frameworkType" are rendered
        final DependencyNode node = new DependencyNode(
                resourceURI,
                Optional.empty(),
                Optional.of(frameworkType),
                Optional.empty());

        final String rendered = node.toString();

        assertThat(rendered, Matchers.startsWith("DependencyNode"));
        assertThat(rendered, Matchers.containsString(resourceURI.toString()));
        assertThat(rendered, Matchers.containsString(frameworkType.toString()));

        // node without a framework type -> only the "resourceURI" is rendered
        final DependencyNode nodeWithoutFrameworkType = new DependencyNode(
                resourceURI,
                Optional.empty(),
                Optional.<FhirResourceType>empty(),
                Optional.empty());

        final String renderedWithoutFrameworkType = nodeWithoutFrameworkType.toString();

        assertThat(renderedWithoutFrameworkType, Matchers.startsWith("DependencyNode"));
        assertThat(renderedWithoutFrameworkType, Matchers.containsString(resourceURI.toString()));
        assertThat(renderedWithoutFrameworkType,
                Matchers.not(Matchers.containsString(frameworkType.toString())));
        assertThat(rendered, Matchers.not(Matchers.equalTo(renderedWithoutFrameworkType)));
    }
}
