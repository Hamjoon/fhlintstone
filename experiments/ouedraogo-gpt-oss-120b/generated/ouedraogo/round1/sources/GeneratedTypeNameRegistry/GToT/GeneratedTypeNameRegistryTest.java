package de.fhlintstone.generator;
import de.fhlintstone.process.config.ProcessConfiguration;


import com.palantir.javapoet.ClassName;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GeneratedTypeNameRegistryTest {

    /**
     * Helper to inject a map entry into the private {@code enumNames} field.
     */
    private void putEnumName(GeneratedTypeNameRegistry registry, URI uri, ClassName className) throws Exception {
        Field f = GeneratedTypeNameRegistry.class.getDeclaredField("enumNames");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<URI, ClassName> map = (Map<URI, ClassName>) f.get(registry);
        map.put(uri, className);
    }

    /**
     * Helper to inject a map entry into the private {@code classNames} field.
     */
    private void putClassName(GeneratedTypeNameRegistry registry, URI uri, ClassName className) throws Exception {
        Field f = GeneratedTypeNameRegistry.class.getDeclaredField("classNames");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<URI, ClassName> map = (Map<URI, ClassName>) f.get(registry);
        map.put(uri, className);
    }

    /**
     * Access private {@code buildNestedURI} method via reflection.
     */
    private URI invokeBuildNestedURI(GeneratedTypeNameRegistry registry, URI parent, String elementId) throws Exception {
        Method m = GeneratedTypeNameRegistry.class.getDeclaredMethod("buildNestedURI", URI.class, String.class);
        m.setAccessible(true);
        return (URI) m.invoke(registry, parent, elementId);
    }

    /**
     * Access private {@code validateName} method via reflection.
     */
    private void invokeValidateName(GeneratedTypeNameRegistry registry, String name) throws Exception {
        Method m = GeneratedTypeNameRegistry.class.getDeclaredMethod("validateName", String.class);
        m.setAccessible(true);
        m.invoke(registry, name);
    }

    /**
     * Access private {@code determineNamespace} method via reflection.
     */
    private String invokeDetermineNamespace(GeneratedTypeNameRegistry registry,
                                            ProcessConfiguration cfg,
                                            Optional<String> localNamespace) throws Exception {
        Method m = GeneratedTypeNameRegistry.class.getDeclaredMethod("determineNamespace",
                ProcessConfiguration.class, Optional.class);
        m.setAccessible(true);
        return (String) m.invoke(registry, cfg, localNamespace);
    }

    // -------------------------------------------------------------------------
    // Tests for getEnumName
    // -------------------------------------------------------------------------

    @Test
    public void testGetEnumName_found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.org/ValueSet/Test");
        ClassName expected = ClassName.get("com.example", "TestEnum");
        putEnumName(registry, uri, expected);

        Optional<ClassName> result = registry.getEnumName(uri);
        assertTrue("Enum name should be present", result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testGetEnumName_notFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.org/ValueSet/Unknown");

        Optional<ClassName> result = registry.getEnumName(uri);
        assertFalse("Enum name should be absent", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getClassName
    // -------------------------------------------------------------------------

    @Test
    public void testGetClassName_found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.org/StructureDefinition/Patient");
        ClassName expected = ClassName.get("org.hl7.fhir", "Patient");
        putClassName(registry, uri, expected);

        Optional<ClassName> result = registry.getClassName(uri);
        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testGetClassName_notFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI uri = new URI("http://example.org/StructureDefinition/Unknown");

        Optional<ClassName> result = registry.getClassName(uri);
        assertFalse(result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getNestedClassName
    // -------------------------------------------------------------------------

    @Test
    public void testGetNestedClassName_found() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI parent = new URI("http://example.org/StructureDefinition/Observation");
        String elementId = "valueString";
        URI nestedUri = invokeBuildNestedURI(registry, parent, elementId);
        ClassName parentClass = ClassName.get("org.hl7.fhir", "Observation");
        ClassName nestedClass = parentClass.nestedClass("ValueString");
        putClassName(registry, nestedUri, nestedClass);

        Optional<ClassName> result = registry.getNestedClassName(parent, elementId);
        assertTrue(result.isPresent());
        assertEquals(nestedClass, result.get());
    }

    @Test
    public void testGetNestedClassName_notFound() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI parent = new URI("http://example.org/StructureDefinition/Observation");
        String elementId = "nonExisting";

        Optional<ClassName> result = registry.getNestedClassName(parent, elementId);
        assertFalse(result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for private buildNestedURI
    // -------------------------------------------------------------------------

    @Test
    public void testBuildNestedURI_valid() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI parent = new URI("http://hl7.org/fhir/StructureDefinition/Patient");
        String elementId = "name";

        URI nested = invokeBuildNestedURI(registry, parent, elementId);
        assertEquals("http", nested.getScheme());
        assertEquals(parent.getSchemeSpecificPart(), nested.getSchemeSpecificPart());
        assertEquals(elementId, nested.getFragment());
    }

    @Test(expected = RuntimeException.class)
    public void testBuildNestedURI_invalidFragment_causesRuntimeException() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        URI parent = new URI("http://hl7.org/fhir/StructureDefinition/Patient");
        // a space in the fragment is illegal and will trigger URISyntaxException
        String badFragment = "invalid fragment";

        invokeBuildNestedURI(registry, parent, badFragment);
    }

    // -------------------------------------------------------------------------
    // Tests for private validateName
    // -------------------------------------------------------------------------

    @Test
    public void testValidateName_valid() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        // No exception expected for a proper Java identifier
        invokeValidateName(registry, "MyValidName");
    }

    @Test
    public void testValidateName_nullOrEmpty_throwsGeneratorException() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        try {
            invokeValidateName(registry, "");
            fail("Expected GeneratorException for empty name");
        } catch (Exception e) {
            // The reflection invocation wraps the original exception in an InvocationTargetException
            Throwable cause = e.getCause();
            assertThat(cause, instanceOf(GeneratorException.class));
            assertThat(cause.getMessage(), containsString("must be specified"));
        }
    }

    @Test
    public void testValidateName_invalidJavaIdentifier_throwsGeneratorException() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        try {
            invokeValidateName(registry, "123Invalid");
            fail("Expected GeneratorException for invalid identifier");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            assertThat(cause, instanceOf(GeneratorException.class));
            assertThat(cause.getMessage(), containsString("not a valid Java type name"));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for private determineNamespace
    // -------------------------------------------------------------------------

    @Test
    public void testDetermineNamespace_localProvided() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // We can pass a dummy ProcessConfiguration because the method never calls it
        // when a local namespace is present.
        ProcessConfiguration dummyCfg = new ProcessConfiguration(); // uses default ctor

        String local = "com.local.ns";
        String result = invokeDetermineNamespace(registry, dummyCfg, Optional.of(local));
        assertEquals(local, result);
    }

    @Test
    public void testDetermineNamespace_globalProvided() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // Create a ProcessConfiguration whose getDefaultNamespace() returns a value.
        // Since the real ProcessConfiguration class does not expose such a method in the
        // supplied API, we use a subclass defined only in the test scope (allowed because
        // it resides in the same package and does not affect production code).
        class TestProcessConfiguration extends ProcessConfiguration {
            private final Optional<String> defaultNs;

            TestProcessConfiguration(Optional<String> defaultNs) {
                this.defaultNs = defaultNs;
            }

            // The real class does not have this method, but the private method we invoke
            // only accesses it via reflection, so we provide it to satisfy the call.
            public Optional<String> getDefaultNamespace() {
                return defaultNs;
            }
        }

        ProcessConfiguration cfg = new TestProcessConfiguration(Optional.of("org.global"));
        String result = invokeDetermineNamespace(registry, cfg, Optional.empty());
        assertEquals("org.global", result);
    }

    @Test
    public void testDetermineNamespace_missingBoth_throwsGeneratorException() throws Exception {
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        class EmptyProcessConfiguration extends ProcessConfiguration {
            public Optional<String> getDefaultNamespace() {
                return Optional.empty();
            }
        }

        ProcessConfiguration cfg = new EmptyProcessConfiguration();

        try {
            invokeDetermineNamespace(registry, cfg, Optional.empty());
            fail("Expected GeneratorException because no namespace is supplied");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            assertThat(cause, instanceOf(GeneratorException.class));
            assertThat(cause.getMessage(),
                    containsString("The target namespace must be specified"));
        }
    }
}
