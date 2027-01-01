package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassAttributeAnnotationTest {

    /** Helper to create a simple ClassName instance. */
    private static ClassName makeClassName(String pkg, String simple) {
        return ClassName.get(pkg, simple);
    }

    @Test
    public void testBuilderWithOnlyAnnotation() {
        ClassName ann = makeClassName("com.example", "MyAnnotation");
        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .build();

        // Verify getters
        assertEquals(ann, caa.getAnnotation());
        assertNotNull(caa.getParameters());
        assertTrue(caa.getParameters().isEmpty());

        // Verify toString contains expected parts
        String str = caa.toString();
        assertTrue(str.contains("annotation=" + ann.toString()));
        assertTrue(str.contains("parameters={}"));
    }

    @Test
    public void testBuilderWithParameters() {
        ClassName ann = makeClassName("org.test", "TestAnno");
        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .parameter("key1", "value1")
                .parameter("key2", 123)
                .parameter("flag", true)
                .build();

        // Verify annotation getter
        assertEquals(ann, caa.getAnnotation());

        // Verify parameters map content
        ImmutableMap<String, Object> params = caa.getParameters();
        assertEquals(3, params.size());
        assertEquals("value1", params.get("key1"));
        assertEquals(123, params.get("key2"));
        assertEquals(true, params.get("flag"));

        // Verify immutability – attempting to modify should throw
        try {
            params.put("newKey", "newValue");
            fail("Expected UnsupportedOperationException when modifying ImmutableMap");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify toString reflects parameters
        String str = caa.toString();
        assertTrue(str.contains("annotation=" + ann.toString()));
        assertTrue(str.contains("key1=value1"));
        assertTrue(str.contains("key2=123"));
        assertTrue(str.contains("flag=true"));
    }

    @Test
    public void testEqualsAndHashCode() {
        ClassName ann1 = makeClassName("a.b", "Anno");
        ClassAttributeAnnotation obj1 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann1)
                .parameter("p", 1)
                .build();

        ClassName ann2 = makeClassName("a.b", "Anno");
        ClassAttributeAnnotation obj2 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann2)
                .parameter("p", 1)
                .build();

        // Objects with same data must be equal and have same hash code
        assertEquals(obj1, obj2);
        assertEquals(obj1.hashCode(), obj2.hashCode());

        // Different annotation -> not equal
        ClassName ann3 = makeClassName("x.y", "OtherAnno");
        ClassAttributeAnnotation obj3 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann3)
                .parameter("p", 1)
                .build();
        assertNotEquals(obj1, obj3);

        // Different parameters -> not equal
        ClassAttributeAnnotation obj4 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann1)
                .parameter("p", 2) // different value
                .build();
        assertNotEquals(obj1, obj4);
    }

    @Test
    public void testToStringExactFormat() {
        ClassName ann = makeClassName("my.pkg", "MyAnno");
        ClassAttributeAnnotation caa = ClassAttributeAnnotation.builder()
                .withAnnotation(ann)
                .parameter("a", "b")
                .build();

        String expected = "ClassAttributeAnnotation [annotation=" + ann + ", parameters={a=b}]";
        assertEquals(expected, caa.toString());
    }
}
