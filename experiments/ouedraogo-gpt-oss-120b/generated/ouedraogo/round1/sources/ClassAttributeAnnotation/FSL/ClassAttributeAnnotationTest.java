package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassAttributeAnnotationTest {

    /** Helper to create a simple ClassName instance */
    private static ClassName cn(String pkg, String simple) {
        return ClassName.get(pkg, simple);
    }

    @Test
    public void builderCreatesObjectWithAnnotationAndParameters() {
        ClassName annotation = cn("com.example", "MyAnnotation");

        ClassAttributeAnnotation attr = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .withParameter("intValue", 42)
                .withParameter("stringValue", "hello")
                .build();

        // verify getters
        assertSame("Annotation should be the one supplied to the builder", annotation, attr.getAnnotation());

        ImmutableMap<String, Object> params = attr.getParameters();
        assertEquals("Two parameters should be present", 2, params.size());
        assertEquals("intValue should map to 42", 42, params.get("intValue"));
        assertEquals("stringValue should map to \"hello\"", "hello", params.get("stringValue"));
    }

    @Test
    public void builderWithoutParametersCreatesEmptyImmutableMap() {
        ClassName annotation = cn("org.test", "EmptyParams");

        ClassAttributeAnnotation attr = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .build();

        assertSame(annotation, attr.getAnnotation());
        assertNotNull("Parameters map must never be null", attr.getParameters());
        assertTrue("Parameters map should be empty when none were added", attr.getParameters().isEmpty());
    }

    @Test
    public void builderAcceptsNullAnnotation() {
        // The class does not enforce non‑null, so a null annotation is allowed.
        ClassAttributeAnnotation attr = ClassAttributeAnnotation.builder()
                .withAnnotation(null)
                .withParameter("key", "value")
                .build();

        assertNull("Annotation should be null when set to null via builder", attr.getAnnotation());
        assertEquals("Map should contain the single entry", "value", attr.getParameters().get("key"));
    }

    @Test
    public void parametersMapIsImmutable() {
        ClassAttributeAnnotation attr = ClassAttributeAnnotation.builder()
                .withAnnotation(cn("a.b", "Ann"))
                .withParameter("k", "v")
                .build();

        ImmutableMap<String, Object> map = attr.getParameters();
        try {
            map.put("newKey", "newValue");
            fail("ImmutableMap should throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("k");
            fail("ImmutableMap should throw UnsupportedOperationException on remove");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void toStringContainsAllRelevantInformation() {
        ClassName annotation = cn("my.pkg", "Ann");
        ClassAttributeAnnotation attr = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .withParameter("a", 1)
                .withParameter("b", "two")
                .build();

        String str = attr.toString();

        assertTrue("toString should contain class name", str.contains("ClassAttributeAnnotation"));
        assertTrue("toString should contain the annotation representation",
                str.contains(annotation.toString()));
        assertTrue("toString should contain the parameters map representation",
                str.contains("{a=1, b=two}") || str.contains("{b=two, a=1}"));
    }

    @Test
    public void equalsAndHashCodeContract() {
        ClassName ann1 = cn("pkg", "Ann1");
        ClassName ann2 = cn("pkg", "Ann2");

        ClassAttributeAnnotation obj1 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann1)
                .withParameter("x", 10)
                .build();

        ClassAttributeAnnotation obj2 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann1)
                .withParameter("x", 10)
                .build();

        ClassAttributeAnnotation obj3 = ClassAttributeAnnotation.builder()
                .withAnnotation(ann2) // different annotation
                .withParameter("x", 10)
                .build();

        // reflexive
        assertEquals(obj1, obj1);
        // symmetric
        assertEquals(obj1, obj2);
        assertEquals(obj2, obj1);
        // transitive (obj1 == obj2, obj2 == obj1 => obj1 == obj1 already true)
        // consistency with hashCode
        assertEquals(obj1.hashCode(), obj2.hashCode());

        // inequality
        assertNotEquals(obj1, obj3);
        assertNotEquals(obj2, obj3);
    }

    @Test
    public void implementsInterfaceMethodsCorrectly() {
        ClassName annotation = cn("intf.pkg", "IntfAnn");
        ClassAttributeAnnotation attr = ClassAttributeAnnotation.builder()
                .withAnnotation(annotation)
                .withParameter("p", "v")
                .build();

        // The class implements IClassAttributeAnnotation, so the interface getters must return the same values.
        IClassAttributeAnnotation intf = attr; // up‑cast
        assertSame("Interface getter for annotation should return same instance", annotation, intf.getAnnotation());
        assertSame("Interface getter for parameters should return same map instance", attr.getParameters(), intf.getParameters());
    }
}
