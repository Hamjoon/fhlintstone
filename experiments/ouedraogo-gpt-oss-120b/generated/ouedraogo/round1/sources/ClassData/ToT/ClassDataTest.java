package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassDataTest {

    /**
     * Helper method that creates a minimal concrete instance of {@link ClassData}
     * using the public {@code TopLevelClass} implementation (which extends {@code ClassData}).
     * If {@code TopLevelClass} is not available in the test runtime, the test suite will fail
     * at class‑loading time, signalling that the library does not expose a concrete subclass.
     */
    private static IClassData createClassData(Optional<ClassAnnotation> annotation) {
        // The concrete subclass provided by the library – it inherits the @SuperBuilder
        // configuration from {@code ClassData}.  The builder methods are prefixed with
        // “with” as defined by the {@code @SuperBuilder(setterPrefix = "with")} annotation.
        return TopLevelClass.builder()
                .withClassName(ClassName.get("com.example", "MyGeneratedClass"))
                .withSuperclassName(TypeName.get(Object.class))
                .withAbstractClass(false)
                .withStructureDefinitionName("MyStructureDefinition")
                .withStructureDefinitionURL("http://example.org/fhir/StructureDefinition/MyStructureDefinition")
                .withDerivedFromPrimitiveType(false)
                .withClassAnnotation(annotation)
                .build();
    }

    @Test
    public void testBuilderAndGetters_AllFieldsSet() {
        IClassData data = createClassData(Optional.of(ClassAnnotation.RESOURCE));

        assertEquals(ClassName.get("com.example", "MyGeneratedClass"), data.getClassName());
        assertEquals(TypeName.get(Object.class), data.getSuperclassName());
        assertFalse(data.isAbstractClass());
        assertEquals("MyStructureDefinition", data.getStructureDefinitionName());
        assertEquals("http://example.org/fhir/StructureDefinition/MyStructureDefinition",
                data.getStructureDefinitionURL());
        assertFalse(data.isDerivedFromPrimitiveType());
        assertTrue(data.getClassAnnotation().isPresent());
        assertEquals(ClassAnnotation.RESOURCE, data.getClassAnnotation().get());
    }

    @Test
    public void testBuilderAndGetters_OptionalAnnotationEmpty() {
        IClassData data = createClassData(Optional.empty());

        assertFalse(data.getClassAnnotation().isPresent());
    }

    @Test
    public void testAddAttribute_AndGetAttributes_ImmutableCopy() {
        IClassData data = createClassData(Optional.empty());

        IClassAttribute attr1 = org.mockito.Mockito.mock(IClassAttribute.class);
        IClassAttribute attr2 = org.mockito.Mockito.mock(IClassAttribute.class);

        // add attributes
        ((ClassData) data).addAttribute(attr1);
        ((ClassData) data).addAttribute(attr2);

        ImmutableList<IClassAttribute> attrs = data.getAttributes();

        // verify the list contains both attributes in order
        assertThat(attrs, contains(attr1, attr2));

        // the returned list must be immutable – attempts to modify should throw
        try {
            attrs.add(org.mockito.Mockito.mock(IClassAttribute.class));
            fail("Expected UnsupportedOperationException when modifying immutable attribute list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testAddAttribute_NullElement() {
        IClassData data = createClassData(Optional.empty());

        ((ClassData) data).addAttribute(null);

        ImmutableList<IClassAttribute> attrs = data.getAttributes();
        assertEquals(1, attrs.size());
        assertNull(attrs.get(0));
    }

    @Test
    public void testAddFixedValueRule_AndGetFixedValueRules_ImmutableCopy() {
        IClassData data = createClassData(Optional.empty());

        IFixedValueRule rule1 = org.mockito.Mockito.mock(IFixedValueRule.class);
        IFixedValueRule rule2 = org.mockito.Mockito.mock(IFixedValueRule.class);

        ((ClassData) data).addFixedValueRule(rule1);
        ((ClassData) data).addFixedValueRule(rule2);

        ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();

        assertThat(rules, contains(rule1, rule2));

        // ensure immutability
        try {
            rules.remove(0);
            fail("Expected UnsupportedOperationException when modifying immutable fixed‑value rule list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testAddFixedValueRule_NullElement() {
        IClassData data = createClassData(Optional.empty());

        ((ClassData) data).addFixedValueRule(null);

        ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();
        assertEquals(1, rules.size());
        assertNull(rules.get(0));
    }

    @Test
    public void testRepeatedAddAndReadConsistency() {
        IClassData data = createClassData(Optional.empty());

        // add a mixture of attributes and rules repeatedly
        for (int i = 0; i < 10; i++) {
            IClassAttribute attr = org.mockito.Mockito.mock(IClassAttribute.class);
            IFixedValueRule rule = org.mockito.Mockito.mock(IFixedValueRule.class);
            ((ClassData) data).addAttribute(attr);
            ((ClassData) data).addFixedValueRule(rule);
        }

        assertEquals(10, data.getAttributes().size());
        assertEquals(10, data.getFixedValueRules().size());
    }
}
