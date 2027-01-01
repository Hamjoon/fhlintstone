package de.fhlintstone.fhir.dependencies;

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
        final String resourceURI = "http://hl7.org/fhir/StructureDefinition/Patient";
        final FhirResourceType frameworkType = FhirResourceType.values()[0];

        // the constructor expects (URI, Optional<IBaseResource>, Optional<FhirResourceType>, Optional<TypeName>)
        DependencyNode node = new DependencyNode(
                URI.create(resourceURI),
                Optional.empty(),
                Optional.of(frameworkType),
                Optional.empty());

        String result = node.toString();

        // the string representation must not be null and must identify the node type
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.startsWith("DependencyNode ["));
        assertThat(result, Matchers.endsWith("]"));

        // the resource URI has to be part of the representation
        assertThat(result, Matchers.containsString("resourceURI=" + resourceURI));

        // a present framework type has to be appended (note: without an '=' sign)
        assertThat(result, Matchers.containsString(", frameworkType" + frameworkType));

        // exact expected representation
        assertEquals("DependencyNode [resourceURI=" + resourceURI + ", frameworkType" + frameworkType + "]", result);
    }
}
