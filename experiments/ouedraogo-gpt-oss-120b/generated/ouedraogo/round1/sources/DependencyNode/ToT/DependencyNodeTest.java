package de.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.packages.FhirResourceType;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DependencyNodeTest {

    /*** 1. Basic builder – only mandatory field (resourceURI) is supplied. ***/
    @Test
    public void testBuilderWithOnlyResourceURI() {
        URI uri = URI.create("http://example.org/fhir/Patient/123");
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .build();

        // mandatory field
        assertEquals(uri, node.getResourceURI());

        // all optional fields must be empty by default
        assertFalse(node.getResource().isPresent());
        assertFalse(node.getResourceType().isPresent());
        assertFalse(node.getFrameworkType().isPresent());

        // toString should not contain frameworkType segment
        String toString = node.toString();
        assertThat(toString, startsWith("DependencyNode [resourceURI=" + uri));
        assertThat(toString, not(containsString("frameworkType")));
    }

    /*** 2. Builder with all optional fields populated (except the resource, which is an interface). ***/
    @Test
    public void testBuilderWithAllOptionalsExceptResource() {
        URI uri = URI.create("urn:uuid:550e8400-e29b-41d4-a716-446655440000");
        TypeName frameworkType = TypeName.get(String.class);
        FhirResourceType resourceType = FhirResourceType.CODE_SYSTEM;

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .withFrameworkType(frameworkType)
                .withResourceType(resourceType)
                .build();

        // verify getters
        assertEquals(Optional.of(frameworkType), node.getFrameworkType());
        assertEquals(Optional.of(resourceType), node.getResourceType());
        assertFalse(node.getResource().isPresent());

        // toString must contain the framework type representation
        String toString = node.toString();
        assertThat(toString, containsString("frameworkType"));
        assertThat(toString, containsString(frameworkType.toString()));
        assertThat(toString, containsString(uri.toString()));
    }

    /*** 3. Equality and hash‑code contract – identical nodes are equal, different nodes are not. ***/
    @Test
    public void testEqualsAndHashCode() {
        URI uri1 = URI.create("http://example.org/fhir/Observation/1");
        URI uri2 = URI.create("http://example.org/fhir/Observation/2");
        TypeName typeName = TypeName.get(Integer.class);
        FhirResourceType type = FhirResourceType.STRUCTURE_DEFINITION;

        DependencyNode nodeA = DependencyNode.builder()
                .withResourceURI(uri1)
                .withFrameworkType(typeName)
                .withResourceType(type)
                .build();

        DependencyNode nodeB = DependencyNode.builder()
                .withResourceURI(uri1)
                .withFrameworkType(typeName)
                .withResourceType(type)
                .build();

        DependencyNode nodeC = DependencyNode.builder()
                .withResourceURI(uri2) // different URI
                .withFrameworkType(typeName)
                .withResourceType(type)
                .build();

        // identical content → equal & same hash code
        assertEquals(nodeA, nodeB);
        assertEquals(nodeA.hashCode(), nodeB.hashCode());

        // different URI → not equal
        assertNotEquals(nodeA, nodeC);
        // hash codes may differ, but not required; we just check inequality of objects
    }

    /*** 4. toString formatting edge case – URI with query parameters and special characters. ***/
    @Test
    public void testToStringWithComplexURIAndFrameworkType() {
        URI complexUri = URI.create("https://example.com/fhir/Patient?name=John%20Doe&active=true");
        TypeName framework = TypeName.get(Boolean.class);

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(complexUri)
                .withFrameworkType(framework)
                .build();

        String result = node.toString();

        // Ensure the entire URI is represented verbatim
        assertThat(result, containsString(complexUri.toString()));
        // Ensure the framework type appears after a comma and space as defined in toString()
        assertThat(result, containsString(", frameworkType" + framework));
        // The string should start with the expected prefix
        assertThat(result, startsWith("DependencyNode [resourceURI=" + complexUri));
    }

    /*** 5. Verify that builder respects the default values when optional fields are explicitly set to empty. ***/
    @Test
    public void testBuilderExplicitEmptyOptionals() {
        URI uri = URI.create("urn:example:test");
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .withFrameworkType(null) // builder will treat null as absent
                .withResourceType(null)
                .build();

        // Even though we passed null, Lombok's builder will store them as Optional.empty()
        assertFalse(node.getFrameworkType().isPresent());
        assertFalse(node.getResourceType().isPresent());

        // toString must not contain frameworkType segment
        assertThat(node.toString(), not(containsString("frameworkType")));
    }
}
