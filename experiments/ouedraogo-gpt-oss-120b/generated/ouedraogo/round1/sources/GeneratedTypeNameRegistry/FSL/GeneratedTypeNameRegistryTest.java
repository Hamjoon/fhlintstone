package de.fhlintstone.generator;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.generator.GeneratorException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class GeneratedTypeNameRegistryTest {

    /**
     * Helper to obtain a private field via reflection and make it accessible.
     */
    private static Field getPrivateField(Class<?> clazz, String name) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /**
     * Helper to obtain a private method via reflection and make it accessible.
     */
    private static Method getPrivateMethod(Class<?> clazz, String name, Class<?>... paramTypes) throws Exception {
        Method m = clazz.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m;
    }

    @Test
    public void testGetEnumName_NotFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("urn:test:enum");
        Optional<ClassName> result = registry.getEnumName(uri);
        assertFalse("Enum name should be absent", result.isPresent());
    }

    @Test
    public void testGetEnumName_Found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // Prepare the internal map via reflection
        Field enumMapField = getPrivateField(GeneratedTypeNameRegistry.class, "enumNames");
        @SuppressWarnings("unchecked")
        java.util.Map<URI, ClassName> enumMap = (java.util.Map<URI, ClassName>) enumMapField.get(registry);

        URI uri = new URI("urn:test:enum");
        ClassName expected = ClassName.get("com.example", "MyEnum");
        enumMap.put(uri, expected);

        Optional<ClassName> result = registry.getEnumName(uri);
        assertTrue("Enum name should be present", result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testGetClassName_NotFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("urn:test:class");
        Optional<ClassName> result = registry.getClassName(uri);
        assertFalse("Class name should be absent", result.isPresent());
    }

    @Test
    public void testGetClassName_Found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        Field classMapField = getPrivateField(GeneratedTypeNameRegistry.class, "classNames");
        @SuppressWarnings("unchecked")
        java.util.Map<URI, ClassName> classMap = (java.util.Map<URI, ClassName>) classMapField.get(registry);

        URI uri = new URI("urn:test:class");
        ClassName expected = ClassName.get("org.sample", "Patient");
        classMap.put(uri, expected);

        Optional<ClassName> result = registry.getClassName(uri);
        assertTrue("Class name should be present", result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testGetNestedClassName_NotFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        URI parent = new URI("http://example.com/StructureDefinition/Observation");
        String elementId = "Observation.value";

        Optional<ClassName> result = registry.getNestedClassName(parent, elementId);
        assertFalse("Nested class name should be absent", result.isPresent());
    }

    @Test
    public void testGetNestedClassName_Found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // Use the private buildNestedURI method to obtain the correct nested URI
        Method buildNestedURIMethod = getPrivateMethod(GeneratedTypeNameRegistry.class, "buildNestedURI", URI.class, String.class);
        URI parent = new URI("http://example.com/StructureDefinition/Observation");
        String elementId = "Observation.value";

        URI nestedURI = (URI) buildNestedURIMethod.invoke(registry, parent, elementId);

        // Prepare a nested ClassName (e.g., Observation$Value)
        ClassName parentClass = ClassName.get("org.hl7.fhir", "Observation");
        ClassName nestedClass = parentClass.nestedClass("Value");

        // Insert into the internal map
        Field classMapField = getPrivateField(GeneratedTypeNameRegistry.class, "classNames");
        @SuppressWarnings("unchecked")
        java.util.Map<URI, ClassName> classMap = (java.util.Map<URI, ClassName>) classMapField.get(registry);
        classMap.put(nestedURI, nestedClass);

        // Verify retrieval
        Optional<ClassName> result = registry.getNestedClassName(parent, elementId);
        assertTrue("Nested class name should be present", result.isPresent());
        assertEquals(nestedClass, result.get());
    }

    @Test
    public void testValidateName_NullOrEmpty() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        Method validateMethod = getPrivateMethod(GeneratedTypeNameRegistry.class, "validateName", String.class);

        // Null name
        try {
            validateMethod.invoke(registry, (Object) null);
            fail("Expected GeneratorException for null name");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            assertEquals("The target name must be specified.", e.getCause().getMessage());
        }

        // Empty name
        try {
            validateMethod.invoke(registry, "");
            fail("Expected GeneratorException for empty name");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            assertEquals("The target name must be specified.", e.getCause().getMessage());
        }
    }

    @Test
    public void testValidateName_InvalidJavaIdentifier() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        Method validateMethod = getPrivateMethod(GeneratedTypeNameRegistry.class, "validateName", String.class);

        String invalidName = "123Invalid";

        try {
            validateMethod.invoke(registry, invalidName);
            fail("Expected GeneratorException for invalid Java identifier");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof GeneratorException);
            String expectedMessage = String.format("The target name %s is not a valid Java type name.", invalidName);
            assertEquals(expectedMessage, e.getCause().getMessage());
        }
    }

    @Test
    public void testValidateName_ValidName() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        Method validateMethod = getPrivateMethod(GeneratedTypeNameRegistry.class, "validateName", String.class);

        // Should not throw any exception
        validateMethod.invoke(registry, "ValidName");
    }

    @Test
    public void testBuildNestedURI_Valid() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        Method buildNestedURIMethod = getPrivateMethod(GeneratedTypeNameRegistry.class, "buildNestedURI", URI.class, String.class);

        URI parent = new URI("http://example.com/StructureDefinition/Patient");
        String elementId = "Patient.name";

        URI result = (URI) buildNestedURIMethod.invoke(registry, parent, elementId);

        assertEquals("http", result.getScheme());
        assertEquals("example.com/StructureDefinition/Patient", result.getSchemeSpecificPart());
        assertEquals("Patient.name", result.getFragment());
    }

    @Test
    public void testBuildNestedURI_InvalidElementId() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        Method buildNestedURIMethod = getPrivateMethod(GeneratedTypeNameRegistry.class, "buildNestedURI", URI.class, String.class);

        URI parent = new URI("http://example.com/StructureDefinition/Patient");
        // Space character is illegal in a URI fragment without encoding
        String badElementId = "Patient name";

        try {
            buildNestedURIMethod.invoke(registry, parent, badElementId);
            fail("Expected RuntimeException due to URISyntaxException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof RuntimeException);
            assertTrue(e.getCause().getCause() instanceof URISyntaxException);
        }
    }
}
