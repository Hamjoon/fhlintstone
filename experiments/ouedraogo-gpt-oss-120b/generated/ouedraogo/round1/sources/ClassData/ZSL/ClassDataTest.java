package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.accessors.implementations.IMappedType;


import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.fhir.ClassAnnotation;
import java.util.Optional;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassDataTest {

    /** Simple concrete subclass of the abstract {@link ClassData} used for testing. */
    private static final class ConcreteClassData extends ClassData {
        ConcreteClassData(ClassName className,
                         TypeName superClassName,
                         boolean abstractClass,
                         String structureDefinitionName,
                         String structureDefinitionURL,
                         boolean derivedFromPrimitiveType,
                         Optional<ClassAnnotation> classAnnotation) {
            super(className,
                  superClassName,
                  abstractClass,
                  structureDefinitionName,
                  structureDefinitionURL,
                  derivedFromPrimitiveType,
                  classAnnotation);
        }
    }

    /** Minimal {@link IClassAttribute} implementation for test purposes. */
    private static final class DummyAttribute implements IClassAttribute {
        private final String name;

        DummyAttribute(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public String getFhirName() { return name; }
        @Override public String getElementId() { return name; }
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public boolean isExtension() { return false; }
        @Override public boolean isModifierExtension() { return false; }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public TypeName getAttributeType() { return TypeName.get(String.class); }
        @Override public TypeName getActualType() { return TypeName.get(String.class); }
        @Override public TypeName getCreationType() { return TypeName.get(String.class); }
        @Override public Optional<TypeName> getPrimitiveType() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> getModelTypes() {
            return com.google.common.collect.ImmutableList.of();
        }
        @Override public com.google.common.collect.ImmutableCollection<String> getPropertyTypes() {
            return com.google.common.collect.ImmutableList.of();
        }
        @Override public Optional<String> getBaseCastingMethod() { return Optional.empty(); }
        @Override public boolean isMultiType() { return false; }
        @Override public boolean isRepeating() { return false; }
        @Override public AccessorGenerationMode getAccessorGenerationMode() {
            return AccessorGenerationMode.DEFAULT;
        }
        @Override public int getMin() { return 0; }
        @Override public int getMax() { return 1; }
        @Override public boolean isDerivedFromPrimitiveType() { return false; }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public ImmutableList<IClassAttributeAnnotation> getAnnotations() {
            return ImmutableList.of();
        }
    }

    /** Minimal {@link IFixedValueRule} implementation for test purposes. */
    private static final class DummyFixedValueRule implements IFixedValueRule {
        private final String path;
        private final String propertyName;

        DummyFixedValueRule(String path, String propertyName) {
            this.path = path;
            this.propertyName = propertyName;
        }

        @Override public String getPath() { return path; }
        @Override public String getPropertyName() { return propertyName; }
        @Override public Optional<String> getPrefix() { return Optional.empty(); }
        @Override public TypeName getPropertyType() { return TypeName.get(String.class); }
        @Override public Optional<String> getValue() { return Optional.empty(); }
        @Override public boolean isLiteral() { return false; }
        @Override public ImmutableList<IFixedValueRule> getProperties() {
            return ImmutableList.of();
        }
    }

    private ConcreteClassData createTestInstance(Optional<ClassAnnotation> annotationOpt) {
        ClassName cn = ClassName.get("com.example", "TestClass");
        TypeName superName = TypeName.get(Object.class);
        return new ConcreteClassData(
                cn,
                superName,
                true,
                "StructureDefName",
                "http://example.org/StructureDef",
                false,
                annotationOpt);
    }

    @Test
    public void testGettersReturnConstructorValues() {
        Optional<ClassAnnotation> ann = Optional.of(ClassAnnotation.RESOURCE);
        ConcreteClassData data = createTestInstance(ann);

        assertEquals(ClassName.get("com.example", "TestClass"), data.getClassName());
        assertEquals(TypeName.get(Object.class), data.getSuperclassName());
        assertTrue(data.isAbstractClass());
        assertEquals("StructureDefName", data.getStructureDefinitionName());
        assertEquals("http://example.org/StructureDef", data.getStructureDefinitionURL());
        assertFalse(data.isDerivedFromPrimitiveType());
        assertEquals(ann, data.getClassAnnotation());
    }

    @Test
    public void testOptionalClassAnnotationEmpty() {
        ConcreteClassData data = createTestInstance(Optional.empty());
        assertFalse(data.getClassAnnotation().isPresent());
    }

    @Test
    public void testAddAttributeAndGetAttributes() {
        ConcreteClassData data = createTestInstance(Optional.empty());

        DummyAttribute attr1 = new DummyAttribute("attr1");
        DummyAttribute attr2 = new DummyAttribute("attr2");

        data.addAttribute(attr1);
        data.addAttribute(attr2);

        ImmutableList<IClassAttribute> attrs = data.getAttributes();

        // Verify order and content
        assertEquals(2, attrs.size());
        assertSame(attr1, attrs.get(0));
        assertSame(attr2, attrs.get(1));

        // Verify immutability
        try {
            attrs.add(new DummyAttribute("attr3"));
            fail("Expected UnsupportedOperationException when modifying immutable attribute list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testAddFixedValueRuleAndGetFixedValueRules() {
        ConcreteClassData data = createTestInstance(Optional.empty());

        DummyFixedValueRule rule1 = new DummyFixedValueRule("path1", "prop1");
        DummyFixedValueRule rule2 = new DummyFixedValueRule("path2", "prop2");

        data.addFixedValueRule(rule1);
        data.addFixedValueRule(rule2);

        ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();

        // Verify order and content
        assertEquals(2, rules.size());
        assertSame(rule1, rules.get(0));
        assertSame(rule2, rules.get(1));

        // Verify immutability
        try {
            rules.remove(0);
            fail("Expected UnsupportedOperationException when modifying immutable fixed‑value rule list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testAttributesAndFixedValueRulesAreIndependent() {
        ConcreteClassData data = createTestInstance(Optional.empty());

        DummyAttribute attr = new DummyAttribute("onlyAttr");
        DummyFixedValueRule rule = new DummyFixedValueRule("onlyPath", "onlyProp");

        data.addAttribute(attr);
        data.addFixedValueRule(rule);

        ImmutableList<IClassAttribute> attrs = data.getAttributes();
        ImmutableList<IFixedValueRule> rules = data.getFixedValueRules();

        assertEquals(1, attrs.size());
        assertEquals(1, rules.size());

        assertSame(attr, attrs.get(0));
        assertSame(rule, rules.get(0));
    }
}
