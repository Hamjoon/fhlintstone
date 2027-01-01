package de.fhlintstone.generator;

import com.palantir.javapoet.ClassName;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GeneratedTypeNameRegistryTest {

    /** Helper to inject a value into the private {@code enumNames} map. */
    private void putEnumName(GeneratedTypeNameRegistry registry, URI uri, ClassName className) throws Exception {
        Field field = GeneratedTypeNameRegistry.class.getDeclaredField("enumNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<URI, ClassName> map = (java.util.Map<URI, ClassName>) field.get(registry);
        map.put(uri, className);
    }

    /** Helper to inject a value into the private {@code classNames} map. */
    private void putClassName(GeneratedTypeNameRegistry registry, URI uri, ClassName className) throws Exception {
        Field field = GeneratedTypeNameRegistry.class.getDeclaredField("classNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<URI, ClassName> map = (java.util.Map<URI, ClassName>) field.get(registry);
        map.put(uri, className);
    }

    /** Helper to build a nested URI using the same logic as the class under test. */
    private URI buildNestedURI(URI parentURI, String elementId) throws URISyntaxException {
        return new URI(parentURI.getScheme(), parentURI.getSchemeSpecificPart(), elementId);
    }

    // -------------------------------------------------------------------------
    // Public method signatures (extracted from the class)
    // -------------------------------------------------------------------------
    // void setConfiguration(ProcessConfiguration configuration) throws GeneratorException
    // Optional<ClassName> getEnumName(URI valueSetURI)
    // Optional<ClassName> getClassName(URI structureDefinitionURI)
    // Optional<ClassName> getNestedClassName(URI parentURI, String elementId)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetEnumName_found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.com/ValueSet/Test");
        ClassName expected = ClassName.get("com.example", "TestEnum");

        putEnumName(registry, uri, expected);

        Optional<ClassName> result = registry.getEnumName(uri);
        assertTrue("Enum name should be present", result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testGetEnumName_notFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.com/ValueSet/Unknown");

        Optional<ClassName> result = registry.getEnumName(uri);
        assertFalse("Enum name should be absent", result.isPresent());
    }

    @Test
    public void testGetClassName_found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.com/StructureDefinition/Patient");
        ClassName expected = ClassName.get("org.hl7.fhir", "Patient");

        putClassName(registry, uri, expected);

        Optional<ClassName> result = registry.getClassName(uri);
        assertTrue("Class name should be present", result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testGetClassName_notFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.com/StructureDefinition/Unknown");

        Optional<ClassName> result = registry.getClassName(uri);
        assertFalse("Class name should be absent", result.isPresent());
    }

    @Test
    public void testGetNestedClassName_found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        URI parent = new URI("http://example.com/StructureDefinition/Observation");
        String elementId = "value";
        URI nestedURI = buildNestedURI(parent, elementId);
        ClassName outer = ClassName.get("org.hl7.fhir", "Observation");
        ClassName nested = outer.nestedClass("Value");

        putClassName(registry, nestedURI, nested);

        Optional<ClassName> result = registry.getNestedClassName(parent, elementId);
        assertTrue("Nested class name should be present", result.isPresent());
        assertEquals(nested, result.get());
    }

    @Test
    public void testGetNestedClassName_notFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        URI parent = new URI("http://example.com/StructureDefinition/Encounter");
        String elementId = "nonexistent";

        Optional<ClassName> result = registry.getNestedClassName(parent, elementId);
        assertFalse("Nested class name should be absent", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testGetEnumName_nullUri() {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.getEnumName(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassName_nullUri() {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.getClassName(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetNestedClassName_nullParentUri() {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.getNestedClassName(null, "someElement");
    }

    @Test(expected = NullPointerException.class)
    public void testGetNestedClassName_nullElementId() {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI parent = URI.create("http://example.com/StructureDefinition/Condition");
        registry.getNestedClassName(parent, null);
    }

    @Test
    public void testGetNestedClassName_invalidElementId_throwsRuntimeException() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        URI parent = new URI("http://example.com/StructureDefinition/Medication");
        // Element IDs must be valid URI fragments; a space is illegal and will cause URISyntaxException.
        String invalidElementId = "invalid fragment";

        try {
            registry.getNestedClassName(parent, invalidElementId);
            fail("Expected RuntimeException due to invalid fragment");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("Unable to create URI for nested class"));
            assertThat(e.getCause(), instanceOf(URISyntaxException.class));
        }
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for internal URI building logic (via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void testBuildNestedURI_correctConstruction() throws Exception {
        // Use reflection to invoke the private buildNestedURI method directly.
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI parent = new URI("http://example.com/StructureDefinition/Device");
        String elementId = "status";

        java.lang.reflect.Method method = GeneratedTypeNameRegistry.class
                .getDeclaredMethod("buildNestedURI", URI.class, String.class);
        method.setAccessible(true);
        URI result = (URI) method.invoke(registry, parent, elementId);

        URI expected = new URI(parent.getScheme(), parent.getSchemeSpecificPart(), elementId);
        assertEquals(expected, result);
    }

    @Test
    public void testValidateName_nullOrEmpty_throwsGeneratorException() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        java.lang.reflect.Method method = GeneratedTypeNameRegistry.class
                .getDeclaredMethod("validateName", String.class);
        method.setAccessible(true);

        // null name
        try {
            method.invoke(registry, (Object) null);
            fail("Expected GeneratorException for null name");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof GeneratorException);
            assertThat(ite.getCause().getMessage(), containsString("must be specified"));
        }

        // empty name
        try {
            method.invoke(registry, "");
            fail("Expected GeneratorException for empty name");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof GeneratorException);
        }
    }

    @Test
    public void testValidateName_invalidJavaIdentifier_throwsGeneratorException() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        java.lang.reflect.Method method = GeneratedTypeNameRegistry.class
                .getDeclaredMethod("validateName", String.class);
        method.setAccessible(true);

        String invalidName = "123Invalid";

        try {
            method.invoke(registry, invalidName);
            fail("Expected GeneratorException for invalid Java identifier");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof GeneratorException);
            assertThat(ite.getCause().getMessage(),
                    containsString("is not a valid Java type name"));
        }
    }
}
