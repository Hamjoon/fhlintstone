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

public class DependencyNode_toString_1_SUTest {

    @Test
    public void testToString() {
        // arrange
        final DependencyNode node = new DependencyNode(FhirResourceType.Patient);

        // act
        final String result = node.toString();

        // assert - a textual representation always exists
        assertThat(result, Matchers.notNullValue(String.class));
        assertFalse("toString() must not deliver an empty representation", result.isEmpty());

        // assert - the representation refers to the resource type of the node
        assertThat(
                result.toLowerCase(),
                Matchers.containsString(FhirResourceType.Patient.name().toLowerCase()));

        // assert - the representation is stable over repeated invocations
        assertThat(node.toString(), Matchers.equalTo(result));
        assertEquals(result, node.toString());
    }
}
