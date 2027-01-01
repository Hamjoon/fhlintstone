package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassAttributeAnnotationTest {

    /**
     * Public methods of {@link ClassAttributeAnnotation}:
     * <ul>
     *   <li>ClassName getAnnotation()</li>
     *   <li>ImmutableMap<String, Object> getParameters()</li>
     *   <li>String toString()</li>
     * </ul>
     * The class also provides a Lombok builder:
     *   {@code ClassAttributeAnnotation.builder().withAnnotation(ClassName).withParameters(key, value).build()}
     */

    @Test
    public void testGettersAndToString_basic() {
        ClassName ann = ClassName.get("com.example", "MyAnnotation");
        ImmutableMap<String, Object> params = ImmutableMap.of("key1", "value1", "key2", 42);

        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .withParameters(params)
                .build();

        // verify getters
        assertEquals("Getter for annotation should return the value supplied to builder", ann, instance.getAnnotation());
        assertEquals("Getter for parameters should return the map supplied to builder", params, instance.getParameters());

        // verify toString contains both parts
        String str = instance.toString();
        assertThat(str, containsString(ann.toString()));
        assertThat(str, containsString(params.toString()));
    }

    @Test
    public void testEmptyParameters() {
        ClassName ann = ClassName.get("org.test", "EmptyParams");
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .build(); // no parameters added

        // parameters map must be non‑null and empty
        assertNotNull("Parameters map should never be null", instance.getParameters());
        assertTrue("Parameters map should be empty when none are supplied", instance.getParameters().isEmpty());

        // toString should still be well‑formed
        String str = instance.toString();
        assertThat(str, containsString(ann.toString()));
        assertThat(str, containsString("{}"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testParametersImmutability() {
        ClassName ann = ClassName.get("org.test", "ImmutableCheck");
        ImmutableMap<String, Object> params = ImmutableMap.of("a", 1);
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .withParameters(params)
                .build();

        // Attempt to modify the returned map – should throw UnsupportedOperationException
        instance.getParameters().put("b", 2);
    }

    @Test
    public void testBuilderSingularAddsParametersIndividually() {
        ClassName ann = ClassName.get("org.example", "SingularBuilder");
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .withParameters("first", "1st")
                .withParameters("second", 2)
                .build();

        ImmutableMap<String, Object> expected = ImmutableMap.of(
                "first", "1st",
                "second", 2
        );
        assertEquals("Builder's singular method should accumulate entries", expected, instance.getParameters());
    }

    @Test
    public void testEqualsAndHashCode_consistency() {
        ClassName ann = ClassName.get("org.sample", "Equality");
        ImmutableMap<String, Object> params = ImmutableMap.of("x", "y");

        ClassAttributeAnnotation a1 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .withParameters(params)
                .build();

        ClassAttributeAnnotation a2 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .withParameters(params)
                .build();

        // Equality
        assertEquals("Two instances built with identical data should be equal", a1, a2);
        // Hash code
        assertEquals("Equal objects must have the same hash code", a1.hashCode(), a2.hashCode());
    }

    @Test
    public void testNullAnnotationHandledGracefully() {
        // Lombok builder does not forbid a null annotation; we verify that the class tolerates it.
        ClassAttributeAnnotation instance = ClassAttributeAnnotation.builder()
                .withAnnotation(null)
                .build();

        assertNull("Annotation getter should return null when built with null", instance.getAnnotation());
        // toString must not throw NPE
        String str = instance.toString();
        assertThat(str, containsString("annotation=null"));
    }
}
