
package de.fhlintstone.generator.structuredefinition.code;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;

public class ClassDataTest {

    /**
     * {@link ClassData} is abstract, so a minimal concrete subclass is used to be able to create
     * real instances of the class under test (through the Lombok {@code @SuperBuilder} machinery).
     */
    private static final class TestClassData extends ClassData {

        private TestClassData(TestBuilder builder) {
            super(builder);
        }
    }

    private static final class TestBuilder
            extends ClassData.ClassDataBuilder<TestClassData, TestBuilder> {

        public TestClassData build() {
            return new TestClassData(this);
        }
    }

    private static ClassData newClassData() {
        return new TestBuilder().build();
    }

    @Test
    public void testAttributesAreEmptyByDefault() {
        ClassData classData = newClassData();

        ImmutableList<IClassAttribute> attributes = classData.getAttributes();

        assertNotNull(attributes);
        assertTrue(attributes.isEmpty());
        assertEquals(ImmutableList.of(), attributes);
    }

    @Test
    public void testAddAttribute() {
        ClassData classData = newClassData();
        IClassAttribute first = Mockito.mock(IClassAttribute.class);
        IClassAttribute second = Mockito.mock(IClassAttribute.class);

        classData.addAttribute(first);
        classData.addAttribute(second);

        ImmutableList<IClassAttribute> attributes = classData.getAttributes();

        assertEquals(2, attributes.size());
        assertSame(first, attributes.get(0));
        assertSame(second, attributes.get(1));
        assertThat(attributes, Matchers.contains(first, second));
    }

    @Test
    public void testGetAttributesReturnsImmutableSnapshot() {
        ClassData classData = newClassData();
        IClassAttribute first = Mockito.mock(IClassAttribute.class);
        classData.addAttribute(first);

        ImmutableList<IClassAttribute> snapshot = classData.getAttributes();

        classData.addAttribute(Mockito.mock(IClassAttribute.class));

        assertEquals(1, snapshot.size());
        assertSame(first, snapshot.get(0));
        assertEquals(2, classData.getAttributes().size());

        try {
            snapshot.add(Mockito.mock(IClassAttribute.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testFixedValueRulesAreEmptyByDefault() {
        ClassData classData = newClassData();

        ImmutableList<IFixedValueRule> rules = classData.getFixedValueRules();

        assertNotNull(rules);
        assertTrue(rules.isEmpty());
        assertEquals(ImmutableList.of(), rules);
    }

    @Test
    public void testAddFixedValueRule() {
        ClassData classData = newClassData();
        IFixedValueRule first = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule second = Mockito.mock(IFixedValueRule.class);

        classData.addFixedValueRule(first);
        classData.addFixedValueRule(second);

        ImmutableList<IFixedValueRule> rules = classData.getFixedValueRules();

        assertEquals(2, rules.size());
        assertSame(first, rules.get(0));
        assertSame(second, rules.get(1));
        assertThat(rules, Matchers.containsInAnyOrder(first, second));
    }

    @Test
    public void testGetFixedValueRulesReturnsImmutableSnapshot() {
        ClassData classData = newClassData();
        IFixedValueRule first = Mockito.mock(IFixedValueRule.class);
        classData.addFixedValueRule(first);

        ImmutableList<IFixedValueRule> snapshot = classData.getFixedValueRules();

        classData.addFixedValueRule(Mockito.mock(IFixedValueRule.class));

        assertEquals(1, snapshot.size());
        assertSame(first, snapshot.get(0));
        assertEquals(2, classData.getFixedValueRules().size());

        try {
            snapshot.add(Mockito.mock(IFixedValueRule.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testAttributesAndFixedValueRulesAreIndependent() {
        ClassData classData = newClassData();
        classData.addAttribute(Mockito.mock(IClassAttribute.class));

        assertEquals(1, classData.getAttributes().size());
        assertTrue(classData.getFixedValueRules().isEmpty());

        classData.addFixedValueRule(Mockito.mock(IFixedValueRule.class));

        assertEquals(1, classData.getAttributes().size());
        assertEquals(1, classData.getFixedValueRules().size());
    }

    @Test
    public void testGettersReturnValuesOfTheBuilder() {
        ClassName className = ClassName.get("de.fhlintstone.generator", "TestResource");
        TypeName superclassName = TypeName.get("java.lang.Object");

        ClassData classData = new TestBuilder()
                .withClassName(className)
                .withSuperclassName(superclassName)
                .withAbstractClass(true)
                .withStructureDefinitionName("TestResource")
                .withStructureDefinitionURL("http://hl7.org/fhir/StructureDefinition/test-resource")
                .withDerivedFromPrimitiveType(true)
                .withClassAnnotation(Optional.of(ClassAnnotation.RESOURCE))
                .build();

        assertSame(className, classData.getClassName());
        assertSame(superclassName, classData.getSuperclassName());
        assertTrue(classData.isAbstractClass());
        assertEquals("TestResource", classData.getStructureDefinitionName());
        assertEquals("http://hl7.org/fhir/StructureDefinition/test-resource",
                classData.getStructureDefinitionURL());
        assertTrue(classData.isDerivedFromPrimitiveType());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), classData.getClassAnnotation());
    }

    @Test
    public void testDefaultsIfNothingIsSet() {
        ClassData classData = newClassData();

        assertNull(classData.getClassName());
        assertNull(classData.getSuperclassName());
        assertFalse(classData.isAbstractClass());
        assertNull(classData.getStructureDefinitionName());
        assertNull(classData.getStructureDefinitionURL());
        assertFalse(classData.isDerivedFromPrimitiveType());
        assertNull(classData.getClassAnnotation());
    }

    @Test
    public void testEqualsAndHashCode() {
        ClassData one = newClassData();
        ClassData another = newClassData();

        assertEquals(one, another);
        assertEquals(one.hashCode(), another.hashCode());

        ClassData otherName = new TestBuilder()
                .withStructureDefinitionName("OtherResource")
                .build();
        assertNotEquals(one, otherName);

        ClassData otherAnnotation = new TestBuilder()
                .withClassAnnotation(Optional.of(ClassAnnotation.DATATYPE))
                .build();
        assertNotEquals(one, otherAnnotation);
        assertNotEquals(one, null);
    }
}

