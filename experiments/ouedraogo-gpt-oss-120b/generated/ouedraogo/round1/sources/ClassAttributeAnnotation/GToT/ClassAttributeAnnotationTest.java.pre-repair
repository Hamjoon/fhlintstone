package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassAttributeAnnotationTest {

    /*** 1. Verify that the builder creates an instance with the supplied annotation and parameters ***/
    @Test
    public void testBuilderCreatesInstance() {
        ClassName annotation = ClassName.get("com.example", "MyAnnotation");
        ImmutableMap<String, Object> params = ImmutableMap.of("key1", "value1", "key2", 42);

        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .withParameters(params)
                .build();

        assertEquals("Annotation should be the one supplied to the builder", annotation, instance.getAnnotation());
        assertEquals("Parameters map should be the one supplied to the builder", params, instance.getParameters());
    }

    /*** 2. Verify getters return the values that were set via the builder (basic use case) ***/
    @Test
    public void testGettersBasic() {
        ClassName annotation = ClassName.get("org.test", "TestAnno");
        ImmutableMap<String, Object> params = ImmutableMap.of("a", 1);

        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .withParameters(params)
                .build();

        assertSame("Getter for annotation must return the exact instance", annotation, caa.getAnnotation());
        assertSame("Getter for parameters must return the exact map instance", params, caa.getParameters());
    }

    /*** 3. Builder with no parameters (empty map) – map must be immutable and empty ***/
    @Test
    public void testBuilderWithEmptyParameters() {
        ClassName annotation = ClassName.get("empty.pkg", "EmptyAnno");

        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .build(); // no parameters supplied

        assertNotNull("Parameters map should never be null", caa.getParameters());
        assertTrue("Parameters map should be empty", caa.getParameters().isEmpty());

        // Immutability check – attempting to modify must throw UnsupportedOperationException
        try {
            caa.getParameters().put("newKey", "newValue");
            fail("Expected UnsupportedOperationException when modifying the immutable parameters map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /*** 4. Using the @Singular builder method to add entries one‑by‑one ***/
    @Test
    public void testSingularBuilderAddsParameters() {
        ClassName annotation = ClassName.get("singular.pkg", "SingularAnno");

        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .parameter("first", "1st")
                .parameter("second", 2)
                .build();

        ImmutableMap<String, Object> params = caa.getParameters();
        assertEquals("Map size should be 2", 2, params.size());
        assertEquals("First entry value mismatch", "1st", params.get("first"));
        assertEquals("Second entry value mismatch", 2, params.get("second"));
    }

    /*** 5. Edge case – passing a null annotation – should be allowed (no @NonNull on the field) ***/
    @Test
    public void testBuilderWithNullAnnotation() {
        ImmutableMap<String, Object> params = ImmutableMap.of("k", "v");

        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(null)
                .withParameters(params)
                .build();

        assertNull("Annotation getter must return null when built with null", caa.getAnnotation());
        assertEquals("Parameters must still be present", params, caa.getParameters());

        // toString must gracefully handle the null annotation
        String toString = caa.toString();
        assertTrue("toString should contain the literal \"null\" for a null annotation", toString.contains("annotation=null"));
    }

    /*** 6. Edge case – attempting to add a null key via the singular builder – must throw NPE ***/
    @Test
    public void testSingularBuilderNullKeyThrows() {
        ClassName annotation = ClassName.get("nullkey.pkg", "NullKeyAnno");
        try {
            ClassAttributeAnnotation.builder()
                    .withAnnotation(annotation)
                    .parameter(null, "someValue")
                    .build();
            fail("Expected NullPointerException when adding a null key via singular builder");
        } catch (NullPointerException expected) {
            // Guava's ImmutableMap builder validates null keys and throws NPE
        }
    }

    /*** 7. Edge case – attempting to add a null value via the singular builder – must throw NPE ***/
    @Test
    public void testSingularBuilderNullValueThrows() {
        ClassName annotation = ClassName.get("nullvalue.pkg", "NullValueAnno");
        try {
            ClassAttributeAnnotation.builder()
                    .withAnnotation(annotation)
                    .parameter("key", null)
                    .build();
            fail("Expected NullPointerException when adding a null value via singular builder");
        } catch (NullPointerException expected) {
            // Guava's ImmutableMap builder validates null values and throws NPE
        }
    }

    /*** 8. Verify that the returned parameters map is truly immutable (attempt to clear) ***/
    @Test
    public void testReturnedMapImmutabilityClear() {
        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(ClassName.get("immutable.pkg", "ImmutableAnno"))
                .parameter("x", 10)
                .build();

        try {
            caa.getParameters().clear();
            fail("Expected UnsupportedOperationException when clearing the immutable parameters map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /*** 9. toString format validation – must contain class name, annotation and parameters ***/
    @Test
    public void testToStringContainsAllInfo() {
        ClassName annotation = ClassName.get("toString.pkg", "ToStringAnno");
        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .parameter("alpha", "a")
                .parameter("beta", "b")
                .build();

        String result = caa.toString();

        assertTrue("toString should start with class name", result.startsWith("ClassAttributeAnnotation ["));
        assertTrue("toString must contain the annotation string", result.contains("annotation=" + annotation));
        assertTrue("toString must contain the parameters map representation", result.contains("parameters={alpha=a, beta=b}"));
        assertTrue("toString should end with a closing bracket", result.endsWith("]"));
    }
}
