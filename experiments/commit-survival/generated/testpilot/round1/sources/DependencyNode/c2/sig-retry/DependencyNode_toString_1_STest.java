// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Locale;

// de.fhlintstone.fhir.dependencies.DependencyNode
// public String toString()
public class DependencyNode_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: build a dependency node for a well known FHIR resource type.
        // The concrete constant names of FhirResourceType are taken from the enum itself,
        // so the test does not depend on the exact spelling of a single constant.
        FhirResourceType[] availableTypes = FhirResourceType.values();
        assertTrue("FhirResourceType must declare at least one value", availableTypes.length > 0);

        FhirResourceType resourceType = availableTypes[0];
        assertNotNull("the selected FHIR resource type must not be null", resourceType);

        DependencyNode node = new DependencyNode(resourceType);

        // Act: invoke the method under test explicitly (no implicit concatenation).
        String result = node.toString();

        // Assert: a textual representation must always be delivered ...
        assertThat("toString() must never return null", result, Matchers.notNullValue());
        assertThat("toString() must not return an empty representation",
                result, Matchers.not(Matchers.is("")));

        // ... it has to describe the node, i.e. refer to the resource type it was built for ...
        String lowerCasedResult = result.toLowerCase(Locale.ROOT);
        String typeName = String.valueOf(resourceType.name()).toLowerCase(Locale.ROOT);
        String typeText = String.valueOf(resourceType).toLowerCase(Locale.ROOT);

        boolean refersToResourceType = lowerCasedResult.contains(typeName)
                || (!typeText.isEmpty() && !typeText.equals(typeName) && lowerCasedResult.contains(typeText));

        assertThat("toString() should refer to the resource type of the node (" + resourceType + ")",
                refersToResourceType, Matchers.is(true));

        // ... and it has to be a stable, repeatable description of the very same node.
        assertThat("toString() must be stable for an unchanged node",
                result, Matchers.equalTo(node.toString()));
    }
}
