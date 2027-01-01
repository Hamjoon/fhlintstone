package de.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.packages.FhirResourceType;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DependencyNodeTest {

    /*** Helper method to create a simple IBaseResource implementation ***/
    private static class DummyResource implements IBaseResource {
        // No‑op implementation – all methods return defaults or throw UnsupportedOperationException
        @Override public String fhirType() { return "Dummy"; }
        @Override public String getIdBase() { return null; }
        @Override public void setIdBase(String theId) { }
        @Override public String getIdElement() { return null; }
        @Override public void setIdElement(org.hl7.fhir.instance.model.api.IIdType theId) { }
        @Override public boolean hasIdElement() { return false; }
        @Override public String getVersionIdBase() { return null; }
        @Override public void setVersionIdBase(String theVersionId) { }
        @Override public String getVersionIdElement() { return null; }
        @Override public void setVersionIdElement(org.hl7.fhir.instance.model.api.IIdType theVersionId) { }
        @Override public boolean hasVersionIdElement() { return false; }
        @Override public String getBaseVersion() { return null; }
        @Override public boolean isEmpty() { return true; }
        @Override public IBaseResource copy() { return this; }
        @Override public void copyValues(IBaseResource dst) { }
        @Override public boolean equalsDeep(IBaseResource theOther) { return true; }
        @Override public boolean equalsShallow(IBaseResource theOther) { return true; }
        @Override public boolean isExactly(IBaseResource theOther) { return true; }
        @Override public int getIdPart() { return 0; }
        @Override public boolean hasExtension(String theUrl) { return false; }
        @Override public java.util.List<org.hl7.fhir.instance.model.api.IBaseExtension<?>> getExtension() { return java.util.Collections.emptyList(); }
        @Override public org.hl7.fhir.instance.model.api.IBaseExtension<?> getExtensionByUrl(String theUrl) { return null; }
        @Override public org.hl7.fhir.instance.model.api.IBaseExtension<?> addExtension(String theUrl) { return null; }
        @Override public org.hl7.fhir.instance.model.api.IBaseExtension<?> addExtension() { return null; }
        @Override public boolean hasUndeclaredExtensions() { return false; }
        @Override public java.util.List<org.hl7.fhir.instance.model.api.IBaseExtension<?>> getUndeclaredExtensions() { return java.util.Collections.emptyList(); }
        @Override public org.hl7.fhir.instance.model.api.IBaseExtension<?> addUndeclaredExtension() { return null; }
        @Override public org.hl7.fhir.instance.model.api.IBaseExtension<?> addUndeclaredExtension(String theUrl) { return null; }
        @Override public boolean hasExtension() { return false; }
        @Override public void setUserData(String name, Object value) { }
        @Override public Object getUserData(String name) { return null; }
        @Override public java.util.Map<String, Object> getUserData() { return java.util.Collections.emptyMap(); }
    }

    /* --------------------------------------------------------------
     *  1. List of public methods (including signatures)
     * -------------------------------------------------------------- */
    // URI getResourceURI()
    // Optional<IBaseResource> getResource()
    // Optional<FhirResourceType> getResourceType()
    // Optional<TypeName> getFrameworkType()
    // String toString()

    /* --------------------------------------------------------------
     *  2. Basic test cases for each public method
     * -------------------------------------------------------------- */

    @Test
    public void testGetResourceURI_Defaults() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Patient/1");
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .build();

        assertEquals(uri, node.getResourceURI());
    }

    @Test
    public void testGetResource_DefaultEmpty() throws URISyntaxException {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(new URI("urn:test"))
                .build();

        assertFalse(node.getResource().isPresent());
    }

    @Test
    public void testGetResourceType_DefaultEmpty() throws URISyntaxException {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(new URI("urn:test"))
                .build();

        assertFalse(node.getResourceType().isPresent());
    }

    @Test
    public void testGetFrameworkType_DefaultEmpty() throws URISyntaxException {
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(new URI("urn:test"))
                .build();

        assertFalse(node.getFrameworkType().isPresent());
    }

    @Test
    public void testToString_WithoutFrameworkType() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Observation/2");
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .build();

        String result = node.toString();
        assertThat(result, startsWith("DependencyNode [resourceURI="));
        assertThat(result, containsString(uri.toString()));
        assertThat(result, not(containsString("frameworkType")));
    }

    /* --------------------------------------------------------------
     *  3. Edge‑case & exception scenarios
     * -------------------------------------------------------------- */

    @Test
    public void testToString_WithFrameworkType() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Encounter/3");
        TypeName tn = TypeName.get(String.class); // simple, deterministic type name

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .withFrameworkType(tn)
                .build();

        String result = node.toString();

        assertThat(result, containsString("frameworkType"));
        assertThat(result, containsString(tn.toString()));
        assertThat(result, containsString(uri.toString()));
    }

    @Test
    public void testBuilder_AllOptionalsSet() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Medication/4");
        DummyResource dummy = new DummyResource();
        FhirResourceType type = FhirResourceType.CODE_SYSTEM;
        TypeName tn = TypeName.get(Integer.class);

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .withResource(Optional.of(dummy))
                .withResourceType(Optional.of(type))
                .withFrameworkType(tn)
                .build();

        assertEquals(Optional.of(dummy), node.getResource());
        assertEquals(Optional.of(type), node.getResourceType());
        assertEquals(Optional.of(tn), node.getFrameworkType());
    }

    @Test
    public void testGetResourceURI_NullValue() {
        // Builder accepts null; the getter should return null.
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(null)
                .build();

        assertNull(node.getResourceURI());
        // Ensure toString handles null gracefully
        String result = node.toString();
        assertThat(result, containsString("resourceURI=null"));
    }

    @Test
    public void testFrameworkType_AbsentDoesNotAffectToString() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Patient/5");
        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .build();

        String result = node.toString();
        assertThat(result, not(containsString("frameworkType")));
    }

    /* --------------------------------------------------------------
     *  4. Combined comprehensive test (covers defaults and all set values)
     * -------------------------------------------------------------- */
    @Test
    public void testComprehensiveNode() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Practitioner/6");
        DummyResource dummy = new DummyResource();
        FhirResourceType fhirType = FhirResourceType.STRUCTURE_DEFINITION;
        TypeName tn = TypeName.get(java.util.List.class);

        DependencyNode node = DependencyNode.builder()
                .withResourceURI(uri)
                .withResource(Optional.of(dummy))
                .withResourceType(Optional.of(fhirType))
                .withFrameworkType(tn)
                .build();

        // Verify getters
        assertEquals(uri, node.getResourceURI());
        assertEquals(Optional.of(dummy), node.getResource());
        assertEquals(Optional.of(fhirType), node.getResourceType());
        assertEquals(Optional.of(tn), node.getFrameworkType());

        // Verify toString contains all parts
        String txt = node.toString();
        assertThat(txt, containsString(uri.toString()));
        assertThat(txt, containsString(tn.toString()));
        // resource and resourceType are not part of toString, ensure they don't appear unintentionally
        assertThat(txt, not(containsString("resource=")));
        assertThat(txt, not(containsString("resourceType=")));
    }
}
